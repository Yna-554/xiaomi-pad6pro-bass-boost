package com.folkshell.shell.tuner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.GroupSectionHeader
import com.folkshell.shell.ui.components.SettingRow
import com.folkshell.shell.ui.components.SliderRow
import com.folkshell.shell.ui.components.SwitchRow
import kotlinx.coroutines.launch

private val TUNINGS = listOf(
    "speaker_volume_low" to "低音量档",
    "speaker_volume_high" to "高音量档",
    "speaker_landscape" to "横屏档",
    "speaker_portrait" to "竖屏档",
    "headphone" to "耳机",
    "unknown" to "未知输出",
)

// 核心参数：常驻 UI（每项 = tag + 数组下标 + 标签）
private val CORE_SLIDERS = listOf(
    Triple("virtual-bass-harmgains", 1, "谐波 2 次增益（低频听感主力）"),
    Triple("virtual-bass-harmgains", 2, "谐波 3 次增益（让低频“有形”）"),
    Triple("virtual-bass-overall-gain", 0, "虚拟低频总增益"),
    Triple("virtual-bass-mix-freqs", 0, "低频点位 · 混入下限 Hz"),
    Triple("virtual-bass-mix-freqs", 1, "低频点位 · 混入上限 Hz"),
    Triple("volume-modeler-calibration", 0, "小音量响度补偿（低音量被削调它）"),
)

// 高级分组（折叠收起）
private val GROUPS = listOf(
    Triple("虚拟低频合成 virtual-bass（完整参数）", listOf(
        "virtual-bass-src-freqs", "virtual-bass-mix-freqs", "virtual-bass-mix-frequency",
        "virtual-bass-harmgains", "virtual-bass-subgains", "virtual-bass-hybgains",
        "virtual-bass-blend-linear-gain", "virtual-bass-overall-gain",
        "virtual-bass-rolloff-gain", "virtual-bass-slope-gain",
        "virtual-bass-mode", "virtual-bass-compressor-tuning",
    ), "点位：提取范围=抓多低的基频；混入范围=谐波混回哪个频段"),
    Triple("低音增强器 bass-enhancer", listOf(
        "bass-enhancer-boost", "bass-enhancer-cutoff-frequency", "bass-enhancer-width",
        "bass-extraction-cutoff-frequency", "bass-extraction-enable",
    ), "经典低音增强通路，与虚拟低音独立"),
    Triple("扬声器保护 regulator", listOf(
        "regulator-enable", "regulator-speaker-dist-enable", "regulator-stress-amount",
        "regulator-overdrive", "regulator-distortion-slope", "regulator-timbre-preservation",
    ), "放宽保护=低频真出来；大音量有破音/损坏风险"),
    Triple("音量与响度（tuning 层）", listOf("volume-modeler-calibration"), ""),
)

// Profile 层参数（折叠区 + 预设同时作用于全部 Profile）
private val PROFILE_TAGS = listOf(
    "virtual-bass-process-enable", "bass-enhancer-enable",
    "volume-leveler-enable", "volume-leveler-amount",
    "volmax-boost", "ieq-enable", "ieq-amount",
    "calibration-boost", "virtualizer-enable", "hearing-protection-enable",
)

// ── 理论优解预设 v4 ───────────────────────────────────────────
// v4（鼓点回退修复版）：EQ 回到实听好评基线——47/141/234Hz 小台阶、
// 其余 17 段【显式归零】（v0.4.1 预设不清 328Hz 以上残值，
// 拉过极端值验证后脏 EQ 残留 → 鼓点被中频糊掉，这是鼓点回退根因）；
// 虚拟低频谐波合成再加强（2/3/4 次谐波 +2.4dB、总增益 +1.2dB）补贝斯。
private val BAND_FREQS = listOf(
    47, 141, 234, 328, 469, 656, 844, 1031, 1313, 1688,
    2250, 3000, 3750, 4688, 5813, 7125, 9000, 11250, 13875, 19688,
)

private fun attrsOf(tag: String, values: List<Int>): String =
    buildAttrs(Dax.SPECS.first { it.tag == tag }, values)

private fun presetTuningEdits(): TunerEdits {
    val e = TunerEdits()
    BAND_FREQS.forEach { f -> e.bands[f] = 0 to 0 }
    e.bands[47] = 50 to 50
    e.bands[141] = 30 to 30
    e.bands[234] = 10 to 10
    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(35, 160))
    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(100, 400))
    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(120, 320))
    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", listOf(-320, 88, 104, 120))
    e.fields["virtual-bass-subgains"] = attrsOf("virtual-bass-subgains", listOf(-24, -96, -120))
    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(44))
    e.fields["virtual-bass-blend-linear-gain"] = attrsOf("virtual-bass-blend-linear-gain", listOf(-8))
    e.fields["volume-modeler-calibration"] = attrsOf("volume-modeler-calibration", listOf(240))
    e.fields["regulator-stress-amount"] = attrsOf("regulator-stress-amount", listOf(280, 280, 128, 128))
    e.fields["regulator-speaker-dist-enable"] = attrsOf("regulator-speaker-dist-enable", listOf(1))
    return e
}

private fun presetProfileEdits(): Map<String, String> = mapOf(
    "virtual-bass-process-enable" to attrsOf("virtual-bass-process-enable", listOf(1)),
    "bass-enhancer-enable" to attrsOf("bass-enhancer-enable", listOf(0)),
    "volume-leveler-enable" to attrsOf("volume-leveler-enable", listOf(0)),
    "volume-leveler-amount" to attrsOf("volume-leveler-amount", listOf(0)),
)

private fun fmtDb(raw: Int): String = "%+.1f dB".format(raw / 10.0)

/** 从原始属性串解析各类型数值 */
private fun parseAttrs(spec: FSpec, raw: String?): List<Int> {
    if (raw == null) return List(spec.attrNames.size.coerceAtLeast(1)) { 0 }
    return when (spec.kind) {
        FKind.ATTRS -> spec.attrNames.map { a ->
            Regex("""$a="(-?\d+)"""").find(raw)?.groupValues?.get(1)?.toInt() ?: 0
        }
        else -> {
            val v = Regex("""value="([^"]*)"""").find(raw)?.groupValues?.get(1) ?: ""
            val parts = if (v == "true") listOf(1) else if (v == "false") listOf(0)
            else v.split(",").mapNotNull { it.trim().toIntOrNull() }
            val n = if (spec.kind == FKind.BOOL) 1 else spec.subLabels.size.coerceAtLeast(1)
            List(n) { i -> parts.getOrElse(i) { 0 } }
        }
    }
}

@Composable
fun TunerScreen() {
    val scope = rememberCoroutineScope()
    var xmlText by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf("speaker_volume_low") }
    var profilePid by remember { mutableStateOf(0) }
    var statusLine by remember { mutableStateOf("正在读取参数文件…") }
    var mountedHash by remember { mutableStateOf("-") }
    var paramsHash by remember { mutableStateOf("-") }
    var busy by remember { mutableStateOf(false) }
    var syncAll by remember { mutableStateOf(true) }
    var showAdvanced by remember { mutableStateOf(false) }

    val edits = remember { mutableStateMapOf<String, TunerEdits>() }
    val pEdits = remember { mutableStateMapOf<String, MutableMap<String, String>>() }
    fun edOf(t: String): TunerEdits = edits.getOrPut(t) { TunerEdits() }
    fun pedOf(pid: Int): MutableMap<String, String> = pEdits.getOrPut("P$pid") { mutableMapOf() }

    suspend fun refresh() {
        val t = Dax.load()
        xmlText = t
        mountedHash = Dax.mountedHash()
        paramsHash = Dax.paramsHash()
        statusLine = if (t == null) {
            "读取失败：确认 audio-lab 模块已安装且有 root"
        } else {
            val match = mountedHash == paramsHash
            "已读取 ${t.length} 字节 · ${if (match) "已生效 ✓" else "未挂载（未生效或已恢复原厂）"}"
        }
    }

    LaunchedEffect(Unit) { refresh() }

    val text = xmlText
    val snapshot = text?.let { Dax.parse(it, selected) }
    val profileFields = text?.let { Dax.parseProfile(it, profilePid) } ?: emptyMap()

    // 当前编辑值读写（tuning 段）
    fun curVals(tag: String): List<Int> {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return listOf(0)
        val ed = edOf(selected)
        val raw = ed.fields[tag] ?: snapshot?.fields?.get(tag)
        return parseAttrs(spec, raw)
    }
    fun setVal(tag: String, idx: Int, v: Int) {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return
        val ed = edOf(selected)
        val raw = ed.fields[tag] ?: snapshot?.fields?.get(tag)
        val cur = parseAttrs(spec, raw).toMutableList()
        while (cur.size <= idx) cur.add(0)
        cur[idx] = v
        ed.fields[tag] = buildAttrs(spec, cur)
    }
    // Profile 段读写：核心区作用于全部 Profile
    fun pCur(tag: String, pid: Int): List<Int> {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return listOf(0)
        val raw = pedOf(pid)[tag] ?: profileFields[tag]
        return parseAttrs(spec, raw)
    }
    fun pSetAll(tag: String, idx: Int, v: Int) {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return
        for (pid in Dax.PROFILES.map { it.first }) {
            val ped = pedOf(pid)
            val cur = parseAttrs(spec, ped[tag] ?: Dax.parseProfile(text ?: "", pid)[tag]).toMutableList()
            while (cur.size <= idx) cur.add(0)
            cur[idx] = v
            ped[tag] = buildAttrs(spec, cur)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .padding(horizontal = 12.dp)
            .padding(bottom = 32.dp),
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            text = "AudioLab 调音台",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "保存并生效约 1 秒静音 · 调音段按音量自动切换（低音量→低音量档）",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        // ── 状态（一行搞定）──
        FolkCard {
            SettingRow(
                title = statusLine,
                summary = "挂载 $mountedHash · 参数 $paramsHash",
                onClick = { scope.launch { busy = true; refresh(); busy = false } },
            )
        }
        Spacer(Modifier.height(12.dp))

        // ── 预设 ──
        GroupSectionHeader("一键预设")
        FolkCard {
            SettingRow(
                title = "理论优解 v4（推荐）",
                summary = "EQ 小台阶 + 其余频段归零（清残留）+ 虚拟低频谐波加强（补贝斯）+ 小音量响度补偿 + 关音量均衡 + 保护小幅放宽（保留失真保护）",
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val te = presetTuningEdits()
                        for (t in Dax.SPEAKER_TUNINGS) {
                            val e = edOf(t)
                            te.bands.forEach { (k, v) -> e.bands[k] = v }
                            te.fields.forEach { (k, v) -> e.fields[k] = v }
                        }
                        val pe = presetProfileEdits()
                        for ((pid, _) in Dax.PROFILES) {
                            val m = pedOf(pid)
                            pe.forEach { (k, v) -> m[k] = v }
                        }
                        statusLine = "已载入理论优解 v4（未保存）· EQ 残留已清零，检查后点「保存并生效」"
                    },
                    enabled = !busy && text != null,
                    modifier = Modifier.weight(1f),
                ) { Text("载入理论优解") }
                OutlinedButton(
                    onClick = {
                        for (t in Dax.SPEAKER_TUNINGS) {
                            val e = edOf(t)
                            Dax.parse(text ?: "", t)?.bands?.forEach { b -> e.bands[b.frequency] = 0 to 0 }
                        }
                        statusLine = "EQ 已全部归零（未保存）"
                    },
                    enabled = !busy && text != null,
                    modifier = Modifier.weight(1f),
                ) { Text("EQ 归零") }
            }
        }
        Spacer(Modifier.height(12.dp))

        // ── 核心参数 ──
        GroupSectionHeader("核心参数（${TUNINGS.first { it.first == selected }.second}）")
        FolkCard {
            // EQ：只放两档最有用的
            listOf(47, 141).forEach { freq ->
                val cur = edOf(selected).bands[freq]?.first
                    ?: snapshot?.bands?.firstOrNull { it.frequency == freq }?.gainLeft ?: 0
                SliderRow(
                    title = "EQ ${freq} Hz",
                    value = cur / 10f,
                    valueLabel = fmtDb(cur),
                    valueRange = -15f..15f,
                    enabled = !busy && snapshot != null,
                    onChange = { v ->
                        val raw = (v * 10).toInt()
                        edOf(selected).bands[freq] = raw to raw
                    },
                )
            }
            for ((tag, idx, label) in CORE_SLIDERS) {
                val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                val vals = curVals(tag)
                SliderRow(
                    title = label,
                    value = vals.getOrElse(idx) { 0 }.toFloat(),
                    valueLabel = "${vals.getOrElse(idx) { 0 }}",
                    valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                    enabled = !busy && snapshot != null,
                    onChange = { setVal(tag, idx, it.toInt()) },
                )
            }
            // 三个关键开关
            val vbEn = pCur("virtual-bass-process-enable", 0)
            SwitchRow(
                title = "虚拟低音总开关",
                summary = "关掉则谐波参数全部失效（作用于全部 Profile）",
                checked = vbEn.first() != 0,
                enabled = !busy,
                onCheckedChange = { pSetAll("virtual-bass-process-enable", 0, if (it) 1 else 0) },
            )
            val lvlEn = pCur("volume-leveler-enable", 0)
            SwitchRow(
                title = "音量均衡（关=低频动态不再被压）",
                summary = "关掉后小音量鼓点更完整，但不同歌曲响度差变大（作用于全部 Profile）",
                checked = lvlEn.first() != 0,
                enabled = !busy,
                onCheckedChange = { pSetAll("volume-leveler-enable", 0, if (it) 1 else 0) },
            )
            val distEn = curVals("regulator-speaker-dist-enable")
            SwitchRow(
                title = "失真保护（建议保持开）",
                summary = "关掉低频更猛但大音量可能破音伤喇叭",
                checked = distEn.first() != 0,
                enabled = !busy && snapshot != null,
                onCheckedChange = { setVal("regulator-speaker-dist-enable", 0, if (it) 1 else 0) },
            )
        }
        Spacer(Modifier.height(12.dp))

        // ── 调音段选择 ──
        GroupSectionHeader("调音段")
        FolkCard {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TUNINGS.take(3).forEach { (key, label) ->
                    OutlinedButton(
                        onClick = { selected = key },
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (selected == key) "●$label" else label, maxLines = 1) }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TUNINGS.drop(3).forEach { (key, label) ->
                    OutlinedButton(
                        onClick = { selected = key },
                        enabled = !busy,
                        modifier = Modifier.weight(1f),
                    ) { Text(if (selected == key) "●$label" else label, maxLines = 1) }
                }
            }
            SwitchRow(
                title = "同步写入全部外放 tuning",
                summary = "低音量档/高音量档/横屏档/竖屏档统一生效",
                checked = syncAll,
                enabled = !busy,
                onCheckedChange = { syncAll = it },
            )
        }
        Spacer(Modifier.height(12.dp))

        // ── 高级参数（默认折叠）──
        GroupSectionHeader("高级参数")
        FolkCard {
            SettingRow(
                title = if (showAdvanced) "▾ 收起高级参数" else "▸ 展开高级参数（完整 virtual-bass / regulator / Profile）",
                summary = "日常调音用上面的核心参数即可",
                enabled = !busy,
                onClick = { showAdvanced = !showAdvanced },
            )
        }

        if (showAdvanced && text != null) {
            Spacer(Modifier.height(12.dp))
            if (snapshot != null) {
                val ed = edOf(selected)
                for ((groupTitle, tags, groupNote) in GROUPS) {
                    val present = tags.filter { snapshot.fields.containsKey(it) || ed.fields.containsKey(it) }
                    if (present.isEmpty()) continue
                    GroupSectionHeader(groupTitle)
                    FolkCard {
                        if (groupNote.isNotEmpty()) {
                            SettingRow(title = "说明", summary = groupNote)
                        }
                        for (tag in present) {
                            val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                            when (spec.kind) {
                                FKind.BOOL -> SwitchRow(
                                    title = spec.label,
                                    summary = spec.note.ifEmpty { null },
                                    checked = curVals(tag).first() != 0,
                                    enabled = !busy,
                                    onCheckedChange = { setVal(tag, 0, if (it) 1 else 0) },
                                )
                                FKind.SCALAR -> SliderRow(
                                    title = spec.label,
                                    value = curVals(tag).first().toFloat(),
                                    valueLabel = "${curVals(tag).first()}",
                                    valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                                    enabled = !busy,
                                    onChange = { setVal(tag, 0, it.toInt()) },
                                )
                                FKind.LIST, FKind.ATTRS -> {
                                    val vals = curVals(tag)
                                    spec.subLabels.forEachIndexed { i, sub ->
                                        SliderRow(
                                            title = "${spec.label} · $sub",
                                            value = vals.getOrElse(i) { 0 }.toFloat(),
                                            valueLabel = "${vals.getOrElse(i) { 0 }}",
                                            valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                                            enabled = !busy,
                                            onChange = { setVal(tag, i, it.toInt()) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Profile 层（仅当前选中 Profile 精调）
                GroupSectionHeader("Profile 层（当前：${Dax.PROFILES.first { it.first == profilePid }.second}）")
                FolkCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Dax.PROFILES.take(5).forEach { (pid, name) ->
                            OutlinedButton(
                                onClick = { profilePid = pid },
                                enabled = !busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(if (profilePid == pid) "●$name" else name, maxLines = 1) }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Dax.PROFILES.drop(5).forEach { (pid, name) ->
                            OutlinedButton(
                                onClick = { profilePid = pid },
                                enabled = !busy,
                                modifier = Modifier.weight(1f),
                            ) { Text(if (profilePid == pid) "●$name" else name, maxLines = 1) }
                        }
                    }
                    val ped = pedOf(profilePid)
                    for (tag in PROFILE_TAGS) {
                        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                        val raw = ped[tag] ?: profileFields[tag]
                        if (raw == null) {
                            SettingRow(title = spec.label, summary = "本 Profile 无此参数", enabled = false)
                            continue
                        }
                        val vals = parseAttrs(spec, raw)
                        fun pSet(idx: Int, v: Int) {
                            val cur = parseAttrs(spec, ped[tag] ?: profileFields[tag]).toMutableList()
                            while (cur.size <= idx) cur.add(0)
                            cur[idx] = v
                            ped[tag] = buildAttrs(spec, cur)
                        }
                        when (spec.kind) {
                            FKind.BOOL -> SwitchRow(
                                title = spec.label,
                                summary = spec.note.ifEmpty { null },
                                checked = vals.first() != 0,
                                enabled = !busy,
                                onCheckedChange = { pSet(0, if (it) 1 else 0) },
                            )
                            FKind.SCALAR -> SliderRow(
                                title = spec.label,
                                value = vals.first().toFloat(),
                                valueLabel = "${vals.first()}",
                                valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                                enabled = !busy,
                                onChange = { pSet(0, it.toInt()) },
                            )
                            FKind.LIST, FKind.ATTRS -> {
                                spec.subLabels.forEachIndexed { i, sub ->
                                    SliderRow(
                                        title = "${spec.label} · $sub",
                                        value = vals.getOrElse(i) { 0 }.toFloat(),
                                        valueLabel = "${vals.getOrElse(i) { 0 }}",
                                        valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                                        enabled = !busy,
                                        onChange = { pSet(i, it.toInt()) },
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // ── 操作 ──
        GroupSectionHeader("操作")
        FolkCard {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                var out = text
                                val targets = if (syncAll) Dax.SPEAKER_TUNINGS else listOf(selected)
                                for (t in targets) {
                                    val e = edits[t] ?: continue
                                    if (e.bands.isEmpty() && e.fields.isEmpty()) continue
                                    out = out?.let { Dax.edit(it, t, e) }
                                }
                                for ((key, pm) in pEdits) {
                                    if (pm.isEmpty()) continue
                                    val pid = key.removePrefix("P").toIntOrNull() ?: continue
                                    out = out?.let { Dax.editProfile(it, pid, "speaker", pm) }
                                }
                                if (out == null) {
                                    statusLine = "合并失败：XML 丢失"
                                } else if (!Dax.save(out)) {
                                    statusLine = "写入参数文件失败"
                                } else {
                                    statusLine = "已写入，正在热生效…"
                                    val r = Dax.apply()
                                    refresh()
                                    // apply.sh 输出 "applied mounts=N db=ok" / "failed: 原因"，如实汇报
                                    statusLine = if (r.startsWith("applied")) {
                                        "已生效 ✓ · $r"
                                    } else {
                                        "生效失败 ✗ · $r"
                                    }
                                }
                            } finally { busy = false }
                        }
                    },
                    enabled = !busy && text != null,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("保存并生效（约 1 秒静音）") }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                edits.values.forEach { it.clear() }
                                edits.clear()
                                pEdits.values.forEach { it.clear() }
                                pEdits.clear()
                                refresh()
                            } finally { busy = false }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("丢弃未保存的修改并重读") }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            busy = true
                            try {
                                statusLine = "正在恢复原厂…"
                                Dax.backupParams()
                                val r = Dax.restore()
                                edits.values.forEach { it.clear() }
                                edits.clear()
                                pEdits.values.forEach { it.clear() }
                                pEdits.clear()
                                val live = Dax.loadLive()
                                xmlText = live
                                mountedHash = Dax.mountedHash()
                                paramsHash = Dax.paramsHash()
                                val ok = r.startsWith("restored")
                                statusLine = when {
                                    ok && live != null ->
                                        "已恢复原厂 ✓（重启保持原厂，原调音已备份）· $r"
                                    ok ->
                                        "已恢复原厂 ✓ · 但读取原厂文件失败: $r"
                                    else ->
                                        "回滚不完整 ✗ · $r"
                                }
                            } finally { busy = false }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("恢复原厂（跨重启生效，可再次保存恢复调音）") }
            }
        }
    }
}
