package com.folkshell.shell.tuner

import android.content.Context
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// ── 调音段 / 预设 / 分组 ─────────────────────────────────────

/** DAX 的 tuning 段：按音量与横竖屏自动切换 */
internal val TUNINGS: List<Pair<String, String>> = listOf(
    "speaker_volume_low" to "低音量档",
    "speaker_volume_high" to "高音量档",
    "speaker_landscape" to "横屏档",
    "speaker_portrait" to "竖屏档",
    "headphone" to "耳机",
    "unknown" to "未知输出",
)

/** 第一页「核心参数」里的滑杆：(标签, 第几个值, 显示名) */
internal val CORE_SLIDERS: List<Triple<String, Int, String>> = listOf(
    Triple("virtual-bass-harmgains", 1, "谐波 2 次增益（低频听感主力）"),
    Triple("virtual-bass-harmgains", 2, "谐波 3 次增益（让低频“有形”）"),
    Triple("virtual-bass-overall-gain", 0, "虚拟低频总增益"),
    Triple("virtual-bass-mix-freqs", 0, "低频点位 · 混入下限 Hz"),
    Triple("virtual-bass-mix-freqs", 1, "低频点位 · 混入上限 Hz"),
    Triple("volume-modeler-calibration", 0, "小音量响度补偿（低音量被削调它）"),
)

/** 第二页「高级调整」的完整参数分组：(标题, 标签列表, 说明) */
internal val GROUPS: List<Triple<String, List<String>, String>> = listOf(
    Triple("虚拟低频合成 virtual-bass", listOf(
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
        "regulator-enable", "bass-mbdrc-enable", "regulator-speaker-dist-enable", "regulator-stress-amount",
        "regulator-overdrive", "regulator-distortion-slope", "regulator-timbre-preservation",
    ), "放宽保护=低频真出来；大音量有破音/损坏风险。MBDrc=低音动态压缩（压鼓点），定稿 v6 已关"),
    Triple("音量与响度（tuning 层）", listOf("volume-modeler-calibration"), ""),
)

/** Profile 层的参数（只改当前 Profile 的 speaker 端点） */
internal val PROFILE_TAGS: List<String> = listOf(
    "virtual-bass-process-enable", "bass-enhancer-enable",
    "volume-leveler-enable", "volume-leveler-amount",
    "volmax-boost", "ieq-enable", "ieq-amount",
    "calibration-boost", "virtualizer-enable", "hearing-protection-enable",
)

// ── 音效档位：首屏三档（原厂 / 基础增强 / 平衡模式）+「极致低音」折叠三档 ─────────
// 底座：定稿 v6（v0.1.8 音效）——低音量三档（low / landscape / portrait）EQ 提档、
// 关低音动态压缩 MBDrc、关 regulator（应力 432,432,224,224、失真保护关）、
// 虚拟低频谐波加强、响度补偿 240；高音量档保持原厂保护不动。
// 0 档「原厂」= restore.sh 摘掉全部挂载（DAX + stream_volumes）。
// 1 档「基础增强」= v6，杜比低音增强关；2 档「平衡模式」= v6 + 杜比低音增强开。
// 3~5 档收在「极致低音」折叠里，是 v0.3.3 时代的偏重三档（按低音由弱到强排序）：
//   3 旧「基础增强」= 平衡模式同款（v6 + 低音增强开）；
//   4 旧「平衡模式」= 再提高 EQ / 谐波 / 校准 / 应力 / 低音增强幅度；
//   5 旧「极致低音」= EQ 20/19/17/15/11/8/5/3 dB + 谐波/应力/增强全拉满（模块硬上限钳制）。
// 注：+6 dB 小音量电平补偿在 stream_volumes.xml（模块挂载），App 不改该文件。
// 每档都显式写全 EQ 20 段与全部差异字段，档位间来回切换不会残留上一档的参数。

internal fun attrsOf(tag: String, values: List<Int>): String =
    buildAttrs(Dax.SPECS.first { it.tag == tag }, values)

private val PRESET_BAND_FREQS = listOf(
    47, 141, 234, 328, 469, 656, 844, 1031, 1313, 1688,
    2250, 3000, 3750, 4688, 5813, 7125, 9000, 11250, 13875, 19688,
)

/** 音效档位：0 原厂 / 1 基础增强 / 2 平衡模式（首屏）；3~5 为「极致低音」折叠内旧版偏重三档（低→高） */
internal val GEARS: List<Pair<String, String>> = listOf(
    "原厂" to "不加载模块调音：点「应用并生效」后摘掉 DAX 与电平补偿挂载，完全恢复出厂声音（重启后保持原厂）",
    "基础增强" to "v0.1.8 原味定稿 v6：EQ 47/141=15、234=13、328=11、469=6、656=4.5dB；杜比低音增强关；谐波 -320/88/104/120、总增益 44、响度补偿 240；应力 432/432/224/224（虚拟低音按上面的分区叠加）",
    "平衡模式" to "在基础增强之上开杜比低音增强（bass-enhancer-enable=true，boost 192 / 截止 200Hz / 宽度 16），EQ 与其余参数同基础增强",
    "偏重 · 一档（旧基础增强）" to "旧版「基础增强」：与上面平衡模式同款（v6 + 杜比低音增强开），放在折叠里方便按低音强弱连续对比",
    "偏重 · 二档（旧平衡模式）" to "旧版「平衡模式」：EQ 16.5/16/14.5/12.5/8/5.5/3dB，谐波 -320/104/120/136、总增益 54、响度补偿 280、应力 480/480/240/240（模块钳制到 432/432/224/224）、低音增强 boost 256 / 截止 220Hz / 宽度 20",
    "偏重 · 三档（旧极致低音）" to "旧版「极致低音」：EQ 20/19/17/15/11/8/5/3dB（含 1031Hz），谐波 -320/128/144/160、总增益 72、响度补偿 360、应力 512/512/256/256（模块钳制到 432/432/224/224）、低音增强 boost 384 / 截止 250Hz / 宽度 28",
)

/** 1~5 档的 tuning 层参数（0 档原厂不写参数） */
private class GearTune(
    val eq: Map<Int, Int>,
    val harmGains: List<Int>,
    val overallGain: Int,
    val calibration: Int,
    val stress: List<Int>,
    val enhancerBoost: Int,
    val enhancerCutoff: Int,
    val enhancerWidth: Int,
    val bassOn: Boolean,
)

private val GEAR_TUNES: Map<Int, GearTune> = mapOf(
    // 1 基础增强 = v0.1.8 音效（定稿 v6）原味：杜比低音增强关
    1 to GearTune(
        eq = mapOf(47 to 150, 141 to 150, 234 to 130, 328 to 110, 469 to 60, 656 to 45),
        harmGains = listOf(-320, 88, 104, 120), overallGain = 44, calibration = 240,
        stress = listOf(432, 432, 224, 224), enhancerBoost = 192, enhancerCutoff = 200, enhancerWidth = 16,
        bassOn = false,
    ),
    // 2 平衡模式 = 基础增强 + 杜比低音增强开
    2 to GearTune(
        eq = mapOf(47 to 150, 141 to 150, 234 to 130, 328 to 110, 469 to 60, 656 to 45),
        harmGains = listOf(-320, 88, 104, 120), overallGain = 44, calibration = 240,
        stress = listOf(432, 432, 224, 224), enhancerBoost = 192, enhancerCutoff = 200, enhancerWidth = 16,
        bassOn = true,
    ),
    // 3 偏重一档（旧基础增强）= 平衡模式同款
    3 to GearTune(
        eq = mapOf(47 to 150, 141 to 150, 234 to 130, 328 to 110, 469 to 60, 656 to 45),
        harmGains = listOf(-320, 88, 104, 120), overallGain = 44, calibration = 240,
        stress = listOf(432, 432, 224, 224), enhancerBoost = 192, enhancerCutoff = 200, enhancerWidth = 16,
        bassOn = true,
    ),
    // 4 偏重二档（旧平衡模式）= 旧版调音 + 低音增强开（应力 480 由模块钳制到 432）
    4 to GearTune(
        eq = mapOf(47 to 165, 141 to 160, 234 to 145, 328 to 125, 469 to 80, 656 to 55, 844 to 30),
        harmGains = listOf(-320, 104, 120, 136), overallGain = 54, calibration = 280,
        stress = listOf(480, 480, 240, 240), enhancerBoost = 256, enhancerCutoff = 220, enhancerWidth = 20,
        bassOn = true,
    ),
    // 5 偏重三档（旧极致低音）= 旧版拉满（应力 512 由模块钳制到 432）
    5 to GearTune(
        eq = mapOf(47 to 200, 141 to 190, 234 to 170, 328 to 150, 469 to 110, 656 to 80, 844 to 50, 1031 to 30),
        harmGains = listOf(-320, 128, 144, 160), overallGain = 72, calibration = 360,
        stress = listOf(512, 512, 256, 256), enhancerBoost = 384, enhancerCutoff = 250, enhancerWidth = 28,
        bassOn = true,
    ),
)

/** 档位只写这三个低音量段；高音量档是否写满档由「单元保护」开关决定 */
internal val GEAR_TUNINGS: List<String> = listOf(
    "speaker_volume_low", "speaker_landscape", "speaker_portrait",
)

/** 原厂大音量档 EQ（20 段，0.1 dB）：保护开启时高音量档原样写回它 */
private val STOCK_HIGH_EQ: Map<Int, Int> = mapOf(
    47 to 0, 141 to 0, 234 to -68, 328 to -44, 469 to -103, 656 to -109, 844 to -105,
    1031 to -50, 1313 to -40, 1688 to -44, 2250 to -111, 3000 to -184, 3750 to -192,
    4688 to -164, 5813 to -32, 7125 to 30, 9000 to 10, 11250 to 76, 13875 to 76, 19688 to 62,
)

/**
 * 「单元保护」开启时高音量档写入的整套参数 = 原厂 stock 大音量档。
 * 中低音量三个段不受影响（满血），只有高音量被拉回原厂限幅状态。
 */
private fun protectHighEdits(): TunerEdits {
    val e = TunerEdits()
    for (f in PRESET_BAND_FREQS) {
        val v = STOCK_HIGH_EQ[f] ?: 0
        e.bands[f] = v to v
    }
    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(35, 160))
    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(94, 469))
    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(100, 1500))
    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", listOf(-1452, 48, 48, 48))
    e.fields["virtual-bass-subgains"] = attrsOf("virtual-bass-subgains", listOf(-32, -144, -192))
    e.fields["virtual-bass-hybgains"] = attrsOf("virtual-bass-hybgains", listOf(0, -320, -320, -134, -320, -320))
    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(0))
    e.fields["virtual-bass-blend-linear-gain"] = attrsOf("virtual-bass-blend-linear-gain", listOf(-25))
    e.fields["volume-modeler-calibration"] = attrsOf("volume-modeler-calibration", listOf(0))
    e.fields["regulator-stress-amount"] = attrsOf("regulator-stress-amount", listOf(240, 240, 96, 96))
    e.fields["regulator-speaker-dist-enable"] = attrsOf("regulator-speaker-dist-enable", listOf(1))
    e.fields["regulator-enable"] = attrsOf("regulator-enable", listOf(1))
    e.fields["bass-mbdrc-enable"] = attrsOf("bass-mbdrc-enable", listOf(1))
    e.fields["bass-enhancer-boost"] = attrsOf("bass-enhancer-boost", listOf(192))
    e.fields["bass-enhancer-cutoff-frequency"] = attrsOf("bass-enhancer-cutoff-frequency", listOf(200))
    e.fields["bass-enhancer-width"] = attrsOf("bass-enhancer-width", listOf(16))
    return e
}

/** 小音量电平补偿档位（模块侧模板）：(值, 标题) */
internal val SV_MODES: List<Pair<String, String>> = listOf(
    "std" to "+6 dB（默认，小音量最足）",
    "low" to "+3 dB（折中，最低音量稍轻）",
    "off" to "关闭（原厂电平，最低音量最小）",
)

// ── 虚拟低音分区（按实测下潜划界）────────────────────────────
// 实测（低音扫频）：80 Hz 基本不可闻、120 Hz 明显变小 → 140 Hz 以下真实单元基本无输出，
// 继续加 EQ 只是白推冲程 + 加热音圈且听不到。因此把「分频点」以下全部交给虚拟低音合成：
//   基频提取上限 = 分频点；谐波混回 = 分频点 ~ 3×；两段谐波起始点 = 分频点 / 2×。
// 分频点越低 → 越少内容被虚拟化（真实单元保真更多，但下潜段越容易过载）。
internal val VB_ZONES: List<Pair<String, Int>> = listOf(
    "最大寿命" to 240,
    "平衡" to 180,
    "最佳低音" to 140,
)

/** 分频点对应的谐波增益与总增益（虚拟化内容越多，谐波要越足） */
private fun zoneHarm(cut: Int): List<Int> = when (cut) {
    240 -> listOf(-320, 128, 144, 160)
    180 -> listOf(-320, 112, 128, 144)
    else -> listOf(-320, 96, 112, 128)
}

private fun zoneGain(cut: Int): Int = when (cut) {
    240 -> 72
    180 -> 60
    else -> 48
}

/**
 * 把一档分区写进某个 tuning 的待写入改动。
 * eqZero=true 时把低于分频点的 EQ 归零（那些频段单元做不出来，只会空推冲程）。
 */
private fun applyZoneInto(e: TunerEdits, cut: Int, eqZero: Boolean) {
    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(30, cut))
    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(cut, cut * 3))
    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(cut, cut * 2))
    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", zoneHarm(cut))
    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(zoneGain(cut)))
    if (eqZero) {
        for (f in PRESET_BAND_FREQS) if (f < cut) e.bands[f] = 0 to 0
    }
}

private fun gearTuningEdits(t: GearTune): TunerEdits {
    val e = TunerEdits()
    for (f in PRESET_BAND_FREQS) {
        val v = t.eq[f] ?: 0
        e.bands[f] = v to v
    }
    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(35, 160))
    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(100, 400))
    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(120, 320))
    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", t.harmGains)
    e.fields["virtual-bass-subgains"] = attrsOf("virtual-bass-subgains", listOf(-24, -96, -120))
    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(t.overallGain))
    e.fields["virtual-bass-blend-linear-gain"] = attrsOf("virtual-bass-blend-linear-gain", listOf(-8))
    e.fields["volume-modeler-calibration"] = attrsOf("volume-modeler-calibration", listOf(t.calibration))
    e.fields["regulator-stress-amount"] = attrsOf("regulator-stress-amount", t.stress)
    e.fields["regulator-speaker-dist-enable"] = attrsOf("regulator-speaker-dist-enable", listOf(0))
    e.fields["regulator-enable"] = attrsOf("regulator-enable", listOf(0))
    e.fields["bass-mbdrc-enable"] = attrsOf("bass-mbdrc-enable", listOf(0))
    e.fields["bass-enhancer-boost"] = attrsOf("bass-enhancer-boost", listOf(t.enhancerBoost))
    e.fields["bass-enhancer-cutoff-frequency"] = attrsOf("bass-enhancer-cutoff-frequency", listOf(t.enhancerCutoff))
    e.fields["bass-enhancer-width"] = attrsOf("bass-enhancer-width", listOf(t.enhancerWidth))
    return e
}

/** 9 个 Profile 的 speaker 端点：虚拟低音按开关、杜比低音增强按档位、音量均衡关 */
private fun gearProfileEdits(vbOn: Boolean, bassOn: Boolean): Map<String, String> = mapOf(
    "virtual-bass-process-enable" to attrsOf("virtual-bass-process-enable", listOf(if (vbOn) 1 else 0)),
    "bass-enhancer-enable" to attrsOf("bass-enhancer-enable", listOf(if (bassOn) 1 else 0)),
    "volume-leveler-enable" to attrsOf("volume-leveler-enable", listOf(0)),
    "volume-leveler-amount" to attrsOf("volume-leveler-amount", listOf(0)),
)

internal fun fmtDb(raw: Int): String = "%+.1f dB".format(raw / 10.0)

/** 从原始属性串解析各类型数值 */
internal fun parseAttrs(spec: FSpec, raw: String?): List<Int> {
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

// ── 调音台状态与动作 ─────────────────────────────────────────

/**
 * 整个 App 共享的一份调音台状态。
 * 改动缓存在 [edits] / [pEdits]，点「保存并生效」时才合并进 XML 并写回设备。
 */
class TunerState(
    private val scope: CoroutineScope,
    private val appContext: Context,
) {

    var xmlText by mutableStateOf<String?>(null)
    var selected by mutableStateOf("speaker_volume_low")
    var profilePid by mutableStateOf(0)
    var statusLine by mutableStateOf("正在读取参数文件…")
    var mountedHash by mutableStateOf("-")
    var paramsHash by mutableStateOf("-")
    var busy by mutableStateOf(false)
    /** 正在写参数文件 / 热生效（用于全屏「正在写入音效，请勿关闭软件」弹窗） */
    var applying by mutableStateOf(false)
    /** 写入完成后若系统音效选择不是 Bass Boost，弹出提示（含可点击的「点击这里」） */
    var showBassBoostHint by mutableStateOf(false)
    /** Bass Boost 当前是否真正生效（flag=1 且 Dolby 设备是 speaker_bb*） */
    var bbActive by mutableStateOf(false)
    /** 双杜比 OEM extra 是否就绪（audio_lab_bb_ready=1） */
    var bbReady by mutableStateOf(false)
    /** 内置 Hook 模块安装状态文案 */
    var hookStatus by mutableStateOf("检测中…")
    var syncAll by mutableStateOf(true)

    /** 选中的档位：0 原厂 / 1 基础增强 / 2 平衡模式（首屏）；3~5 极致低音折叠内旧版三档（低→高） */
    var gearSel by mutableStateOf(1)
    /** 最近一次成功应用（或恢复原厂）的档位；-1 = 未记录（刚打开 App / 手动改参数后） */
    var gearApplied by mutableStateOf(-1)
    /** 单元保护：开 = 高音量档写回原厂限幅参数（中低音量不受影响）；关 = 高音量也写满档 */
    var protectionOn by mutableStateOf(true)
    /** 小音量电平补偿档位：std(+6) / low(+3) / off(原厂) */
    var svMode by mutableStateOf("std")
    /** 虚拟低音分频点：240 / 180 / 140（以下全部交给虚拟低音合成） */
    var vbCut by mutableStateOf(180)
    /** 低频 EQ 收敛：开 = 低于分频点的 EQ 归零，不空推冲程 */
    var eqGuard by mutableStateOf(true)
    /** 虚拟低音：开 = 低频靠谐波合成（默认）；关 = 真单元硬推低频（小音量满血，大音量加速老化） */
    var vbOn by mutableStateOf(true)

    val edits: SnapshotStateMap<String, TunerEdits> = mutableStateMapOf()
    val pEdits: SnapshotStateMap<String, SnapshotStateMap<String, String>> = mutableStateMapOf()

    /** 当前选中 tuning 段的解析结果（只读） */
    val snapshot: TuningSnapshot? by derivedStateOf { xmlText?.let { Dax.parse(it, selected) } }

    /** 当前选中 Profile 的 speaker 端点字段（只读） */
    val profileFields: Map<String, String> by derivedStateOf {
        xmlText?.let { Dax.parseProfile(it, profilePid, "speaker") } ?: emptyMap()
    }

    fun edOf(tuning: String): TunerEdits = edits.getOrPut(tuning) { TunerEdits() }

    fun pedOf(pid: Int): SnapshotStateMap<String, String> = pEdits.getOrPut("P$pid") { mutableStateMapOf() }

    // ---- tuning 层读写 ----

    /** 当前段某参数的当前值（优先未保存改动） */
    fun curVals(tag: String): List<Int> {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return listOf(0)
        val raw = edits[selected]?.fields?.get(tag) ?: snapshot?.fields?.get(tag)
        return parseAttrs(spec, raw)
    }

    fun setVal(tag: String, idx: Int, v: Int) {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return
        val e = edOf(selected)
        val vals = parseAttrs(spec, e.fields[tag] ?: snapshot?.fields?.get(tag)).toMutableList()
        while (vals.size <= idx) vals.add(0)
        vals[idx] = v
        e.fields[tag] = buildAttrs(spec, vals)
    }

    /** 当前段某 EQ 频点的增益（原始 0.1dB） */
    fun bandVal(freq: Int): Int {
        edits[selected]?.bands?.get(freq)?.let { return it.first }
        return snapshot?.bands?.firstOrNull { it.frequency == freq }?.gainLeft ?: 0
    }

    fun setBand(freq: Int, raw: Int) {
        edOf(selected).bands[freq] = raw to raw
    }

    // ---- profile 层读写 ----

    /** 当前 Profile 某参数的当前值（优先未保存改动） */
    fun pCur(tag: String): List<Int> {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return listOf(0)
        val raw = pEdits["P$profilePid"]?.get(tag) ?: profileFields[tag]
        return parseAttrs(spec, raw)
    }

    /** 只改当前 Profile */
    fun pSet(tag: String, idx: Int, v: Int) {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return
        val m = pedOf(profilePid)
        val vals = parseAttrs(spec, m[tag] ?: profileFields[tag]).toMutableList()
        while (vals.size <= idx) vals.add(0)
        vals[idx] = v
        m[tag] = buildAttrs(spec, vals)
    }

    /** 对全部 9 个 Profile 生效（第一页核心开关用） */
    fun pSetAll(tag: String, idx: Int, v: Int) {
        val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: return
        val text = xmlText ?: return
        for ((pid, _) in Dax.PROFILES) {
            val m = pedOf(pid)
            val base = m[tag] ?: Dax.parseProfile(text, pid, "speaker")[tag]
            val vals = parseAttrs(spec, base).toMutableList()
            while (vals.size <= idx) vals.add(0)
            vals[idx] = v
            m[tag] = buildAttrs(spec, vals)
        }
    }

    // ---- 动作 ----

    fun refreshNow() {
        scope.launch {
            busy = true
            try {
                refresh()
            } finally {
                busy = false
            }
        }
    }

    private suspend fun refresh() {
        // 顺带确保内置 Bass Boost Hook APK 已安装/更新（同签名覆盖，已有版本会快速跳过）
        hookStatus = DualBoostHook.ensureInstalled(appContext)
        val t = Dax.load()
        xmlText = t
        mountedHash = Dax.mountedHash()
        paramsHash = Dax.paramsHash()
        val bbFlag = Root.run("settings get global audio_lab_bassboost 2>/dev/null").trim()
        bbReady = Root.run("settings get global audio_lab_bb_ready 2>/dev/null").trim() == "1"
        val dolbyDev = Dax.currentDolbyDevice()
        bbActive = bbFlag == "1" && dolbyDev.startsWith("speaker_bb")
        protectionOn = t?.let { Dax.boolOf(it, "speaker_volume_high", "regulator-enable") } ?: true
        svMode = Dax.readSvMode()
        // 分区与收敛状态从低音量档反推（DAX 参数即状态，重装/重启不丢）
        val lowSnap = t?.let { Dax.parse(it, "speaker_volume_low") }
        if (lowSnap != null) {
            val srcSpec = Dax.SPECS.first { it.tag == "virtual-bass-src-freqs" }
            val hi = parseAttrs(srcSpec, lowSnap.fields["virtual-bass-src-freqs"]).getOrElse(1) { 180 }
            vbCut = VB_ZONES.map { it.second }.minByOrNull { kotlin.math.abs(it - hi) } ?: 180
            eqGuard = lowSnap.bands.firstOrNull { it.frequency == 47 }?.let { it.gainLeft == 0 } ?: true
        }
        // 虚拟低音开关状态从 Profile 0 speaker 端点的 virtual-bass-process-enable 反推
        vbOn = t?.let { Dax.parseProfile(it, 0, "speaker")["virtual-bass-process-enable"] }
            ?.let { !it.contains("false") } ?: true
        statusLine = when {
            t == null -> "读取失败：确认 audio-lab 模块已安装且有 root"
            bbActive -> "已生效 ✓ · Bass Boost 已选中（$dolbyDev）"
            bbReady -> "已写入 ✓ · 请在下方「音质音效」中把音效选择设为 Bass Boost"
            else -> "已读取 ${t.length} 字节 · 当前为原厂杜比（Bass Boost 通道未启用）"
        }
    }

    /** 保存并生效：合并改动 → 写参数文件 → apply.sh 热生效 → 重读 */
    fun saveAndApply() {
        val base = xmlText ?: run {
            statusLine = "合并失败：XML 丢失"
            return
        }
        scope.launch {
            busy = true
            applying = true
            try {
                var text: String? = base
                // 写入所有有改动的 tuning（档位预设固定写 3 个低音量段，手改只动当前段），
                // 不依赖「同步写入」开关，避免档位切换时只写了一半
                val targets = edits.keys.filter { edits[it]?.isEmpty() == false }
                for (t in targets) {
                    val e = edits[t]
                    if (e != null && !e.isEmpty()) {
                        text = text?.let { Dax.edit(it, t, e) }
                    }
                }
                for ((k, v) in pEdits) {
                    val pid = k.removePrefix("P").toIntOrNull()
                    if (pid != null && v.isNotEmpty()) {
                        text = text?.let { Dax.editProfile(it, pid, "speaker", v) }
                    }
                }
                if (text == null) {
                    statusLine = "合并失败：XML 丢失"
                    return@launch
                }
                if (!Dax.save(text)) {
                    statusLine = "写入参数文件失败"
                    return@launch
                }
                statusLine = "已写入，正在热生效…"
                val r = Dax.apply()
                clearEdits()
                refresh()
                val ok = r.startsWith("applied")
                statusLine = if (ok) "已生效 ✓ · $r" else "生效失败 ✗ · $r"
                if (ok) {
                    gearApplied = if (gearSel == 0) -1 else gearSel
                    // 写入完成后：系统音效选择若还不是 Bass Boost，提示用户去「音质音效」切过去
                    if (!Dax.bassBoostEffective()) showBassBoostHint = true
                }
            } finally {
                applying = false
                busy = false
            }
        }
    }

    /** 恢复原厂：备份当前调音 → restore.sh 摘掉挂载 → 读系统原厂文件显示 */
    fun restoreOriginal() {
        scope.launch {
            busy = true
            applying = true
            try {
                statusLine = "正在恢复原厂…"
                Dax.backupParams()
                val r = Dax.restore()
                clearEdits()
                val live = Dax.loadLive()
                xmlText = live
                mountedHash = Dax.mountedHash()
                paramsHash = Dax.paramsHash()
                statusLine = when {
                    !r.startsWith("restored") -> "回滚不完整 ✗ · $r"
                    live == null -> "已恢复原厂 ✓ · 但读取原厂文件失败: $r"
                    else -> "已恢复原厂 ✓（重启保持原厂，原调音已备份）· $r"
                }
                if (r.startsWith("restored")) {
                    gearApplied = 0
                    bbActive = false
                    bbReady = false
                    showBassBoostHint = false
                }
            } finally {
                applying = false
                busy = false
            }
        }
    }

    /** 丢弃所有未保存的改动并重新读参数文件 */
    fun discardAndReload() {
        scope.launch {
            busy = true
            try {
                clearEdits()
                refresh()
            } finally {
                busy = false
            }
        }
    }

    /** 第一页选档：0 原厂（不写参数，应用时走 restore.sh）；1~3 载入对应档位的未保存改动（3 个低音量段 + 9 个 Profile） */
    fun selectGear(i: Int) {
        if (i !in GEARS.indices) return
        clearEdits()
        gearSel = i
        if (i == 0) {
            statusLine = "已选「原厂」（未生效）· 点「应用并生效」摘掉模块挂载，恢复出厂调音"
            return
        }
        val tune = GEAR_TUNES[i] ?: return
        val te = gearTuningEdits(tune)
        for (t in GEAR_TUNINGS) {
            val e = edOf(t)
            te.bands.forEach { (k, v) -> e.bands[k] = v }
            te.fields.forEach { (k, v) -> e.fields[k] = v }
            // 分区覆盖：虚拟低音范围 + （可选）分频点以下 EQ 归零
            // 虚拟低音关掉时不写分区、也不收敛 EQ —— 低频整段交回真单元硬推（小音量满血）
            if (vbOn) applyZoneInto(e, vbCut, eqGuard)
        }
        // 高音量档：保护开 → 原厂限幅参数（大音量回到原厂状态）；
        // 保护关 → 与低音量同款满档（模块底层仍有硬性单元上限）
        val he = edOf("speaker_volume_high")
        if (protectionOn) {
            val ht = protectHighEdits()
            ht.bands.forEach { (k, v) -> he.bands[k] = v }
            ht.fields.forEach { (k, v) -> he.fields[k] = v }
        } else {
            te.bands.forEach { (k, v) -> he.bands[k] = v }
            te.fields.forEach { (k, v) -> he.fields[k] = v }
            if (vbOn) applyZoneInto(he, vbCut, eqGuard)
        }
        val pe = gearProfileEdits(vbOn, tune.bassOn)
        for ((pid, _) in Dax.PROFILES) {
            val m = pedOf(pid)
            pe.forEach { (k, v) -> m[k] = v }
        }
        statusLine = "已选「${GEARS[i].first}」（未生效）· 点「应用并生效」写入并热生效"
    }

    /**
     * 单元保护开关：改完立刻把当前档位按新保护状态重写一遍并热生效，
     * 避免出现「开关看着变了、实际挂载还是旧参数」。
     */
    fun setProtection(on: Boolean) {
        if (busy) {
            statusLine = "正在生效中，稍后再切保护开关"
            return
        }
        protectionOn = on
        if (gearSel == 0) {
            statusLine = if (on) "单元保护已开启（原厂档本身即原厂限幅）" else "当前是原厂档，无需关闭保护"
            return
        }
        selectGear(gearSel)
        statusLine = if (on) {
            "单元保护已开启：高音量档写回原厂限幅，中低音量仍满血，正在热生效…"
        } else {
            "单元保护已关闭（高风险）：高音量档写入满档调音，正在热生效…"
        }
        saveAndApply()
    }

    /** 换虚拟低音分区（240 / 180 / 140）：重写档位并立刻热生效 */
    fun chooseVbZone(cut: Int) {
        if (busy || cut == vbCut) return
        vbCut = cut
        if (gearSel == 0) {
            statusLine = "当前是原厂档：分区参数要选一个音效档位才会写入"
            return
        }
        selectGear(gearSel)
        statusLine = "虚拟低音分区：$cut Hz 以下全虚拟，正在热生效…"
        saveAndApply()
    }

    /** 低频 EQ 收敛开关：把低于分频点的 EQ 归零（那些频段单元做不出来，只会空推冲程） */
    fun chooseEqGuard(on: Boolean) {
        if (busy || on == eqGuard) return
        eqGuard = on
        if (gearSel == 0) {
            statusLine = if (on) "EQ 收敛已开（原厂档不写参数）" else "EQ 收敛已关（原厂档不写参数）"
            return
        }
        selectGear(gearSel)
        statusLine = if (on) {
            "EQ 收敛已开：${vbCut} Hz 以下 EQ 归零，低频全部由虚拟低音补，正在热生效…"
        } else {
            "EQ 收敛已关：分频点以下仍保留 EQ 提升（冲程/发热上升），正在热生效…"
        }
        saveAndApply()
    }

    /** 虚拟低音开关：关掉则低频整段交回真单元硬推（小音量满血，大音量加速老化） */
    fun chooseVbEnabled(on: Boolean) {
        if (busy || on == vbOn) return
        vbOn = on
        if (gearSel == 0) {
            statusLine = if (on) "虚拟低音已开（原厂档不写参数）" else "当前是原厂档：要先选一个音效档位才会写入"
            return
        }
        selectGear(gearSel)
        statusLine = if (on) {
            "虚拟低音已开：低频由谐波合成，真单元不硬推下潜段，正在热生效…"
        } else {
            "虚拟低音已关：低频交回真单元，小音量满血但大音量会加速老化，正在热生效…"
        }
        saveAndApply()
    }

    /** 小音量电平补偿档位：写 params/sv.mode → apply.sh 拷对应模板并重挂 → 重读 */
    fun chooseSvMode(mode: String) {
        if (busy || mode == svMode) return
        scope.launch {
            busy = true
            applying = true
            try {
                statusLine = "正在切换电平补偿…"
                if (!Dax.writeSvMode(mode)) {
                    statusLine = "写入 sv.mode 失败（root 权限？）"
                    return@launch
                }
                svMode = mode
                val r = Dax.apply()
                refresh()
                val ok = r.startsWith("applied")
                statusLine = if (ok) "电平补偿已生效 ✓ · $r" else "生效失败 ✗ · $r"
                if (ok && !Dax.bassBoostEffective()) showBassBoostHint = true
            } finally {
                applying = false
                busy = false
            }
        }
    }

    /** 第一页「应用并生效」：选了原厂且没有手改 → restore.sh 恢复原厂；否则合并写入 + apply.sh 热生效 */
    fun applyGear() {
        val hasEdits = edits.values.any { !it.isEmpty() } || pEdits.values.any { it.isNotEmpty() }
        if (gearSel == 0 && !hasEdits) {
            restoreOriginal()
        } else {
            saveAndApply()
        }
    }

    private fun clearEdits() {
        edits.values.forEach { it.clear() }
        edits.clear()
        pEdits.values.forEach { it.clear() }
        pEdits.clear()
    }
}