package com.folkshell.shell.tuner

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.snapshots.SnapshotStateMap
import java.io.BufferedWriter
import java.io.OutputStreamWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 参数值形态：标量 / 逗号列表 / 具名属性 / 布尔 */
enum class FKind { SCALAR, LIST, ATTRS, BOOL }

/**
 * 一个 DAX 参数标签的描述：取值方式、量程、子项名与提示。
 */
data class FSpec(
    val tag: String,
    val label: String,
    val kind: FKind,
    val attrNames: List<String> = listOf("value"),
    val subLabels: List<String> = emptyList(),
    val range: IntRange = IntRange(-2048, 2047),
    val note: String = "",
)

/** 一段 EQ 的左右声道增益（原始值，0.1 dB 步进） */
data class BandState(val frequency: Int, val gainLeft: Int, val gainRight: Int)

/** 一个 tuning 段的解析快照 */
data class TuningSnapshot(
    val tuning: String,
    val bands: List<BandState>,
    val fields: Map<String, String>,
)

/** 某个 tuning 段（或某个 profile）的待写入修改；只存用户改过的项 */
class TunerEdits {
    val bands: SnapshotStateMap<Int, Pair<Int, Int>> = mutableStateMapOf()
    val fields: SnapshotStateMap<String, String> = mutableStateMapOf()

    fun clear() {
        bands.clear()
        fields.clear()
    }

    fun isEmpty(): Boolean = bands.isEmpty() && fields.isEmpty()
}

/** 按 FSpec 把数值列表还原成 XML 属性串（与 Dax.edit 的替换文本一致） */
fun buildAttrs(spec: FSpec, values: List<Int>): String = when (spec.kind) {
    FKind.SCALAR -> "value=\"${values[0]}\""
    FKind.BOOL -> "value=\"${if (values[0] != 0) "true" else "false"}\""
    FKind.LIST -> "value=\"" + values.joinToString(",") + "\""
    FKind.ATTRS -> spec.attrNames.mapIndexed { i, n -> "$n=\"${values[i]}\"" }.joinToString(" ")
}

/** 通过 su 读写设备文件 / 执行模块脚本 */
object Root {
    suspend fun run(cmd: String): String = withContext(Dispatchers.IO) {
        try {
            val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
            val text = p.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            p.waitFor()
            text.trim()
        } catch (e: Exception) {
            "ERR:" + e.message
        }
    }

    suspend fun writeRoot(path: String, content: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val p = ProcessBuilder("su", "-c", "cat > $path").start()
            BufferedWriter(OutputStreamWriter(p.outputStream, Charsets.UTF_8)).use {
                it.write(content)
            }
            p.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }

    suspend fun writeRootBytes(path: String, bytes: ByteArray): Boolean = withContext(Dispatchers.IO) {
        try {
            val p = ProcessBuilder("su", "-c", "cat > $path").start()
            p.outputStream.use { it.write(bytes) }
            p.waitFor() == 0
        } catch (e: Exception) {
            false
        }
    }
}

/**
 * Dolby DAX 配置（dax-default.xml）的参数表、解析与编辑。
 *
 * 结构：`<tuning name="...">…</tuning>` 里是 EQ 的 band_optimizer 与各类参数标签；
 * `<profile id="N">…<endpoint_type id="speaker">…</endpoint_type>…</profile>` 里是场景层开关。
 */
object Dax {
    const val PARAMS_PATH = "/data/adb/audio-lab/params/dax-default.xml"
    /** 小音量电平补偿档位（模块读它决定挂哪份 stream_volumes）：off / low / std */
    const val SV_MODE_PATH = "/data/adb/audio-lab/params/sv.mode"

    val SPEAKER_TUNINGS: List<String> = listOf(
        "speaker_volume_low", "speaker_volume_high", "speaker_landscape", "speaker_portrait",
    )

    val PROFILES: List<Pair<Int, String>> = listOf(
        0 to "Dynamic",
        1 to "Movie",
        2 to "Music",
        3 to "Custom",
        4 to "Mobility_default",
        5 to "Mobility_on_the_go",
        6 to "Mobility_commute",
        7 to "Mobility_travel",
        8 to "Voice",
    )

    val SPECS: List<FSpec> = listOf(
        FSpec("virtual-bass-src-freqs", "基频提取范围", FKind.ATTRS,
            attrNames = listOf("frequency_low", "frequency_high"),
            subLabels = listOf("提取下限 Hz", "提取上限 Hz"),
            range = 20..500,
            note = "从信号里提取多低的基频来合成谐波"),
        FSpec("virtual-bass-mix-freqs", "谐波混入范围", FKind.ATTRS,
            attrNames = listOf("frequency_low", "frequency_high"),
            subLabels = listOf("混入下限 Hz", "混入上限 Hz"),
            range = 20..2000,
            note = "合成的谐波混回哪个频段"),
        FSpec("virtual-bass-mix-frequency", "混入频率点", FKind.LIST,
            subLabels = listOf("低点 Hz", "高点 Hz"),
            range = 20..4000,
            note = "两段谐波各自混回的起始频点"),
        FSpec("virtual-bass-harmgains", "谐波增益 harmgains", FKind.LIST,
            subLabels = listOf("基波", "2 次", "3 次", "4 次"),
            range = -2048..512,
            note = "越大谐波越强，低音听感越厚"),
        FSpec("virtual-bass-subgains", "子谐波增益 subgains", FKind.ATTRS,
            attrNames = listOf("harmonic_2", "harmonic_3", "harmonic_4"),
            subLabels = listOf("谐波 2", "谐波 3", "谐波 4"),
            range = -512..64,
            note = "2/3/4 次子谐波的额外增益"),
        FSpec("virtual-bass-hybgains", "混合增益 hybgains", FKind.LIST,
            subLabels = listOf("h1", "h2", "h3", "h4", "h5", "h6"),
            range = -512..512,
            note = "谐波混合权重"),
        FSpec("virtual-bass-blend-linear-gain", "混合线性增益", FKind.SCALAR, range = -128..32,
            note = "线性通路混合增益"),
        FSpec("virtual-bass-overall-gain", "虚拟低音总增益", FKind.SCALAR, range = -64..256,
            note = "虚拟低音输出总增益"),
        FSpec("virtual-bass-rolloff-gain", "滚降增益", FKind.SCALAR, range = -64..256),
        FSpec("virtual-bass-slope-gain", "斜率增益", FKind.SCALAR, range = -64..256),
        FSpec("virtual-bass-mode", "虚拟低音模式", FKind.SCALAR, range = 0..4),
        FSpec("virtual-bass-compressor-tuning", "虚拟低音压缩器", FKind.LIST,
            subLabels = listOf("en", "a", "b", "c", "d", "e", "f"),
            range = -4096..4096),
        FSpec("bass-enhancer-boost", "低音增强强度", FKind.SCALAR, range = 0..512),
        FSpec("bass-enhancer-cutoff-frequency", "低音增强截止 Hz", FKind.SCALAR, range = 50..500),
        FSpec("bass-enhancer-width", "低音增强宽度", FKind.SCALAR, range = 0..64),
        FSpec("bass-enhancer-enable", "低音增强开关", FKind.BOOL),
        FSpec("bass-extraction-cutoff-frequency", "低频提取截止 Hz", FKind.SCALAR, range = 50..500),
        FSpec("bass-extraction-enable", "低频提取开关", FKind.BOOL),
        FSpec("regulator-enable", "扬声器保护总开关", FKind.BOOL),
        FSpec("bass-mbdrc-enable", "低音动态压缩 MBDrc", FKind.BOOL,
            note = "低音多带动态压缩器：开启会压低频瞬态（鼓点），关掉鼓点更完整"),
        FSpec("regulator-speaker-dist-enable", "失真保护开关", FKind.BOOL,
            note = "关闭后低频不再被失真限制器压回，音量别开太大"),
        FSpec("regulator-stress-amount", "保护应力限额 ×4", FKind.LIST,
            subLabels = listOf("应力 1", "应力 2", "应力 3", "应力 4"),
            range = 0..512,
            note = "越大越放开（保护越弱），原厂 240,240,96,96"),
        FSpec("regulator-overdrive", "保护过载量", FKind.SCALAR, range = 0..256),
        FSpec("regulator-distortion-slope", "失真斜率", FKind.SCALAR, range = 0..64),
        FSpec("regulator-timbre-preservation", "音色保持", FKind.SCALAR, range = 0..32),
        FSpec("volmax-boost", "最大音量增益", FKind.SCALAR, range = 0..256),
        FSpec("volume-leveler-amount", "音量均衡量", FKind.SCALAR, range = 0..240),
        FSpec("volume-leveler-enable", "音量均衡开关", FKind.BOOL,
            note = "DAX 动态响度均衡；会把大音量压小、小音量抬高，关闭后音量依赖更线性"),
        FSpec("volume-modeler-calibration", "小音量响度补偿", FKind.SCALAR, range = 0..512,
            note = "低音量鼓点被削就调大它"),
        FSpec("virtual-bass-process-enable", "虚拟低音总开关", FKind.BOOL,
            note = "关掉则 harmgains 等全部失效"),
        FSpec("bass-enhancer-enable", "低音增强总开关", FKind.BOOL),
        FSpec("ieq-enable", "IEQ 开关", FKind.BOOL),
        FSpec("ieq-amount", "IEQ 强度", FKind.SCALAR, range = 0..240),
        FSpec("calibration-boost", "校准增益", FKind.SCALAR, range = 0..256),
        FSpec("virtualizer-enable", "虚拟环绕开关", FKind.BOOL),
        FSpec("hearing-protection-enable", "听力保护开关", FKind.BOOL,
            note = "关闭后大音量不限幅，注意保护耳朵和扬声器"),
    )

    private val BAND_RE = Regex("""<band_optimizer frequency="(\d+)" gain_left="(-?\d+)" gain_right="(-?\d+)"/>""")

    private fun blockOf(text: String, tuning: String): Pair<Int, Int>? {
        val s = text.indexOf("<tuning name=\"$tuning\"")
        if (s < 0) return null
        val e = text.indexOf("</tuning>", s)
        if (e < 0) return null
        return s to e
    }

    private fun profileBlockOf(text: String, pid: Int, endpoint: String): Pair<Int, Int>? {
        val ps = text.indexOf("<profile id=\"$pid\"")
        if (ps < 0) return null
        val pe = text.indexOf("</profile>", ps)
        if (pe < 0) return null
        val es = text.indexOf("<endpoint_type id=\"$endpoint\">", ps)
        if (es < 0 || es > pe) return null
        val ee = text.indexOf("</endpoint_type>", es)
        if (ee < 0) return null
        return es to ee
    }

    /** 把 TunerEdits 合并进指定 tuning 段的 XML 文本；段不存在返回 null */
    fun edit(text: String, tuning: String, edits: TunerEdits): String? {
        val (s, e) = blockOf(text, tuning) ?: return null
        var block = text.substring(s, e)
        for ((freq, pair) in edits.bands) {
            block = Regex("""<band_optimizer frequency="$freq" gain_left="-?\d+" gain_right="-?\d+"/>""")
                .replace(block) { "<band_optimizer frequency=\"$freq\" gain_left=\"${pair.first}\" gain_right=\"${pair.second}\"/>" }
        }
        for ((key, value) in edits.fields) {
            block = Regex("<$key [^/]*?/>").replace(block) { "<$key $value/>" }
        }
        return text.substring(0, s) + block + text.substring(e)
    }

    /** 把 profile 层修改合并进指定 profile 的 endpoint 段落；段不存在返回 null */
    fun editProfile(text: String, pid: Int, endpoint: String, edits: Map<String, String>): String? {
        val (s, e) = profileBlockOf(text, pid, endpoint) ?: return null
        var block = text.substring(s, e)
        for ((key, value) in edits) {
            block = Regex("<$key [^/]*?/>").replace(block) { "<$key $value/>" }
        }
        return text.substring(0, s) + block + text.substring(e)
    }

    fun parse(text: String, tuning: String): TuningSnapshot? {
        val (s, e) = blockOf(text, tuning) ?: return null
        val block = text.substring(s, e)
        val bands = BAND_RE.findAll(block).map {
            BandState(it.groupValues[1].toInt(), it.groupValues[2].toInt(), it.groupValues[3].toInt())
        }.toList()
        val fields = LinkedHashMap<String, String>()
        for (spec in SPECS) {
            val m = Regex("<${spec.tag} ([^/]*?)/>").find(block) ?: continue
            fields[spec.tag] = m.groupValues[1].trim()
        }
        return TuningSnapshot(tuning, bands, fields)
    }

    fun parseProfile(text: String, pid: Int, endpoint: String = "speaker"): Map<String, String> {
        val (s, e) = profileBlockOf(text, pid, endpoint) ?: return emptyMap()
        val block = text.substring(s, e)
        val fields = LinkedHashMap<String, String>()
        for (spec in SPECS) {
            val m = Regex("<${spec.tag} ([^/]*?)/>").find(block) ?: continue
            fields[spec.tag] = m.groupValues[1].trim()
        }
        return fields
    }

    // ---- 设备侧读写 ----

    /** 读模块参数文件；失败（ERR:/空）返回 null */
    suspend fun load(): String? {
        val t = Root.run("cat $PARAMS_PATH")
        return if (t.startsWith("ERR:") || t.isEmpty()) null else t
    }

    /** 读系统实际挂载的 dax-default.xml（恢复原厂后看原厂值） */
    suspend fun loadLive(): String? {
        val t = Root.run("cat /vendor/etc/dolby/dax-default.xml")
        return if (t.startsWith("ERR:") || t.isEmpty()) null else t
    }

    suspend fun mountedHash(): String = Root.run("sha256sum /vendor/etc/dolby/dax-default.xml | cut -c1-16")

    suspend fun paramsHash(): String = Root.run("sha256sum $PARAMS_PATH | cut -c1-16")

    suspend fun save(text: String): Boolean = Root.writeRoot(PARAMS_PATH, text)

    suspend fun apply(): String = Root.run("sh /data/adb/modules/audio_lab/apply.sh 2>&1")

    suspend fun restore(): String = Root.run("sh /data/adb/modules/audio_lab/restore.sh 2>&1")

    /** 当前 Dolby 实际激活的 tuning 设备名（如 speaker_volume_low / speaker_bb_low，失败返回空串） */
    suspend fun currentDolbyDevice(): String {
        val t = Root.run("dumpsys audio 2>/dev/null | grep -i 'Dolby current' | tail -1")
        return Regex("""deviceId:\s*([A-Za-z0-9_]+)""").find(t)?.groupValues?.get(1) ?: ""
    }

    /** Bass Boost 是否真正生效：audio_lab_bassboost=1 且 Dolby 正在用 speaker_bb* 设备 */
    suspend fun bassBoostEffective(): Boolean {
        val bb = Root.run("settings get global audio_lab_bassboost 2>/dev/null").trim()
        if (bb != "1") return false
        return currentDolbyDevice().startsWith("speaker_bb")
    }

    /** 读电平补偿档位；文件不存在/异常按 std（+6 dB）处理 */
    suspend fun readSvMode(): String = when (val t = Root.run("cat $SV_MODE_PATH 2>/dev/null").trim()) {
        "off", "low", "std" -> t
        else -> "std"
    }

    /** 写电平补偿档位（模块 apply.sh 会据此把对应模板拷进 params/stream_volumes.xml） */
    suspend fun writeSvMode(mode: String): Boolean {
        val t = Root.run("printf '%s' '$mode' > $SV_MODE_PATH 2>/dev/null; cat $SV_MODE_PATH 2>/dev/null")
        return t.trim() == mode
    }

    /** 某 tuning 段里某个布尔参数的当前值；段/标签缺失返回 null */
    fun boolOf(text: String, tuning: String, tag: String): Boolean? {
        val raw = parse(text, tuning)?.fields?.get(tag) ?: return null
        return when (Regex("""value="([^"]*)"""").find(raw)?.groupValues?.get(1)) {
            "true" -> true
            "false" -> false
            else -> null
        }
    }

    suspend fun backupParams(): String =
        Root.run("cp -f $PARAMS_PATH $PARAMS_PATH.bak-$(date +%H%M%S) 2>&1")
}