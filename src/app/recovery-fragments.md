# App 源码恢复片段（自运行轨迹，源主机离线）

覆盖：build.gradle.kts 全文（另存同目录）、TunerScreen.kt L60-134 / L225-344、DaxTuner.kt Grep 片段、4 处 Edit 的 old/new。
未覆盖：DaxTuner.kt 全文、Widgets.kt、TunerScreen.kt L1-59 与 L345 以后。完整源码在源主机 `new-chat\audio-lab-app\`，恢复后补全。

---

## app_01_Write.txt
```text
Wrote C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab\install-apk.sh.
```

## app_02_Edit.txt
```text
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\CHANGELOG.md has been updated successfully.
```

## app_03_Grep.txt
```text
Found 8 match(es):
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:85:// ── 理论优解预设 ─────────────────────────────────────────────
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:93:private fun presetTuningEdits(): TunerEdits {
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:111:private fun presetProfileEdits(): Map<String, String> = mapOf(
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:243:                title = "理论优解（推荐）",
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:252:                        val te = presetTuningEdits()
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:258:                        val pe = presetProfileEdits()
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:263:                        statusLine = "已载入理论优解（未保存）· 检查后点「保存并生效」"
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt:267:                ) { Text("载入理论优解") }
```

## app_04_Read.txt
```kotlin
85	// ── 理论优解预设 ─────────────────────────────────────────────
86	// 思路：小扬声器放不出 47Hz 真实低频 → 走谐波合成（脑补低频），
87	// 点位把谐波混到扬声器高效的 100-400Hz；EQ 只做小台阶；
88	// volume-modeler 抬小音量响度；leveler 归零不再压动态；
89	// regulator 小幅放宽但保留失真保护（安全边界）。
90	private fun attrsOf(tag: String, values: List<Int>): String =
91	    buildAttrs(Dax.SPECS.first { it.tag == tag }, values)
92	
93	private fun presetTuningEdits(): TunerEdits {
94	    val e = TunerEdits()
95	    e.bands[47] = 50 to 50
96	    e.bands[141] = 30 to 30
97	    e.bands[234] = 10 to 10
98	    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(35, 160))
99	    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(100, 400))
100	    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(120, 320))
101	    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", listOf(-320, 64, 80, 96))
102	    e.fields["virtual-bass-subgains"] = attrsOf("virtual-bass-subgains", listOf(-24, -96, -120))
103	    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(32))
104	    e.fields["virtual-bass-blend-linear-gain"] = attrsOf("virtual-bass-blend-linear-gain", listOf(-8))
105	    e.fields["volume-modeler-calibration"] = attrsOf("volume-modeler-calibration", listOf(240))
106	    e.fields["regulator-stress-amount"] = attrsOf("regulator-stress-amount", listOf(280, 280, 128, 128))
107	    e.fields["regulator-speaker-dist-enable"] = attrsOf("regulator-speaker-dist-enable", listOf(1))
108	    return e
109	}
110	
111	private fun presetProfileEdits(): Map<String, String> = mapOf(
112	    "virtual-bass-process-enable" to attrsOf("virtual-bass-process-enable", listOf(1)),
113	    "bass-enhancer-enable" to attrsOf("bass-enhancer-enable", listOf(0)),
114	    "volume-leveler-enable" to attrsOf("volume-leveler-enable", listOf(0)),
115	    "volume-leveler-amount" to attrsOf("volume-leveler-amount", listOf(0)),
116	)
117	
118	private fun fmtDb(raw: Int): String = "%+.1f dB".format(raw / 10.0)
119	
120	/** 从原始属性串解析各类型数值 */
121	private fun parseAttrs(spec: FSpec, raw: String?): List<Int> {
122	    if (raw == null) return List(spec.attrNames.size.coerceAtLeast(1)) { 0 }
123	    return when (spec.kind) {
124	        FKind.ATTRS -> spec.attrNames.map { a ->
125	            Regex("""$a="(-?\d+)"""").find(raw)?.groupValues?.get(1)?.toInt() ?: 0
126	        }
127	        else -> {
128	            val v = Regex("""value="([^"]*)"""").find(raw)?.groupValues?.get(1) ?: ""
129	            val parts = if (v == "true") listOf(1) else if (v == "false") listOf(0)

[484 more lines in file. Use offset=130 to continue.]
```

## app_05_Grep.txt
```kotlin
Found 6 match(es):
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:114:        add(FSpec("virtual-bass-harmgains", "谐波增益 harmgains", FKind.LIST,
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:117:        add(FSpec("virtual-bass-subgains", "子谐波增益 subgains", FKind.ATTRS,
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:120:        add(FSpec("virtual-bass-hybgains", "混合增益 hybgains", FKind.LIST,
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:122:        add(FSpec("virtual-bass-blend-linear-gain", "混合线性增益", FKind.SCALAR,
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:124:        add(FSpec("virtual-bass-overall-gain", "虚拟低音总增益", FKind.SCALAR,
C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\DaxTuner.kt:158:            note = "关掉则 harmgains 等全部失效"))
```

## app_06_Read.txt
```kotlin
225	            color = MaterialTheme.colorScheme.onSurfaceVariant,
226	        )
227	        Spacer(Modifier.height(12.dp))
228	
229	        // ── 状态（一行搞定）──
230	        FolkCard {
231	            SettingRow(
232	                title = statusLine,
233	                summary = "挂载 $mountedHash · 参数 $paramsHash",
234	                onClick = { scope.launch { busy = true; refresh(); busy = false } },
235	            )
236	        }
237	        Spacer(Modifier.height(12.dp))
238	
239	        // ── 预设 ──
240	        GroupSectionHeader("一键预设")
241	        FolkCard {
242	            SettingRow(
243	                title = "理论优解（推荐）",
244	                summary = "谐波合成主路线（v2 实听有效值）：点位 100-400Hz + EQ 低频小台阶 + 小音量响度补偿 240 + 关音量均衡 + 保护小幅放宽（保留失真保护）",
245	            )
246	            Row(
247	                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
248	                horizontalArrangement = Arrangement.spacedBy(8.dp),
249	            ) {
250	                Button(
251	                    onClick = {
252	                        val te = presetTuningEdits()
253	                        for (t in Dax.SPEAKER_TUNINGS) {
254	                            val e = edOf(t)
255	                            te.bands.forEach { (k, v) -> e.bands[k] = v }
256	                            te.fields.forEach { (k, v) -> e.fields[k] = v }
257	                        }
258	                        val pe = presetProfileEdits()
259	                        for ((pid, _) in Dax.PROFILES) {
260	                            val m = pedOf(pid)
261	                            pe.forEach { (k, v) -> m[k] = v }
262	                        }
263	                        statusLine = "已载入理论优解（未保存）· 检查后点「保存并生效」"
264	                    },
265	                    enabled = !busy && text != null,
266	                    modifier = Modifier.weight(1f),
267	                ) { Text("载入理论优解") }
268	                OutlinedButton(
269	                    onClick = {
270	                        for (t in Dax.SPEAKER_TUNINGS) {
271	                            val e = edOf(t)
272	                            Dax.parse(text ?: "", t)?.bands?.forEach { b -> e.bands[b.frequency] = 0 to 0 }
273	                        }
274	                        statusLine = "EQ 已全部归零（未保存）"
275	                    },
276	                    enabled = !busy && text != null,
277	                    modifier = Modifier.weight(1f),
278	                ) { Text("EQ 归零") }
279	            }
280	        }
281	        Spacer(Modifier.height(12.dp))
282	
283	        // ── 核心参数 ──
284	        GroupSectionHeader("核心参数（${TUNINGS.first { it.first == selected }.second}）")
285	        FolkCard {
286	            // EQ：只放两档最有用的
287	            listOf(47, 141).forEach { freq ->
288	                val cur = edOf(selected).bands[freq]?.first
289	                    ?: snapshot?.bands?.firstOrNull { it.frequency == freq }?.gainLeft ?: 0
290	                SliderRow(
291	                    title = "EQ ${freq} Hz",
292	                    value = cur / 10f,
293	                    valueLabel = fmtDb(cur),
294	                    valueRange = -15f..15f,
295	                    enabled = !busy && snapshot != null,
296	                    onChange = { v ->
297	                        val raw = (v * 10).toInt()
298	                        edOf(selected).bands[freq] = raw to raw
299	                    },
300	                )
301	            }
302	            for ((tag, idx, label) in CORE_SLIDERS) {
303	                val spec = Dax.SPECS.firstOrNull { it.tag == tag } ?: continue
304	                val vals = curVals(tag)
305	                SliderRow(
306	                    title = label,
307	                    value = vals.getOrElse(idx) { 0 }.toFloat(),
308	                    valueLabel = "${vals.getOrElse(idx) { 0 }}",
309	                    valueRange = spec.range.start.toFloat()..spec.range.endInclusive.toFloat(),
310	                    enabled = !busy && snapshot != null,
311	                    onChange = { setVal(tag, idx, it.toInt()) },
312	                )
313	            }
314	            // 三个关键开关
315	            val vbEn = pCur("virtual-bass-process-enable", 0)
316	            SwitchRow(
317	                title = "虚拟低音总开关",
318	                summary = "关掉则谐波参数全部失效（作用于全部 Profile）",
319	                checked = vbEn.first() != 0,
320	                enabled = !busy,
321	                onCheckedChange = { pSetAll("virtual-bass-process-enable", 0, if (it) 1 else 0) },
322	            )
323	            val lvlEn = pCur("volume-leveler-enable", 0)
324	            SwitchRow(
325	                title = "音量均衡（关=低频动态不再被压）",
326	                summary = "关掉后小音量鼓点更完整，但不同歌曲响度差变大（作用于全部 Profile）",
327	                checked = lvlEn.first() != 0,
328	                enabled = !busy,
329	                onCheckedChange = { pSetAll("volume-leveler-enable", 0, if (it) 1 else 0) },
330	            )
331	            val distEn = curVals("regulator-speaker-dist-enable")
332	            SwitchRow(
333	                title = "失真保护（建议保持开）",
334	                summary = "关掉低频更猛但大音量可能破音伤喇叭",
335	                checked = distEn.first() != 0,
336	                enabled = !busy && snapshot != null,
337	                onCheckedChange = { setVal("regulator-speaker-dist-enable", 0, if (it) 1 else 0) },
338	            )
339	        }
340	        Spacer(Modifier.height(12.dp))
341	
342	        // ── 调音段选择 ──
343	        GroupSectionHeader("调音段")
344	        FolkCard {

[269 more lines in file. Use offset=345 to continue.]
```

## app_07_Read.txt
```kotlin
60	        "virtual-bass-src-freqs", "virtual-bass-mix-freqs", "virtual-bass-mix-frequency",
61	        "virtual-bass-harmgains", "virtual-bass-subgains", "virtual-bass-hybgains",
62	        "virtual-bass-blend-linear-gain", "virtual-bass-overall-gain",
63	        "virtual-bass-rolloff-gain", "virtual-bass-slope-gain",
64	        "virtual-bass-mode", "virtual-bass-compressor-tuning",
65	    ), "点位：提取范围=抓多低的基频；混入范围=谐波混回哪个频段"),
66	    Triple("低音增强器 bass-enhancer", listOf(
67	        "bass-enhancer-boost", "bass-enhancer-cutoff-frequency", "bass-enhancer-width",
68	        "bass-extraction-cutoff-frequency", "bass-extraction-enable",
69	    ), "经典低音增强通路，与虚拟低音独立"),
70	    Triple("扬声器保护 regulator", listOf(
71	        "regulator-enable", "regulator-speaker-dist-enable", "regulator-stress-amount",
72	        "regulator-overdrive", "regulator-distortion-slope", "regulator-timbre-preservation",
73	    ), "放宽保护=低频真出来；大音量有破音/损坏风险"),
74	    Triple("音量与响度（tuning 层）", listOf("volume-modeler-calibration"), ""),
75	)
76	
77	// Profile 层参数（折叠区 + 预设同时作用于全部 Profile）
78	private val PROFILE_TAGS = listOf(
79	    "virtual-bass-process-enable", "bass-enhancer-enable",
80	    "volume-leveler-enable", "volume-leveler-amount",
81	    "volmax-boost", "ieq-enable", "ieq-amount",
82	    "calibration-boost", "virtualizer-enable", "hearing-protection-enable",
83	)
84	
85	// ── 理论优解预设 ─────────────────────────────────────────────
86	// 思路：小扬声器放不出 47Hz 真实低频 → 走谐波合成（脑补低频），
87	// 点位把谐波混到扬声器高效的 100-400Hz；EQ 只做小台阶；
88	// volume-modeler 抬小音量响度；leveler 归零不再压动态；
89	// regulator 小幅放宽但保留失真保护（安全边界）。
90	private fun attrsOf(tag: String, values: List<Int>): String =
91	    buildAttrs(Dax.SPECS.first { it.tag == tag }, values)
92	
93	private fun presetTuningEdits(): TunerEdits {
94	    val e = TunerEdits()
95	    e.bands[47] = 50 to 50
96	    e.bands[141] = 30 to 30
97	    e.bands[234] = 10 to 10
98	    e.fields["virtual-bass-src-freqs"] = attrsOf("virtual-bass-src-freqs", listOf(35, 160))
99	    e.fields["virtual-bass-mix-freqs"] = attrsOf("virtual-bass-mix-freqs", listOf(100, 400))
100	    e.fields["virtual-bass-mix-frequency"] = attrsOf("virtual-bass-mix-frequency", listOf(120, 320))
101	    e.fields["virtual-bass-harmgains"] = attrsOf("virtual-bass-harmgains", listOf(-320, 64, 80, 96))
102	    e.fields["virtual-bass-subgains"] = attrsOf("virtual-bass-subgains", listOf(-24, -96, -120))
103	    e.fields["virtual-bass-overall-gain"] = attrsOf("virtual-bass-overall-gain", listOf(32))
104	    e.fields["virtual-bass-blend-linear-gain"] = attrsOf("virtual-bass-blend-linear-gain", listOf(-8))
105	    e.fields["volume-modeler-calibration"] = attrsOf("volume-modeler-calibration", listOf(240))
106	    e.fields["regulator-stress-amount"] = attrsOf("regulator-stress-amount", listOf(280, 280, 128, 128))
107	    e.fields["regulator-speaker-dist-enable"] = attrsOf("regulator-speaker-dist-enable", listOf(1))
108	    return e
109	}
110	
111	private fun presetProfileEdits(): Map<String, String> = mapOf(
112	    "virtual-bass-process-enable" to attrsOf("virtual-bass-process-enable", listOf(1)),
113	    "bass-enhancer-enable" to attrsOf("bass-enhancer-enable", listOf(0)),
114	    "volume-leveler-enable" to attrsOf("volume-leveler-enable", listOf(0)),
115	    "volume-leveler-amount" to attrsOf("volume-leveler-amount", listOf(0)),
116	)
117	
118	private fun fmtDb(raw: Int): String = "%+.1f dB".format(raw / 10.0)
119	
120	/** 从原始属性串解析各类型数值 */
121	private fun parseAttrs(spec: FSpec, raw: String?): List<Int> {
122	    if (raw == null) return List(spec.attrNames.size.coerceAtLeast(1)) { 0 }
123	    return when (spec.kind) {
124	        FKind.ATTRS -> spec.attrNames.map { a ->
125	            Regex("""$a="(-?\d+)"""").find(raw)?.groupValues?.get(1)?.toInt() ?: 0
126	        }
127	        else -> {
128	            val v = Regex("""value="([^"]*)"""").find(raw)?.groupValues?.get(1) ?: ""
129	            val parts = if (v == "true") listOf(1) else if (v == "false") listOf(0)
130	            else v.split(",").mapNotNull { it.trim().toIntOrNull() }
131	            val n = if (spec.kind == FKind.BOOL) 1 else spec.subLabels.size.coerceAtLeast(1)
132	            List(n) { i -> parts.getOrElse(i) { 0 } }
133	        }
134	    }

[479 more lines in file. Use offset=135 to continue.]
```

## app_08_Read.txt — build.gradle.kts 全文
```kotlin
1	import java.util.Properties
2	
3	plugins {
4	    id("com.android.application")
5	    id("org.jetbrains.kotlin.android")
6	    id("org.jetbrains.kotlin.plugin.compose")
7	}
8	
9	val keystorePropsFile = rootProject.file("keystore.properties")
10	val keystoreProps = Properties().apply {
11	    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
12	}
13	
14	android {
15	    namespace = "com.folkshell.shell"
16	    compileSdk = 35
17	
18	    defaultConfig {
19	        applicationId = "com.audiolab.tuner"
20	        minSdk = 26
21	        targetSdk = 35
22	        versionCode = 4
23	        versionName = "0.4.1"
24	        vectorDrawables.useSupportLibrary = true
25	        resourceConfigurations += listOf("zh", "zh-rTW", "en")
26	    }
27	
28	    signingConfigs {
29	        if (keystoreProps.isNotEmpty()) {
30	            create("release") {
31	                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
32	                storePassword = keystoreProps.getProperty("storePassword")
33	                keyAlias = keystoreProps.getProperty("keyAlias")
34	                keyPassword = keystoreProps.getProperty("keyPassword")
35	            }
36	        }
37	    }
38	
39	    buildTypes {
40	        release {
41	            isMinifyEnabled = false
42	            isShrinkResources = false
43	            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
44	            if (keystoreProps.isNotEmpty()) signingConfig = signingConfigs.getByName("release")
45	        }
46	        debug {
47	            applicationIdSuffix = ".debug"
48	        }
49	    }
50	
51	    compileOptions {
52	        sourceCompatibility = JavaVersion.VERSION_17
53	        targetCompatibility = JavaVersion.VERSION_17
54	    }
55	
56	    kotlinOptions {
57	        jvmTarget = "17"
58	    }
59	
60	    buildFeatures {
61	        compose = true
62	    }
63	
64	    packaging {
65	        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "META-INF/DEPENDENCIES")
66	    }
67	}
68	
69	dependencies {
70	    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
71	    implementation("androidx.compose.ui:ui")
72	    implementation("androidx.compose.ui:ui-graphics")
73	    implementation("androidx.compose.ui:ui-util")
74	    implementation("androidx.compose.foundation:foundation")
75	    implementation("androidx.compose.material3:material3")
76	    implementation("androidx.compose.material:material-icons-extended")
77	    implementation("androidx.activity:activity-compose:1.9.3")
78	    implementation("androidx.core:core-ktx:1.13.1")
79	    implementation("androidx.core:core-splashscreen:1.0.1")
80	    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
81	    implementation("androidx.datastore:datastore-preferences:1.1.1")
82	    debugImplementation("androidx.compose.ui:ui-tooling")
83	}
84	

[End of file.]
```

## app_09_Edit.txt
```kotlin
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt has been updated successfully.
```

## app_10_Edit.txt
```kotlin
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt has been updated successfully.
```

## app_11_Edit.txt
```kotlin
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\build.gradle.kts has been updated successfully.
```

## app_12_Edit.txt
```kotlin
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt has been updated successfully.
```

## app_13_Edit.txt
```kotlin
The file C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\audio-lab-app\app\src\main\java\com\folkshell\shell\tuner\TunerScreen.kt has been updated successfully.
```

## app_14_Grep.txt
```kotlin
Found 0 file(s). This is not a tool failure; adjust the pattern or the search directory.
```

