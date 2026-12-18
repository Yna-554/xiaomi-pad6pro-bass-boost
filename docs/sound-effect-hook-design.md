# 系统「音质音效」双通道（Bass Boost）可行性验证与实施方案

> 状态：已完成本机实测验证（小米 Pad 6 Pro / liuqin / 澎湃 OS 4.0.6 / Android 17 / DAX3 3.6.1.6_r1 / MiSound versionCode 251117）
> 结论：**可行**。存在原生的「第二套 tuning 通道」与无需重启任何服务的热切换接口；不需要 apply.sh / restore.sh 双镜像，不需要重启 DMS / audioserver，切换零断音。
> 目的：在系统 设置 → 音质音效 → 音效选择 中新增「Bass Boost」，与「杜比全景声（原厂）」直接对比；hook 层纯增量，失败自动退回 v0.3.6 原逻辑。

## 1. 核心发现（全部已在本机验证）

### 1.1 原生第二通道：OEM 额外调音文件 `/data/vendor/dolby/dax-extra.xml`

杜比 DMS 2.0（`vendor.dolby.hardware.dms@2.0::IDms/default`，libdlbdsservice.so）在重建数据库时，解析完默认调音 XML（`dax-default.xml`）后，还会加载：

```
/data/vendor/dolby/dax-extra.xml
```

- 格式与 `dax-default.xml` 相同（根 `<device_data>`，`format_version` 必须与当前 XML 完全一致：`major=3 minor=3 maintenance=0`），可只含 `<format_version>`、`<tool_version>`、若干 `<tuning>`、`<authorized_technologies>`。
- 每个额外 `<tuning name="xxx">` 内保留原 `<device_id id="xxx" endpoint_port="internal_speaker"/>`，即成为该端口上的**新设备调音（device tuning）**，写入数据库 `device_tunings` 表（`custom_name='oem'`, `port='internal_speaker'`）。
- 实测：放入只含 `speaker_bb_test` tuning 的 `dax-extra.xml` → 删除 `dax_sqlite3.db` → 重启 DMS → 触发效果连接后自动重建库，库中出现：
  - `tunings`：`speaker_bb_test`
  - `device_tunings`：`(12, 'oem', 'speaker_bb_test', 'internal_speaker', 'speaker_bb_test')`
- 约束：
  - 文件属主需 DMS（media 用户）可读：实测 `chown media:media; chmod 660; chcon u:object_r:vendor_data_file:s0` 可被加载。
  - **修改 `dax-extra.xml` 后必须重建 `dax_sqlite3.db` 才入库**（删除库 → `setprop ctl.restart dms-hal-2-0`）；库是懒加载的：重启后要等到有音频效果连接（如打开一次音质音效页 / audioserver 创建 DAP effect）才会重建并落盘（与 v0.3.6 遇到的现象一致）。
  - 同名 tuning / 重复 device_id 会被忽略（日志 `Found OEM device ID already exists ... drop it`），不会覆盖原厂。
- 默认 XML 不再需要任何修改或 bind mount：原厂杜比 = 原厂 XML；Bass Boost = OEM 额外 tuning。**双通道物理隔离**。

### 1.2 无需重启、零断音的运行时切换：AudioEffect `setParameter(4, payload)`

`libhwdap.so`（Dolby DAP effect，UUID 见下）的 `DapEffectContext::setParam` 参数码：

| param 码 | 底层函数 | 用途 |
|---|---|---|
| 0 | `setParamValues` | 下发整组 DAP 参数 |
| 4 | `setSelectedTuningDevice` | **切换端口上的 tuning 设备（热切换）** |
| 5 | `setDapParameter` | 原始 Dolby 命令缓冲（MiSound 的 `setDsOn` 0x05000000 / profile 参数 0x01000000 / setProfile 0x0A000000 都走这里） |
| 0x10 | `setPregain` | 前级增益 |
| 0x13 | `setBypass` | 旁路 |

- Effect UUID：type=`ec7178ec-e5e1-4432-a3f4-4657e6795210`，impl=`9d4921da-8225-4f29-aefa-39537a04bcaa`，session=0，priority=0。
- `setParameter(4, bytes)` 载荷：`int32 小端 port` + `UTF-8 device_id 字符串`。
- Port 枚举（实测）：**0=internal_speaker**、1=hdmi、2=miracast、3=headphone、4=bluetooth、5=usb、6=other。
- 实测日志（root app_process 调用）：
  - `setParameter(4) port=0 dev=speaker_bb_test result=0`
  - `DsContext: Complete setting port[internal_speaker] use tuning device[speaker_bb_test]`
  - `DlbDapEffectContext: onDapParamUpdate()` → 正在运行的 DAP effect 立即热更新参数
  - 无任何服务重启，无音频空档。
- 非法端口/设备名：DMS 打印 `... is not a valid tuning device for port ...` 并保持原选择（天然安全失败）。

### 1.3 系统侧的自动 tuning 逻辑：`DolbyEffectController`（system_server）

来自 `/system_ext/framework/miui-services.jar`，类 `com.android.server.audio.dolbyeffect.DolbyEffectController`（运行在 system_server pid 2372）：

- 监听音量（`onVolumeChanged`：`newVolume > mVolumeThreshold` → `HIGH`，否则 `LOW`）、旋转、设备切换、影院模式，计算 device id 并在 `updateDolbyTunning()` 中调用 `AudioEffectCenter.getInstance(ctx).setSelectedTuningDevice(port, deviceId)`（Spatializer 可用时还调用 `DolbySpatializerHelper.setSelectedTuningDevice`）。
- 非 Spatializer 分支 `acquireDolbyDeviceIdForNonSpatializer(port, level)`（本机 Spatializer status: close，走这条）：
  - port=0 时：`disabled`（影院模式关）→ `default_internal_speaker`；`HIGH` → `speaker_volume_high`；`LOW` → `speaker_volume_low`；折叠态 → `speaker_fold`。
  - 其它 port → `SPK_DEFAULT` / `usb` / `bluetooth` 等默认设备名。
- 设备属性 `vendor.audio.dolby.control.tunning.by.volume.support=true` 会启用音量分档；另有 `mIsSupportedDolbyMultiVolume` 路径经 `EffectPolicyHelper.getDeviceIdForVolumeLevel()` 产生 device id，但最终都汇聚到 `AudioEffectCenter.setSelectedTuningDevice(port, deviceId)`。
- **含义**：只靠 MiSound 注入一次「Bass Boost」不够——一旦音量跨过低/高阈值、旋转、切换输出设备或影院模式变化，系统会把设备调音切回原厂 `speaker_volume_low/high`。因此需要在 system_server 侧 hook 这个汇聚点，把目标 device id 重定向到我们的 OEM 设备（例如 `speaker_volume_low→speaker_bb_low`、`speaker_volume_high→speaker_bb_high`、`default_internal_speaker`/`speaker_landscape`/`speaker_portrait`→对应 `speaker_bb_*`），系统原生逻辑本身无需修改。

### 1.4 MiSound（音质音效）UI 与切换逻辑

`com.miui.misound`（`/product/app/MiSound/MiSound.apk`，versionCode `251117`，versionName `15-3.2-3-20251117`，uid 10182 普通应用）：

- 入口：`com.miui.misound.HeadsetSettingsActivity`（含 MAIN/LAUNCHER）。
- 音效选择列表：`t.h`（obfuscated PreferenceFragment）中 key=`effect_selection` 的 `miuix.preference.DropDownPreference`（字段 `f9307B`）。
  - entries/values 来自资源数组：`effect_selector_titles` = 杜比全景声 / 哈曼卡顿 / 小米音效 / 原声；`effect_selector_values` = `["dolby","harmankardon","misound","none"]`。
  - `V0()`（updateEffectSelectionPreference）：按设备能力过滤后 `setEntries/setEntryValues`，`setValue(D0())`，并把 `Settings.Global.effect_implementer = D0()`。
  - `D0()`（getEnabledEffect）：根据是否有 Dolby 效果开启（`H.j.x() ? B0() : false`）与小米音效/哈曼状态返回 `"dolby"` / `"misound"` / `"harmankardon"` / `"none"`。
  - `I0(Object)`（点击回调）：`"dolby"` → `((L.d)f9328W).J(false)`、`P0(false)`、`O0(true)`；`O0(true/false)` 通过 `c.C0128a`（DolbyAudioEffect 封装，继承 `android.media.audiofx.AudioEffect`，session 0）执行 `setParameter(5, [0x05000000, 1, bool])` 开关杜比。`">misound"` 走 Diract `L.d.J(true)`。
- 结论：hook 点很清晰：
  1. hook `V0()` 尾部：向 DropDownPreference 追加 `Bass Boost`（value 例如 `bassboost`），选中态按我们的持久化开关显示。
  2. hook `I0(Object)`：拦截 `bassboost` → 原逻辑按 `"dolby"` 执行（保持杜比引擎开启，不破坏原厂路径），再写入 Bass Boost 开关 → 用同进程 AudioEffect `setParameter(4, port0 + 对应 bass device)` 热切换；选其它任意项 → 清 Bass Boost 开关并恢复系统目标 device（或触发系统重新选择）。
  3. hook `D0()`：Bass Boost 开启时返回 `bassboost`，页面重开仍显示 Bass Boost；`K0()` 等 `equals("dolby")` 判断需要把 `bassboost` 当 `dolby` 处理（hook 这些比较或让 `V0()` 注入后自行设置可见性）。
- 可选方案 B（备选）：`Settings.Global.effect_implementer` 写入 `bassboost` 是否影响其它组件未穷举——为降低风险，默认仍写 `"dolby"`，Bass Boost 状态用独立 key（如 `Settings.Global.audio_lab_bassboost`，进程间可读，system_server 侧 hook 也读这个 key）。

### 1.5 运行环境

- Zygisk Next 1.5.2 + Vector v2.2（LSPosed fork，`org.matrix.vector.manager`，声明支持 Android 8.1~17）已安装；LSPosed hook 方案可用（scope：`com.miui.misound` + `system`（system_server））。
- `com.miui.misound` 是普通 uid 10182；其自身已创建 session 0 的 Dolby AudioEffect 并正常控制，说明同进程 hook 直接创建同款 AudioEffect 并 `setParameter(4,...)` 可行（即使必要，也可复用其字段 `f9335d0` 的 `c.C0128a` 实例，通过反射调 `setParameter`）。

## 2. 目标体验

系统「音效选择」列表：

| 选项 | 实际效果 |
|---|---|
| 杜比全景声 | 原厂 `dax-default.xml` tuning（`speaker_volume_low/high` 等），系统原生全程不动 |
| **Bass Boost**（新增） | OEM 额外 tuning：`speaker_bb_low` / `speaker_bb_high`（及兜底 `speaker_bb`），由模块生成自调音台当前参数 + 单元保护策略 |
| 小米音效 / 原声 | 系统原生逻辑；Dolby 关闭，Bass Boost 自动不活跃 |

- 播放中在「原厂杜比 ↔ Bass Boost」之间切换立即生效、零断音、无服务重启——与原生「杜比 ↔ 原声」手感一致。
- 音量跨过保护阈值时，system_server hook 把 `speaker_volume_low/high` 重映射到 `speaker_bb_low/high`，**单元保护/虚拟低音分区在 Bass Boost 模式下继续生效**。
- 输出设备切到蓝牙/耳机时，port≠0 不做 Bass Boost 重映射（只作用于内置扬声器 port=0）；回到扬声器时 DolbyEffectController 触发更新，hook 自动恢复映射。

## 3. 数据与文件布局（模块侧改动）

```
/data/vendor/dolby/dax-extra.xml          # 新增：OEM 额外 tuning（模块生成，media:media 660 vendor_data_file）
/data/adb/audio-lab/params/dax-default.xml # 原有：调音台输出的完整 tuning 源（调音台仍只改这个）
/data/adb/audio-lab/state/bassboost        # 可选：当前系统音效选择状态（由 hook 写 Settings.Global 或本文件）
```

- 生成 `dax-extra.xml`：取调音台 XML 中的 speaker tuning（`speaker_volume_low`、`speaker_volume_high`、`speaker_landscape` 等）改名为 `speaker_bb_*` 并同步 `<device_id id="...">`；`format_version` 从源 XML 原样复制。
- 应用：写入 `dax-extra.xml` → 删除 `dax_sqlite3.db` → 重启 `dms-hal-2-0`（若仍沿用 v0.3.6 的 `apply.sh` 流程则保留其重试/稳定等待/audioserver 重启逻辑；但**不再 bind mount `/vendor/etc/dolby/dax-default.xml`**，原厂 XML 保持只读原样）。
- 第一次安装/更新 `dax-extra.xml` 或调音台参数变化时才需要重建库（一次性，几秒）；平时在系统 UI 切换原厂 ↔ Bass Boost 完全是运行时 `setParameter(4,...)`，零重启零断音。
- 卸载/关闭模块：删 `dax-extra.xml` 并重建库即可恢复 100% 原厂；hook 失效/未装时 `dax-extra.xml` 存在也无副作用（没人选它，原厂路径默认选 `speaker_volume_low/high` 原设备）。

## 4. Hook 设计（Vector / Xposed API）

### 4.1 作用域 1：`com.miui.misound`

- 版本闸门：要求 `versionCode == 251117`（白名单；未来版本不在名单 → 只写日志，零注入）。
- 结构校验：`t.h` 类存在、字段 `f9307B`（DropDownPreference）、方法 `V0`/`I0`/`D0` 签名匹配；任一失败 → 放弃全部 hook（零注入）。
- 行为：
  - `V0` after：把 title `Bass Boost`、value `bassboost` 追加到 `f9307B` 的 entries/values（若 Dolby 支持/H.j.x() 为真且未存在）；根据 `Settings.Global.audio_lab_bassboost==1` 将选中值设为 `bassboost`。
  - `I0` before：若参数为 `bassboost` → 调用原方法以 `"dolby"` 执行（开启杜比引擎），设置 `audio_lab_bassboost=1` 并 `setBassBoostActive(true)`（通过 AudioEffect setParameter(4) 选 `speaker_bb` 设备）；返回 true。若参数为 `dolby`/`misound`/`harmankardon`/`none` → 清 `audio_lab_bassboost` 并 `setBassBoostActive(false)`（把当前端口切回原厂设备并让系统重新走原生选择）。
  - `D0` after：当 `audio_lab_bassboost==1` 且原返回 `"dolby"` → 返回 `"bassboost"`。
  - `K0` 相关判断：对 `value.equals("dolby")` 增加 `bassboost` 视为 Dolby（保证 Dolby 高级设置显示正确）；其余逻辑透传。
- 任何回调内 try/catch，异常直接走原逻辑，不崩溃 MiSound。

### 4.2 作用域 2：system_server（`system` / `android`）

- 版本闸门/结构校验：miui-services.jar 中 `com.android.server.audio.dolbyeffect.DolbyEffectController`、`android.media.audiofx.AudioEffectCenter`（或 hook AudioEffectCenter.setSelectedTuningDevice(int, String)）存在且方法签名匹配。
- 行为：hook `AudioEffectCenter.setSelectedTuningDevice(int port, String deviceId)` before：
  - 若 `port == 0` 且 `Settings.Global.audio_lab_bassboost == 1` 且 deviceId 在映射表：
    - `speaker_volume_low` → `speaker_bb_low`
    - `speaker_volume_high` → `speaker_bb_high`
    - `default_internal_speaker`、`speaker_landscape`、`speaker_portrait`、`speaker_fold` → `speaker_bb`（兜底 OEM 设备，取 landscape 调音）
    - 其它 deviceId 原样透传。
  - 同时兼容 hook `DolbySpatializerHelper.setSelectedTuningDevice`（若设备后续开启 Spatializer）。
- 另在 `I0` 侧设置/清除 Bass Boost 标志后无需跨进程通信：flag 存 `Settings.Global`（ContentResolver 即时同步），system_server 每次调用时现读；同时 hook 里可主动调用 `setBassBoostActive` 立即切换，不等下一次音量事件。

### 4.3 Bass Boost 立即生效的设备选择

MiSound hook 在选中 Bass Boost 时读取当前 `AudioManager` 媒体音量并与阈值（`DolbyEffectController.mVolumeThreshold` 或简单：音量索引 > 一半/从设备配置读取）比较，选择 `speaker_bb_high` 或 `speaker_bb_low`；也可先直接选 `speaker_bb` 兜底，等下一次音量/设备事件由 system_server hook 接管到 low/high。更稳妥：hook 把当前 `mCurrentVolumeLevel` 字段读出（反射）后按同一规则选。

## 5. 冗余与自动回退（硬要求）

| 场景 | 行为 |
|---|---|
| Vector/LSPosed 未启用或未勾选作用域 | 不注入；系统只有原选项；`dax-extra.xml` 不被任何流程选中，原厂杜比 100% 原样 |
| MiSound 版本不在白名单（≠251117） | 零注入（不改列表、不拦点击），仅日志 `unsupported version=...` |
| 结构校验失败（关键类/方法/字段缺失） | 零注入，放弃全部 hook，不崩溃 MiSound / system_server |
| hook 初始化/回调异常 | 全部 try/catch，异常走原逻辑；system_server 侧异常时仅透传原 deviceId |
| 紧急总开关 | `Settings.Global.audio_lab_bassboost=0` 或 system_server hook 内检测到异常 → 直接透传 |
| DMS 未加载到 OEM tuning（日志/库无 `speaker_bb*`） | AudioEffect `setParameter(4)` 返回 0 但 DMS 报 invalid tuning device，保持原选择；MI hook 校验失败后把 UI 选回 `dolby` 并提示（不谎称成功） |
| `dax-extra.xml` 格式错误/被忽略 | DMS 丢弃 OEM tuning，原厂 6 个 tuning 不受影响；hook 切换失败时静默保留原厂并清除 Bass Boost 标志 |
| 模块脚本异常 | 与 v0.3.6 原有保护一致；boot_count 自禁用不变 |

原则：**hook 层纯增量；失败 = 什么都不做，而不是半坏状态。** `dax-extra.xml` 与 hook 均可独立关闭；关闭后系统行为与未安装本功能完全一致。

## 6. 验收用例

1. 不装/禁用 hook：系统页面无 Bass Boost；原厂杜比、小米音效、原声行为与未改动一致；`dax-extra.xml` 存在也不生效。
2. MiSound versionCode 不匹配：Vector 日志出现跳过信息，页面无注入，无崩溃。
3. hook 正常：选 Bass Boost → 日志 `Complete setting port[internal_speaker] use tuning device[speaker_bb_*]` + `onDapParamUpdate()`，听感立即变为调音版，**无断音、无 DMS/audioserver 重启（pid 不变）**。
4. 选回杜比全景声 → 立即切回原厂 `speaker_volume_low/high`，听感恢复原厂，同样无重启无断音。
5. Bass Boost 下把音量从低拉到高（跨阈值）→ system_server hook 把目标切到 `speaker_bb_high`，单元保护/虚拟低音策略仍生效，不会退回原厂 tuning。
6. 插入/拔出蓝牙或耳机：port≠0 时维持系统原生 tuning；回内置扬声器后 Bass Boost 自动恢复。
7. 重启：Bass Boost 标志持久化（Settings.Global），开机后 MiSound 显示 Bass Boost 并选中对应 OEM 设备；清除标志后恢复原厂显示与声音。
8. 破坏性测试：删除/损坏 `dax-extra.xml`、改错 format_version、卸载模块 → 回到原厂杜比且功能可用。

## 7. 已完成的设备实测记录（2026-12-18）

- 拉取 `MiSound.apk`（22,717,349 B），jadx 反编译确认 `t.h` 的 effect_selection 逻辑与 `c.C0128a`（Dolby AudioEffect）参数码封装。
- 从 `/vendor/lib64/soundfx/libhwdap.so` 反汇编 `DapEffectContext::setParam` 跳转表，确认 param 4 = `setSelectedTuningDevice`、param 5 = `setDapParameter`。
- 从 `/vendor/lib64/libdlbdsservice.so` 字符串/符号确认 OEM tuning 文件为 `/data/vendor/dolby/dax-extra.xml`，解析函数 `TuningFileParser` 字段与 `dax-default.xml` 一致（`format_version`/`tool_version`/`authorized_technologies`/`tuning`），`device_id` 属性 `id` + `endpoint_port`。
- 在设备写入测试 `dax-extra.xml`（tuning `speaker_bb_test` → internal_speaker），删数据库重启 DMS 并触发一次效果连接重建库后，数据库确认出现 `oem` device tuning；随后用 app_process 调用 AudioEffect.setParameter(4, port=0 + "speaker_bb_test") 成功热切换，logcat 确认 `DsContext: Complete setting port[internal_speaker] use tuning device[speaker_bb_test]` 与 `DlbDapEffectContext: onDapParamUpdate()`；端口探测确认 0=internal_speaker。
- 反编译 `/system_ext/framework/miui-services.jar` 中 `com.android.server.audio.dolbyeffect.DolbyEffectController`，确认音量/旋转/设备驱动 device id 选择（`speaker_volume_low/high` 等）并汇聚到 `AudioEffectCenter.setSelectedTuningDevice`。
- 测试结束后已清理设备：删除测试 `dax-extra.xml`，重建干净数据库（6 个原厂 tuning、无 oem 行），恢复媒体音量与模块挂载状态（`/vendor/etc/dolby/dax-default.xml`、`/odm/etc/dolby/dax-default.xml` 挂载仍在）。

## 8. 待实施清单（经用户确认后开始）

1. `src/module`：新增 `gen-extra.sh`/改造 `apply.sh`：从调音台参数生成 `/data/vendor/dolby/dax-extra.xml`（`speaker_bb_low/high/landscape/portrait` 等 OEM tuning，复用现有 al_guard 钳制与保护策略），不再 bind mount 原厂 dax-default.xml；保留重建库 + 重启 DMS 的可靠流程；`uninstall.sh`/`restore.sh` 清理 extra 文件与 Bass Boost 标志。
2. 新增 Xposed 模块（Kotlin/Java，单独 APK 或并入现有 App 的 LSPosed 入口）：`com.miui.misound` 与 `system` 两个 Hook 类，含版本白名单 251117、结构校验、紧急开关、全部 try/catch。
3. App 端（v0.8.x）新增「系统音效入口」开关/状态显示与参数同步（生成 dax-extra.xml 的「应用」仍走现有流程）。
4. 版本号按项目约定升级（模块 v0.4.0 / App 新版本）并补 CHANGELOG 与双语 README。