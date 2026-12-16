# audio-lab v0.1.9 — 内置调音台 v0.6.0：两版音效一键预设（模块 v0.1.8 音效 / 理论最佳）

本轮只动 App（`com.audiolab.tuner` v0.6.0 / versionCode 7），模块脚本、默认种子与调音参数与 v0.1.8 逐字节一致。

## 内容

- **一键预设改为两版音效**（第 1 页「主要调整」顶部）：
  - **模块 v0.1.8 音效（定稿 v6 · 推荐）**：`loadPresetV6()`，只写低音量三档（`speaker_volume_low` / `speaker_volume_landscape` / `speaker_volume_portrait`），**高音量档保持原厂不动**：
    - EQ 20 段显式写值：47/141 = 150、234 = 130、328 = 110、469 = 60、656 = 45（0.1 dB 制，即 15.0/15.0/13.0/11.0/6.0/4.5 dB），其余 14 段一律 0；
    - `bass-mbdrc-enable` = false（关低音多带动态压缩，鼓点瞬态不再被压）；
    - `regulator-enable` = false（关 20 段多带限幅）；`regulator-stress-amount` = 432,432,224,224；`regulator-speaker-dist-enable` = false；
    - 虚拟低频与响度补偿沿用定稿：harmgains -320,88,104,120 / subgains -24,-96,-120 / overall-gain 44 / blend-linear-gain -8 / src 35,160 / mix-freqs 100,400 / mix-frequency 120,320 / calibration 240；
    - 9 个 Profile 的 speaker 端点：虚拟低音开、bass-enhancer 关、volume-leveler 关（amount 0）。
    - 注：模块自带的 +6 dB 小音量电平补偿在 `stream_volumes.xml`（模块挂载），App 只改 `dax-default.xml`。
  - **理论最佳（理论优解 v4）**：保留原 v4 预设与「EQ 归零」按钮，四个外放 tuning 同步写入（EQ 47/141/234 = 50/30/10、其余归零，stress 280,280,128,128、dist 1，cal 240）。
- **新增高级参数**：`Dax.SPECS` 增加 `bass-mbdrc-enable`（BOOL，标签「低音动态压缩 MBDrc」），并加入第 2 页「扬声器保护 regulator」分组；此前该标签不在参数表里，App 无法显示与编辑。
- 第 3 页「关于」文案更新为 v0.6.0 / 配套模块 v0.1.8+。
- version：App `0.6.0`（versionCode 7），`applicationId=com.audiolab.tuner`，签名证书 SHA-256 `d6466e31…` 与 v0.5.0 一致，可直接覆盖安装；模块 `v0.1.9`（versionCode 10）。

## 兼容性

- 模块脚本 / defaults / seed.version 与 v0.1.8 零差异；仅 `apk/audiolab-tuner.apk` 与 `module.prop` 变化。
- 刷入/开机后由 `customize.sh` / `service.sh` 的幂等安装器按 `state/apk.md5` 变化自动覆盖安装新 APK。

## 验证清单

- [x] Gradle `assembleRelease` 构建成功（1m56s，仅 1 条原有 always-true warning）
- [x] `aapt2 dump badging`：package `com.audiolab.tuner` versionCode 7 versionName 0.6.0 label `AudioLab 调音台`
- [x] `apksigner verify --print-certs`：证书 SHA-256 `d6466e310cc0e8575643b2cf620d74a694cbd197b316099b08c6dfa85c4127ad`
- [x] dex 字符串核查：`loadPresetV6`、`bass-mbdrc-enable`、`PRESET_V6_TUNINGS`、`载入 v0.1.8 音效`、`定稿 v6`、`理论最佳`、`AudioLab 调音台 v0.6.0` 均存在
- [x] APK sha256 `732b02262dd4110032703475c1350af89f6e8dd6611512bc51012c5f3b70cb00`（10,971,872 B）已回填 `src\module\apk\audiolab-tuner.apk`
- [x] zip 与 `src\module\` 逐条目哈希一致（15/15）；发布包 sha256 `d42dabe9af8adb7f8570dc5d4e0d88549314e7ff484176f4305d22caef1c6634`（10,715,999 B）
- [ ] 实机：打开新调音台确认两版预设按钮与 MBDrc 开关显示、载入 v6 保存后与模块默认参数一致

## 产物

- `audio-lab-v0.1.9.zip`（module v0.1.9 / versionCode 10，内嵌 `apk/audiolab-tuner.apk` = AudioLab 调音台 v0.6.0 / versionCode 7）