# audio-lab v0.1.7 — 内置调音台升级 AudioLab v0.5.0（三页式 UI）

## UI 重构：FolkShell 框架为主体 + 三页式调音台

本轮只动 App（`com.audiolab.tuner`），模块脚本、默认种子与调音参数零改动。

### 内容

- **App 工程重建落位 `src\app\`**：源主机离线，App 的 Kotlin 源码原在源主机 `new-chat\audio-lab-app\` 不可得；本轮以 v0.4.2 APK（jadx 反编译出 tuner 包语义）+ `D:\APP\FolkShell\src` 框架源码，在 HOOMPC2 重建出**完整可构建工程**（Gradle 8.10 / AGP 8.7.3 / Kotlin 2.0.21 / JDK 17 / compileSdk 35）：
  - 框架层：`data/`、`theme/`、`util/`、`ui/components/`（FolkCard / SettingRow / SwitchRow / SliderRow / ChipGrid / PageScaffold）原样取自 FolkShell 0.17.0；
  - tuner 内核：`tuner/DaxTuner.kt`（Dax / FSpec / TunerEdits / Root / XML 解析与编辑）、`tuner/TunerState.kt`（状态与 refresh / saveAndApply / restoreOriginal / loadPreset / zeroEq / discardAndReload）；
  - UI：`ui/TunerShell.kt`（框架外壳：顶栏 barSurface 毛玻璃 + 底栏/悬浮栏/横屏 Rail + HorizontalPager 三页）、`ui/TunerPages.kt`（三页内容）。
- **第一页「主要调整」**：状态卡（点按重读、挂载/参数双哈希）→ 一键预设（理论优解 v4 / EQ 归零）→ 核心参数（EQ 47/141 Hz、谐波 2/3 次增益、虚拟低频总增益、混入上下限、小音量响度补偿、虚拟低音/音量均衡/失真保护三开关）→ 调音段（6 档 ChipGrid + 同步写入全部外放 tuning）。日常调音只在这一页。
- **第二页「高级调整」**：virtual-bass（12 项）/ bass-enhancer（5 项）/ regulator（6 项）/ 音量与响度 分组完整参数 + Profile 层（9 个 Profile + 10 项参数），按 FSpec 自动渲染开关/滑杆与提示，量程与 v0.4.2 一致（含「本 Profile 无此参数」）。
- **第三页「其他设置」**：操作（保存并生效（约 1 秒静音）/ 恢复原厂（跨重启生效，可再次保存恢复调音）/ 丢弃未保存的修改并重读 + 状态行）、说明、关于。
- 行为修正：
  - 「载入理论优解 v4」先清空全部未保存改动再写入 v4，杜绝对旧手调残留的污染；
  - 「保存并生效」成功后清空改动缓存，界面以重读后的文件状态为准；
  - 状态文案严格按 apply.sh / restore.sh 终检输出：`已生效 ✓ · applied…` / `生效失败 ✗ · failed…` / `已恢复原厂 ✓（重启保持原厂，原调音已备份）· restored…` / `回滚不完整 ✗ …`。
- 版本：App v0.5.0（versionCode 6），`applicationId=com.audiolab.tuner`，`keystore/folkshell.jks` 签名（证书 SHA-256 `d6466e31…` 与 v0.4.2 一致，可直接覆盖安装）。

### 兼容性

- 模块侧：与 v0.1.6 逐条目哈希一致，仅 `apk/audiolab-tuner.apk` 与 `module.prop` 变化；APIs（apply.sh / restore.sh / 路径 / 终检输出）完全未变，旧版 App 设置不受影响。
- 设备侧：刷入/覆盖模块后由 `customize.sh` 或开机 `service.sh` 的幂等安装器按新 APK 的 md5 自动重装（`/data/adb/audio-lab/state/apk.md5` 变化即触发）。

## 验证清单

- [x] Gradle `assembleRelease` 构建成功（9m43s，仅 2 条 warning：Framework 原有 deprecated 字段 + TunerPages 无用条件提示）
- [x] `aapt2 dump badging`：package `com.audiolab.tuner` versionCode 6 versionName 0.5.0 label `AudioLab 调音台`
- [x] `apksigner verify --print-certs`：证书 SHA-256 `d6466e310cc0e8575643b2cf620d74a694cbd197b316099b08c6dfa85c4127ad`，与 v0.4.2 一致
- [x] dex 类核查：`tuner/Dax`、`tuner/TunerState`、`ui/TunerShellKt`、`ui/TunerPagesKt` 存在；旧 `ui/ShellAppKt`、`ui/pages/*` 已移除；三页文案与动作状态文案均在新 dex 中
- [x] zip 与 `src\module\` 逐条目一致；发布包 sha256 `82e0d73b9245f7fd21e879ac8fff9ddbbbe8e3f955ea8fc2e3cbccea0d621a7c`
- [x] 新 APK sha256 `58026617846a71d0a701568321b4b0df6fe4faf21945a4da7d4481784cd50f50`（10,971,872 B）已回填 `src\module\apk\audiolab-tuner.apk`
- [ ] 实机：覆盖刷入后打开调音台确认三页布局、切页与保存/恢复流程（待设备上线）
- [ ] 待办（沿用）：v0.1.6 登记的鼓点回退 Test A/B/C 单变量实测

## 产物

- `audio-lab-v0.1.7.zip`（module v0.1.7 / versionCode 8，内嵌 `apk/audiolab-tuner.apk` = AudioLab 调音台 v0.5.0 / versionCode 6）