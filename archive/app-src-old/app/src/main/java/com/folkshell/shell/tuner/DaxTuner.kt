package com.folkshell.shell.tuner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Root 命令执行。基于 APatch 的 su，不依赖任何三方库。 */
object Root {
    suspend fun run(cmd: String): String = withContext(Dispatchers.IO) {
        try {
            val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader(Charsets.UTF_8).readText()
            p.waitFor()
            out.trim()
        } catch (e: Exception) {
            "ERR:${e.message}"
        }
    }

    /** 以 root 覆盖写文件：内容从 stdin 管道进 cat，避免 shell 转义问题 */
    suspend fun writeRoot(path: String, content: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val p = ProcessBuilder("su", "-c", "cat > $path").start()
            p.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(content) }
            p.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }
}

data class BandState(val frequency: Int, val gainLeft: Int, val gainRight: Int)

/** 字段类型：SCALAR=<tag value="N"/>；LIST=<tag value="a,b,..."/>；ATTRS=<tag k1="v" k2="v"/>；BOOL */
enum class FKind { SCALAR, LIST, ATTRS, BOOL }

data class FSpec(
    val tag: String,
    val label: String,
    val kind: FKind,
    val attrNames: List<String> = listOf("value"),   // ATTRS 用
    val subLabels: List<String> = emptyList(),       // LIST/ATTRS 每个数值的标签
    val range: IntRange = -2048..2047,
    val note: String = "",
)

/** 每个 tuning 段解析出的全部字段：tag -> 原始属性串（如 value="-320,64,80,96"） */
data class TuningSnapshot(
    val name: String,
    val bands: List<BandState>,
    val fields: Map<String, String>,
) {
    fun scalar(spec: FSpec): Int =
        Regex("""value="(-?\d+)"""").find(fields[spec.tag] ?: "")?.groupValues?.get(1)?.toInt() ?: 0

    fun boolOf(spec: FSpec): Boolean =
        fields[spec.tag]?.contains("true") == true

    fun list(spec: FSpec): List<Int> {
        val raw = Regex("""value="([^"]*)"""").find(fields[spec.tag] ?: "")?.groupValues?.get(1) ?: ""
        val v = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
        return List(spec.subLabels.size.coerceAtLeast(1)) { v.getOrElse(it) { 0 } }
    }

    fun attrs(spec: FSpec): List<Int> = spec.attrNames.map { a ->
        Regex("""$a="(-?\d+)"""").find(fields[spec.tag] ?: "")?.groupValues?.get(1)?.toInt() ?: 0
    }
}

/** 本次会话的增量修改。字段用 Compose 状态，UI 可观察。 */
class TunerEdits {
    val bands = mutableStateMapOf<Int, Pair<Int, Int>>()
    /** tag -> 新的原始属性串（如 value="..." 或 frequency_low="..." frequency_high="..."） */
    val fields = mutableStateMapOf<String, String>()
    fun clear() {
        bands.clear(); fields.clear()
    }
}

/** 按 spec 生成写回用的属性串 */
fun buildAttrs(spec: FSpec, values: List<Int>): String = when (spec.kind) {
    FKind.SCALAR -> """value="${values[0]}""""
    FKind.BOOL -> """value="${if (values[0] != 0) "true" else "false"}""""
    FKind.LIST -> """value="${values.joinToString(",")}""""
    FKind.ATTRS -> spec.attrNames.mapIndexed { i, a -> """$a="${values[i]}"""" }.joinToString(" ")
}

/**
 * DAX XML 解析与定点编辑。
 * 与 tools/make-dax.ps1 相同策略：整段文本内做标签级正则替换，
 * 其余字节原样保留（LF、缩进、属性顺序都不动）。
 */
object Dax {
    const val PARAMS_PATH = "/data/adb/audio-lab/params/dax-default.xml"
    val SPEAKER_TUNINGS = listOf(
        "speaker_volume_low", "speaker_volume_high", "speaker_landscape", "speaker_portrait",
    )

    // ── 可编辑字段全集 ──
    val SPECS: List<FSpec> = buildList {
        add(FSpec("virtual-bass-src-freqs", "基频提取范围", FKind.ATTRS,
            attrNames = listOf("frequency_low", "frequency_high"),
            subLabels = listOf("提取下限 Hz", "提取上限 Hz"), range = 20..500,
            note = "从信号里提取多低的基频来合成谐波"))
        add(FSpec("virtual-bass-mix-freqs", "谐波混入范围", FKind.ATTRS,
            attrNames = listOf("frequency_low", "frequency_high"),
            subLabels = listOf("混入下限 Hz", "混入上限 Hz"), range = 20..2000,
            note = "合成的谐波混回哪个频段"))
        add(FSpec("virtual-bass-mix-frequency", "混入频率点", FKind.LIST,
            subLabels = listOf("低点 Hz", "高点 Hz"), range = 20..4000))
        add(FSpec("virtual-bass-harmgains", "谐波增益 harmgains", FKind.LIST,
            subLabels = listOf("基波", "2 次", "3 次", "4 次"), range = -2048..512,
            note = "越大谐波越强，低音听感越厚"))
        add(FSpec("virtual-bass-subgains", "子谐波增益 subgains", FKind.ATTRS,
            attrNames = listOf("harmonic_2", "harmonic_3", "harmonic_4"),
            subLabels = listOf("谐波 2", "谐波 3", "谐波 4"), range = -512..64))
        add(FSpec("virtual-bass-hybgains", "混合增益 hybgains", FKind.LIST,
            subLabels = listOf("h1", "h2", "h3", "h4", "h5", "h6"), range = -512..512))
        add(FSpec("virtual-bass-blend-linear-gain", "混合线性增益", FKind.SCALAR,
            range = -128..32))
        add(FSpec("virtual-bass-overall-gain", "虚拟低音总增益", FKind.SCALAR,
            range = -64..256))
        add(FSpec("virtual-bass-rolloff-gain", "滚降增益", FKind.SCALAR, range = -64..256))
        add(FSpec("virtual-bass-slope-gain", "斜率增益", FKind.SCALAR, range = -64..256))
        add(FSpec("virtual-bass-mode", "虚拟低音模式", FKind.SCALAR, range = 0..4))
        add(FSpec("virtual-bass-compressor-tuning", "虚拟低音压缩器", FKind.LIST,
            subLabels = listOf("en", "a", "b", "c", "d", "e", "f"), range = -4096..4096))

        add(FSpec("bass-enhancer-boost", "低音增强强度", FKind.SCALAR, range = 0..512))
        add(FSpec("bass-enhancer-cutoff-frequency", "低音增强截止 Hz", FKind.SCALAR, range = 50..500))
        add(FSpec("bass-enhancer-width", "低音增强宽度", FKind.SCALAR, range = 0..64))
        add(FSpec("bass-enhancer-enable", "低音增强开关", FKind.BOOL))
        add(FSpec("bass-extraction-cutoff-frequency", "低频提取截止 Hz", FKind.SCALAR, range = 50..500))
        add(FSpec("bass-extraction-enable", "低频提取开关", FKind.BOOL))

        add(FSpec("regulator-enable", "扬声器保护总开关", FKind.BOOL))
        add(FSpec("regulator-speaker-dist-enable", "失真保护开关", FKind.BOOL,
            note = "关闭后低频不再被失真限制器压回，音量别开太大"))
        add(FSpec("regulator-stress-amount", "保护应力限额 ×4", FKind.LIST,
            subLabels = listOf("应力 1", "应力 2", "应力 3", "应力 4"), range = 0..512,
            note = "越大越放开（保护越弱），原厂 240,240,96,96"))
        add(FSpec("regulator-overdrive", "保护过载量", FKind.SCALAR, range = 0..256))
        add(FSpec("regulator-distortion-slope", "失真斜率", FKind.SCALAR, range = 0..64))
        add(FSpec("regulator-timbre-preservation", "音色保持", FKind.SCALAR, range = 0..32))

        add(FSpec("volmax-boost", "最大音量增益", FKind.SCALAR, range = 0..256))
        add(FSpec("volume-leveler-amount", "音量均衡量", FKind.SCALAR, range = 0..240))
        add(FSpec("volume-leveler-enable", "音量均衡开关", FKind.BOOL,
            note = "DAX 动态响度均衡；会把大音量压小、小音量抬高，关闭后音量依赖更线性"))
        add(FSpec("volume-modeler-calibration", "小音量响度补偿", FKind.SCALAR, range = 0..512,
            note = "低音量鼓点被削就调大它"))

        // ── profile 层参数（多数只存在于 profile/endpoint 段）──
        add(FSpec("virtual-bass-process-enable", "虚拟低音总开关", FKind.BOOL,
            note = "关掉则 harmgains 等全部失效"))
        add(FSpec("bass-enhancer-enable", "低音增强总开关", FKind.BOOL))
        add(FSpec("ieq-enable", "IEQ 开关", FKind.BOOL))
        add(FSpec("ieq-amount", "IEQ 强度", FKind.SCALAR, range = 0..240))
        add(FSpec("calibration-boost", "校准增益", FKind.SCALAR, range = 0..256))
        add(FSpec("virtualizer-enable", "虚拟环绕开关", FKind.BOOL))
        add(FSpec("hearing-protection-enable", "听力保护开关", FKind.BOOL,
            note = "关闭后大音量不限幅，注意保护耳朵和扬声器"))
    }

    private fun blockOf(text: String, tuning: String): Pair<Int, Int>? {
        val start = text.indexOf("<tuning name=\"$tuning\"")
        if (start < 0) return null
        val end = text.indexOf("</tuning>", start)
        if (end < 0) return null
        return start to end
    }

    // ── profile / endpoint_type 段（杜比音效 Profile：Dynamic/Movie/Music…）──
    val PROFILES = listOf(
        0 to "Dynamic", 1 to "Movie", 2 to "Music", 3 to "Custom",
        4 to "Mobility_default", 5 to "Mobility_on_the_go", 6 to "Mobility_commute",
        7 to "Mobility_travel", 8 to "Voice",
    )

    private fun profileBlockOf(text: String, pid: Int, endpoint: String): Pair<Int, Int>? {
        val ps = text.indexOf("<profile id=\"$pid\"")
        if (ps < 0) return null
        val pe = text.indexOf("</profile>", ps)
        if (pe < 0) return null
        val es = text.indexOf("<endpoint_type id=\"$endpoint\">", ps)
        if (es < 0 || es > pe) return null
        val ee = text.indexOf("</endpoint_type>", es)
        if (ee < 0 || ee > pe) return null
        return es to ee
    }

    fun parseProfile(text: String, pid: Int, endpoint: String = "speaker"): Map<String, String> {
        val (s, e) = profileBlockOf(text, pid, endpoint) ?: return emptyMap()
        val block = text.substring(s, e)
        val fields = mutableMapOf<String, String>()
        for (spec in SPECS) {
            val m = Regex("""<${spec.tag} ([^/]*?)/>""").find(block) ?: continue
            fields[spec.tag] = m.groupValues[1].trim()
        }
        return fields
    }

    fun editProfile(text: String, pid: Int, endpoint: String, edits: Map<String, String>): String? {
        val (s, e) = profileBlockOf(text, pid, endpoint) ?: return null
        var block = text.substring(s, e)
        for ((tag, attrs) in edits) {
            block = Regex("""<$tag [^/]*?/>""").replace(block, "<$tag $attrs/>")
        }
        return text.substring(0, s) + block + text.substring(e)
    }

    fun parse(text: String, tuning: String): TuningSnapshot? {
        val (s, e) = blockOf(text, tuning) ?: return null
        val block = text.substring(s, e)
        val bands = Regex("""<band_optimizer frequency="(\d+)" gain_left="(-?\d+)" gain_right="(-?\d+)"/>""")
            .findAll(block)
            .map { BandState(it.groupValues[1].toInt(), it.groupValues[2].toInt(), it.groupValues[3].toInt()) }
            .toList()
        val fields = mutableMapOf<String, String>()
        for (spec in SPECS) {
            val m = Regex("""<${spec.tag} ([^/]*?)/>""").find(block) ?: continue
            fields[spec.tag] = m.groupValues[1].trim()
        }
        return TuningSnapshot(tuning, bands, fields)
    }

    /** 把 edits 应用到指定 tuning 段，返回新的完整 XML 文本 */
    fun edit(text: String, tuning: String, edits: TunerEdits): String? {
        val (s, e) = blockOf(text, tuning) ?: return null
        var block = text.substring(s, e)

        for ((freq, g) in edits.bands) {
            block = Regex("""<band_optimizer frequency="$freq" gain_left="-?\d+" gain_right="-?\d+"/>""")
                .replace(block) { "<band_optimizer frequency=\"$freq\" gain_left=\"${g.first}\" gain_right=\"${g.second}\"/>" }
        }
        for ((tag, attrs) in edits.fields) {
            block = Regex("""<$tag [^/]*?/>""").replace(block, "<$tag $attrs/>")
        }
        return text.substring(0, s) + block + text.substring(e)
    }

    suspend fun load(): String? = Root.run("cat $PARAMS_PATH").takeIf { !it.startsWith("ERR:") && it.isNotEmpty() }

    /** 挂载摘除后读取真正的原厂文件（/vendor 被 bind-mount 覆盖，restore 后才是原厂） */
    suspend fun loadLive(): String? =
        Root.run("cat /vendor/etc/dolby/dax-default.xml").takeIf { !it.startsWith("ERR:") && it.isNotEmpty() }

    /** 恢复原厂前把当前调音备份走 */
    suspend fun backupParams(): String =
        Root.run("cp -f $PARAMS_PATH ${PARAMS_PATH}.bak-\$(date +%H%M%S) 2>&1")

    suspend fun save(text: String): Boolean = Root.writeRoot(PARAMS_PATH, text)

    /** 热生效：挂载 + 作废 DAX 库 + 重启 DMS/audioserver */
    suspend fun apply(): String = Root.run("sh /data/adb/modules/audio_lab/apply.sh 2>&1")

    /** 恢复原厂：摘挂载 + 参数文件回原厂 + DAX 库重建 */
    suspend fun restore(): String = Root.run("sh /data/adb/modules/audio_lab/restore.sh 2>&1")

    suspend fun mountedHash(): String = Root.run("sha256sum /vendor/etc/dolby/dax-default.xml | cut -c1-16")
    suspend fun paramsHash(): String = Root.run("sha256sum $PARAMS_PATH | cut -c1-16")
}
