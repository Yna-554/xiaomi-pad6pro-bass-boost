package com.folkshell.shell.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.folkshell.shell.theme.LocalTokens
import com.folkshell.shell.tuner.CORE_SLIDERS
import com.folkshell.shell.tuner.Dax
import com.folkshell.shell.tuner.FKind
import com.folkshell.shell.tuner.FSpec
import com.folkshell.shell.tuner.GEARS
import com.folkshell.shell.tuner.GROUPS
import com.folkshell.shell.tuner.PROFILE_TAGS
import com.folkshell.shell.tuner.SV_MODES
import com.folkshell.shell.tuner.TUNINGS
import com.folkshell.shell.tuner.TunerState
import com.folkshell.shell.tuner.VB_ZONES
import com.folkshell.shell.tuner.fmtDb
import com.folkshell.shell.tuner.openSoundEffect
import com.folkshell.shell.ui.components.ChipGrid
import com.folkshell.shell.ui.components.ChoiceRow
import com.folkshell.shell.ui.components.FolkCard
import com.folkshell.shell.ui.components.GroupSectionHeader
import com.folkshell.shell.ui.components.GroupSpacer
import com.folkshell.shell.ui.components.NavRow
import com.folkshell.shell.ui.components.PageScaffold
import com.folkshell.shell.ui.components.RowDivider
import com.folkshell.shell.ui.components.SettingRow
import com.folkshell.shell.ui.components.SliderRow
import com.folkshell.shell.ui.components.SwitchRow

// ═══════════════════════════════════════════════════════════════
// 第一页：主要调整（首屏只有四档音效 + 应用按钮，其余折叠进「详细调整」）
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun MainTunePage(state: TunerState) {
    val tokens = LocalTokens.current
    val inset = Modifier.padding(horizontal = tokens.screenPadding)
    val context = LocalContext.current
    val snapshot = state.snapshot
    val busy = state.busy
    var detailOpen by remember { mutableStateOf(false) }
    var heavyOpen by remember { mutableStateOf(false) }

    PageScaffold {
        // ── 音效档位（首屏）：原厂 / 基础增强 / 平衡模式 ──
        GroupSectionHeader("音效档位")
        FolkCard(modifier = inset) {
            for (i in 0..2) {
                val gear = GEARS[i]
                if (i > 0) RowDivider(true)
                ChoiceRow(
                    title = if (state.gearApplied == i) "${gear.first} · 当前生效" else gear.first,
                    selected = state.gearSel == i,
                    summary = gear.second,
                    onClick = { if (!busy) state.selectGear(i) },
                )
            }
        }
        GroupSpacer()

        // ── 极致低音（折叠）：旧版三档偏重音效，按低音由弱到强 ──
        FolkCard(modifier = inset) {
            SettingRow(
                title = "极致低音" + if (state.gearSel in 3..5) " · 已选：${GEARS[state.gearSel].first}" else "",
                summary = if (heavyOpen) "点此收起 · 旧版三档偏重音效（低音由弱到强：一档 → 三档）"
                else "旧版三档偏重音效（低音由弱到强：一档 → 三档）· 点此展开",
                enabled = !busy,
                onClick = { heavyOpen = !heavyOpen },
                trailing = {
                    Icon(
                        imageVector = if (heavyOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (heavyOpen) "收起极致低音" else "展开极致低音",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
            AnimatedVisibility(
                visible = heavyOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column {
                    for (i in 3..5) {
                        val gear = GEARS[i]
                        RowDivider(true)
                        ChoiceRow(
                            title = if (state.gearApplied == i) "${gear.first} · 当前生效" else gear.first,
                            selected = state.gearSel == i,
                            summary = gear.second,
                            onClick = { if (!busy) state.selectGear(i) },
                        )
                    }
                }
            }
        }
        GroupSpacer()

        // ── 应用按钮 + 状态 ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = tokens.screenPadding, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { state.applyGear() },
                enabled = !busy && (state.gearSel == 0 || state.xmlText != null),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (state.gearSel == 0) "应用并生效 · 恢复原厂（约 1 秒静音）"
                    else "应用并生效（约 1 秒静音）",
                )
            }
            Text(
                text = state.statusLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
        GroupSpacer()

        // ── 音质音效入口（系统 MiSound 设置页）──
        GroupSectionHeader("音质音效")
        FolkCard(modifier = inset) {
            NavRow(
                title = "音质音效",
                summary = if (state.bbActive) {
                    "当前已选择 Bass Boost ✓ · 点此进入系统音质音效设置"
                } else {
                    "进入系统音质音效设置，把「音效选择」设为 Bass Boost（只有 Bass Boost 通道使用本调音）"
                },
                onClick = { openSoundEffect(context) },
            )
        }
        GroupSpacer()

        // ── 单元保护（红开关，关掉弹风险警告）──
        GroupSectionHeader("单元保护")
        ProtectionCard(state = state, busy = busy, inset = inset)
        GroupSpacer()

        // ── 小音量电平补偿档位 ──
        GroupSectionHeader("小音量电平")
        FolkCard(modifier = inset) {
            SV_MODES.forEachIndexed { i, m ->
                if (i > 0) RowDivider(true)
                ChoiceRow(
                    title = m.second,
                    selected = state.svMode == m.first,
                    summary = when (m.first) {
                        "std" -> "音量 1~33 档整体 +6 dB，小音量最足（默认）"
                        "low" -> "+3 dB：一半补偿，最低音量比 +6 dB 轻一档"
                        else -> "不挂电平补偿：完全原厂曲线，最低音量最小、解析最干净"
                    },
                    onClick = { if (!busy) state.chooseSvMode(m.first) },
                )
            }
        }
        GroupSpacer()

        // ── 详细调整（折叠卡，点开才显示核心参数 / 调音段）──
        FolkCard(modifier = inset) {
            SettingRow(
                title = "详细调整",
                summary = if (detailOpen) "点此收起" else "核心 EQ · 虚拟低频 · 响度补偿 · 调音段选择（平时不用动）",
                enabled = !busy,
                onClick = { detailOpen = !detailOpen },
                trailing = {
                    Icon(
                        imageVector = if (detailOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (detailOpen) "收起详细调整" else "展开详细调整",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
            )
        }
        AnimatedVisibility(
            visible = detailOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                GroupSpacer()

                // ── 核心参数 ──
                val tuningName = TUNINGS.firstOrNull { it.first == state.selected }?.second ?: state.selected
                GroupSectionHeader("核心参数（$tuningName）")
                FolkCard(modifier = inset) {
                    // EQ：只放两档最有用的
                    listOf(47, 141).forEach { freq ->
                        val cur = state.bandVal(freq)
                        SliderRow(
                            title = "EQ $freq Hz",
                            value = cur / 10f,
                            valueLabel = fmtDb(cur),
                            valueRange = -15f..15f,
                            enabled = !busy && snapshot != null,
                            onChange = { v -> state.setBand(freq, (v * 10).toInt()) },
                        )
                    }
                    for ((tag, idx, label) in CORE_SLIDERS) {
                        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                        val vals = state.curVals(tag)
                        SliderRow(
                            title = label,
                            value = vals.getOrElse(idx) { 0 }.toFloat(),
                            valueLabel = "${vals.getOrElse(idx) { 0 }}",
                            valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                            enabled = !busy && snapshot != null,
                            onChange = { state.setVal(tag, idx, it.toInt()) },
                        )
                    }
                    // 三个关键开关
                    SwitchRow(
                        title = "杜比低音增强（bass-enhancer，作用于全部 Profile）",
                        summary = "关掉则低音增强参数全部失效；三档调音默认开启",
                        checked = state.pCur("bass-enhancer-enable").firstOrNull() != 0,
                        enabled = !busy,
                        onCheckedChange = { state.pSetAll("bass-enhancer-enable", 0, if (it) 1 else 0) },
                    )
                    SwitchRow(
                        title = "虚拟低音总开关",
                        summary = "关掉则谐波参数全部失效（作用于全部 Profile）",
                        checked = state.pCur("virtual-bass-process-enable").firstOrNull() != 0,
                        enabled = !busy,
                        onCheckedChange = { state.pSetAll("virtual-bass-process-enable", 0, if (it) 1 else 0) },
                    )
                    SwitchRow(
                        title = "音量均衡（关=低频动态不再被压）",
                        summary = "关掉后小音量鼓点更完整，但不同歌曲响度差变大（作用于全部 Profile）",
                        checked = state.pCur("volume-leveler-enable").firstOrNull() != 0,
                        enabled = !busy,
                        onCheckedChange = { state.pSetAll("volume-leveler-enable", 0, if (it) 1 else 0) },
                    )
                    SwitchRow(
                        title = "失真保护（建议保持开）",
                        summary = "关掉低频更猛但大音量可能破音伤喇叭",
                        checked = state.curVals("regulator-speaker-dist-enable").firstOrNull() != 0,
                        enabled = !busy && snapshot != null,
                        onCheckedChange = { state.setVal("regulator-speaker-dist-enable", 0, if (it) 1 else 0) },
                    )
                }
                GroupSpacer()

                // ── 调音段选择 ──
                GroupSectionHeader("调音段")
                FolkCard(modifier = inset) {
                    ChipGrid(
                        options = TUNINGS.map { it.second },
                        columns = 3,
                        selectedIndex = TUNINGS.indexOfFirst { it.first == state.selected }.coerceAtLeast(0),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        enabledIndices = if (busy) emptySet() else TUNINGS.indices.toSet(),
                        onSelect = { state.selected = TUNINGS[it].first },
                    )
                    SwitchRow(
                        title = "同步写入全部外放 tuning",
                        summary = "低音量档/高音量档/横屏档/竖屏档统一生效；关闭后只写当前选中的调音段",
                        checked = state.syncAll,
                        enabled = !busy,
                        onCheckedChange = { state.syncAll = it },
                    )
                }
                GroupSpacer()

                // ── 指引 ──
                Text(
                    text = "保存并生效约 1 秒静音 · 调音段按音量自动切换（低音量→低音量档）。" +
                        "完整的 virtual-bass / bass-enhancer / regulator 与 Profile 层在「高级」页，恢复原厂与保存按钮在「其他设置」页。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = tokens.screenPadding + 8.dp, vertical = 8.dp),
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// 第二页：高级调整（完整参数表 + Profile 层）
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun AdvancedTunePage(state: TunerState) {
    val tokens = LocalTokens.current
    val inset = Modifier.padding(horizontal = tokens.screenPadding)
    val snapshot = state.snapshot
    val busy = state.busy
    val tuningName = TUNINGS.firstOrNull { it.first == state.selected }?.second ?: state.selected

    PageScaffold {
        if (snapshot == null) {
            FolkCard(modifier = inset) {
                SettingRow(
                    title = "尚未读取到参数文件",
                    summary = "先到「主要调整」页点状态卡重读，确认 audio-lab 模块已安装且已授予 root",
                    onClick = { state.refreshNow() },
                )
            }
            return@PageScaffold
        }

        // ── 当前调音段提示 ──
        GroupSectionHeader("当前调音段：$tuningName")
        FolkCard(modifier = inset) {
            SettingRow(
                title = "以下参数全部作用于「$tuningName」",
                summary = "要换调音段去「主要调整」页展开「详细调整」后选调音段；「同步写入全部外放 tuning」对这里手调的每一项同样生效",
            )
        }
        GroupSpacer()

        // ── 完整参数分组 ──
        for ((title, tags, desc) in GROUPS) {
            GroupSectionHeader(title)
            FolkCard(modifier = inset) {
                if (desc.isNotEmpty()) {
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                for (tag in tags) {
                    val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                    FieldControl(
                        spec = spec,
                        values = state.curVals(tag),
                        enabled = !busy && snapshot != null,
                        onChange = { idx, v -> state.setVal(tag, idx, v) },
                    )
                }
            }
            GroupSpacer()
        }

        // ── Profile 层 ──
        val profileName = Dax.PROFILES.firstOrNull { it.first == state.profilePid }?.second
            ?: state.profilePid.toString()
        GroupSectionHeader("Profile 层（当前：$profileName）")
        FolkCard(modifier = inset) {
            Text(
                text = "DAX 场景档案（Dynamic/Movie/Music…）。下面 10 个参数只改当前 Profile 的 speaker 端点；第一页的核心开关是对全部 Profile 同时生效的。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            ChipGrid(
                options = Dax.PROFILES.map { it.second },
                columns = 2,
                selectedIndex = Dax.PROFILES.indexOfFirst { it.first == state.profilePid }.coerceAtLeast(0),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                enabledIndices = if (busy) emptySet() else Dax.PROFILES.indices.toSet(),
                onSelect = { state.profilePid = Dax.PROFILES[it].first },
            )
            val pf = state.profileFields
            val local = state.pEdits["P${state.profilePid}"]
            for (tag in PROFILE_TAGS) {
                val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
                val present = pf.containsKey(tag) || local?.containsKey(tag) == true
                if (!present) {
                    SettingRow(title = spec.label, summary = "本 Profile 无此参数")
                } else {
                    FieldControl(
                        spec = spec,
                        values = state.pCur(tag),
                        enabled = !busy,
                        onChange = { idx, v -> state.pSet(tag, idx, v) },
                    )
                }
            }
        }
        GroupSpacer()
    }
}

// ═══════════════════════════════════════════════════════════════
// 第三页：其他设置（保存/恢复/说明）
// ═══════════════════════════════════════════════════════════════

@Composable
internal fun OthersPage(state: TunerState) {
    val tokens = LocalTokens.current
    val inset = Modifier.padding(horizontal = tokens.screenPadding)
    val busy = state.busy

    PageScaffold {
        // ── 操作 ──
        GroupSectionHeader("操作")
        FolkCard(modifier = inset) {
            SettingRow(
                title = state.statusLine,
                summary = "挂载 ${state.mountedHash} · 参数 ${state.paramsHash}（点此重读）",
                enabled = !busy,
                onClick = { state.refreshNow() },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { state.saveAndApply() },
                    enabled = !busy && state.xmlText != null,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("保存并生效（约 1 秒静音）") }
                OutlinedButton(
                    onClick = { state.restoreOriginal() },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("恢复原厂（跨重启生效，可再次保存恢复调音）") }
                OutlinedButton(
                    onClick = { state.discardAndReload() },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("丢弃未保存的修改并重读") }
            }
        }
        GroupSpacer()

        // ── 说明 ──
        GroupSectionHeader("说明")
        FolkCard(modifier = inset) {
            SettingRow(
                title = "调音怎么生效",
                summary = "点「应用并生效」→ 把改动写入 /data/adb/audio-lab/params/dax-default.xml → 模块 apply.sh 同步成 /data/vendor/dolby/dax-extra.xml 的 Bass Boost（speaker_bb*）通道并热重建 DAX 库，原厂杜比保持不变。随后在系统「音质音效」里把音效选择设为 Bass Boost 即生效；切换原厂杜比与 Bass Boost 不断音、无需重启。",
            )
            SettingRow(
                title = "调音段怎么用",
                summary = "DAX 会按音量与横竖屏自动切换 tuning（小音量→低音量档）。在「主要调整」页展开「详细调整」后选要调的档依次手调单个参数；首屏音效档位（原厂/基础增强/平衡模式）与「极致低音」折叠里的三档会自动写低音量三段。",
            )
            SettingRow(
                title = "恢复原厂",
                summary = "恢复前会先把当前调音备份到 dax-default.xml.bak-<时间>，再摘掉模块挂载；重启后仍保持原厂。想再回到调音，重新载入并「保存并生效」即可。",
            )
            SettingRow(
                title = "数值单位",
                summary = "EQ 滑杆按 dB 显示（原始值 0.1 dB 步进）；其余参数显示 DAX 原始整数值，与 dax-default.xml 中一致。",
            )
            SettingRow(
                title = "出问题时",
                summary = "模块内置自动救砖兜底：重启卡住或音频异常时会自动回退挂载，也可在开机时用音量键触发救砖。本 App 不改任何系统分区文件。",
            )
        }
        GroupSpacer()

        // ── 关于 ──
        GroupSectionHeader("关于")
        FolkCard(modifier = inset) {
            SettingRow(
                title = "AudioLab 调音台 v0.9.0",
                summary = "双杜比 Bass Boost 方案：保留原厂杜比不动，调音写入 dax-extra.xml 的 speaker_bb* 通道；「音质音效」选择 Bass Boost 后热切换、不断音。配套内置 Bass Boost Hook（自动安装/更新）+ 首屏音质音效入口 + 写入后未选 Bass Boost 时的引导弹窗。",
            )
            RowDivider(true)
            SettingRow(
                title = "Bass Boost Hook 模块",
                summary = state.hookStatus + " · 包名 com.audiolab.dualboost · 需在 Vector/LSPosed 中启用并勾选「音质音效」与「系统框架」作用域",
            )
        }
        GroupSpacer()
    }
}

// ═══════════════════════════════════════════════════════════════
// 单元保护卡：红色开关；关掉会弹风险警告（大音量失去原厂限幅）
// ═══════════════════════════════════════════════════════════════

private val RiskRed = Color(0xFFD32F2F)
private const val PROTECT_WARN = "关闭单元保护后大音量可能会导致单元更快的老化甚至损坏风险！"
private const val VB_OFF_WARN = "关闭则可在小音量下获得满血低频效果，但大音量下可能会加速单元老化，请酌情使用。"

@Composable
private fun ProtectionCard(state: TunerState, busy: Boolean, inset: Modifier) {
    var confirmOff by remember { mutableStateOf(false) }
    val on = state.protectionOn
    FolkCard(modifier = inset) {
        SettingRow(
            title = "单元保护" + if (on) "（开启）" else "（已关闭）",
            summary = if (on) {
                "中低音量满血 · 大音量自动回到原厂限幅（应力 240/240/96/96、失真保护 + MBDrc 开）"
            } else {
                "高风险：大音量也在跑满档调音，只有模块底层硬上限兜底"
            },
            enabled = !busy,
            onClick = { if (on) confirmOff = true else state.setProtection(true) },
            trailing = {
                Switch(
                    checked = on,
                    enabled = !busy,
                    onCheckedChange = { v -> if (v) state.setProtection(true) else confirmOff = true },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = RiskRed,
                        checkedBorderColor = RiskRed,
                    ),
                )
            },
        )
        if (!on) {
            RowDivider(true)
            Text(
                text = PROTECT_WARN,
                style = MaterialTheme.typography.bodySmall,
                color = RiskRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }

        // ── 虚拟低音开关（关掉 = 低频交回真单元硬推）──
        RowDivider(true)
        SwitchRow(
            title = "虚拟低音",
            summary = if (state.vbOn) {
                "开：低频由谐波合成，真单元不硬推下潜段（默认）"
            } else {
                "关：低频整段交回真单元硬推，分频点与 EQ 收敛不再生效"
            },
            checked = state.vbOn,
            enabled = !busy,
            onCheckedChange = { state.chooseVbEnabled(it) },
        )

        if (!state.vbOn) {
            RowDivider(true)
            Text(
                text = VB_OFF_WARN,
                style = MaterialTheme.typography.bodySmall,
                color = RiskRed,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        } else {
            // ── 虚拟低音分区（低音由谁发声：真单元 or 虚拟低音）──
            RowDivider(true)
            Text(
                text = "虚拟低音分区 · 分频点以下改由虚拟低音发声",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 2.dp),
            )
            VB_ZONES.forEachIndexed { i, z ->
                if (i > 0) RowDivider(true)
                ChoiceRow(
                    title = z.first,
                    selected = state.vbCut == z.second,
                    summary = when (z.second) {
                        240 -> "240 Hz 以下全虚拟：真单元不碰下潜段，最省单元"
                        180 -> "180 Hz 以下虚拟：与实测「120 Hz 已明显变小」对齐（默认）"
                        else -> "140 Hz 以下虚拟：真单元多发声，低频量感最足"
                    },
                    onClick = { if (!busy) state.chooseVbZone(z.second) },
                )
            }

            // ── 低频 EQ 收敛 ──
            RowDivider(true)
            SwitchRow(
                title = "低频 EQ 收敛",
                summary = if (state.eqGuard) "开启：可改善单元寿命" else "关闭：更好的低音效果",
                checked = state.eqGuard,
                enabled = !busy,
                onCheckedChange = { state.chooseEqGuard(it) },
            )
        }
    }

    if (confirmOff) {
        AlertDialog(
            onDismissRequest = { confirmOff = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = RiskRed) },
            title = { Text("关闭单元保护？") },
            text = {
                Text(
                    PROTECT_WARN + "\n\n" +
                        "保护开启时：中低音量仍走满档调音，只有大音量档写回原厂限幅" +
                        "（应力 240/240/96/96、失真保护与 MBDrc 打开）。\n" +
                        "模块底层还有一道硬性单元上限，但高音量长时间满档仍会加速单元老化。",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmOff = false
                    state.setProtection(false)
                }) { Text("仍然关闭", color = RiskRed, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmOff = false }) { Text("保持开启") }
            },
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// 通用参数控件：BOOL → 开关行；SCALAR / LIST / ATTRS → 按子项展开滑杆
// ═══════════════════════════════════════════════════════════════

@Composable
private fun FieldControl(
    spec: FSpec,
    values: List<Int>,
    enabled: Boolean,
    onChange: (Int, Int) -> Unit,
) {
    when (spec.kind) {
        FKind.BOOL -> SwitchRow(
            title = spec.label,
            summary = spec.note.ifEmpty { null },
            checked = values.firstOrNull() != 0,
            enabled = enabled,
            onCheckedChange = { onChange(0, if (it) 1 else 0) },
        )
        else -> {
            val n = if (spec.kind == FKind.SCALAR) 1 else spec.subLabels.size.coerceAtLeast(1)
            for (i in 0 until n) {
                val sub = spec.subLabels.getOrNull(i)
                val title = if (sub != null && n > 1) "${spec.label} · $sub" else spec.label
                val cur = values.getOrElse(i) { 0 }
                SliderRow(
                    title = title,
                    value = cur.toFloat(),
                    valueLabel = "$cur",
                    valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
                    summary = if (i == 0) spec.note.ifEmpty { null } else null,
                    enabled = enabled,
                    onChange = { onChange(i, it.toInt()) },
                )
            }
        }
    }
}