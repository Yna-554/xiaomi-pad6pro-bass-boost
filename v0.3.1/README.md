# audio-lab v0.3.1 — 虚拟低音分区（分频点划界）

- 模块 `audio_lab` **v0.3.1**（versionCode 13）+ 内置调音台 App **v0.8.1**（versionCode 10，`com.audiolab.tuner`）
- 安装包：`audio-lab-v0.3.1.zip`，刷入即自动装/升级 APK（签名一致，可覆盖安装）

## 为什么做这一版（实测依据）
低音压力测试结果：**80 Hz 基本不可闻、120 Hz 已明显变小** → 这台平板的真实单元在 140 Hz 以下几乎发不出声。
之前在低频段堆 +20 dB EQ（47/141 Hz），实际是在**空推冲程 + 加热音圈**：听不到，还会把保护顶起来，反过来把鼓点压薄。这就是「鼓点单薄 / 打底」的一个根因。

所以把**分频点以下全部交给虚拟低音**（基频提取 → 合成谐波 → 混回到单元做得出来的频段），真实单元只干它能干的活。

## 三档分频点（首屏「虚拟低音分区」）
| 档位 | 分频点 | 基频提取 | 谐波混回 | 两段谐波起点 | harmgains / overall |
|---|---|---|---|---|---|
| 保守 | 240 Hz | 30–240 | 240–720 | 240 / 480 | -320,128,144,160 / 72 |
| 平衡（默认） | 180 Hz | 30–180 | 180–540 | 180 / 360 | -320,112,128,144 / 60 |
| 激进 | 140 Hz | 30–140 | 140–420 | 140 / 280 | -320,96,112,128 / 48 |

规律：分频点越低 → 虚拟化的内容越少（真实单元保真更多，但下潜段越容易过载）；越高 → 越保单元，低频全靠谐波合成。

## 低频 EQ 收敛（同一张卡上的开关，默认开）
- **开**：低于分频点的 EQ 段归零（180 Hz 档 = 47/141 Hz；240 Hz 档另加 234 Hz），不空推冲程，听感由虚拟低音补。
- **关**：分频点以下仍保留原 EQ 提升 —— 冲程与发热上升，可能又把保护顶起来压鼓点。

如果换成平衡档后觉得整体变薄，两条路：① 切「激进 140」让 141 Hz 重新由单元发；② 关掉 EQ 收敛对比。

## 与既有机制的关系
- 档位音效（原厂 / 基础增强 / 平衡 / 极致低音）照旧，分区参数在其后叠加，覆盖 `virtual-bass-*` 五项并（可选）清低频 EQ。
- 单元保护仍生效：保护开时**大音量档写原厂限幅参数**（原厂 47/141 本来就是 0、234 Hz 是 -6.8 dB），所以大音量既不空推也不超出原厂冲程。
- 模块硬上限 `al_guard` 对 `virtual-bass-overall-gain ≤ 80` 依然生效；三档取值 48/60/72 均在限内。

## 状态持久化
不新增状态文件：分区从 `speaker_volume_low` 的 `virtual-bass-src-freqs.frequency_high` 反推（取 240/180/140 最近值），收敛从 47 Hz band 是否为 0 反推。重装、重启、恢复原厂后都能正确显示。

## 种子与校验
- 新种子 v5 = `params/params-v9-zone180.xml`（102,798 B，md5 `fbcf3a2a4e58080b3e4e38f12b7a63de`）：三个低音量 tuning 写平衡档 180 Hz + 47/141 Hz EQ 归零；`speaker_volume_high` 一字未改（原厂限幅）。
- 旧种子（v4 及更早）刷入本版会自动备份并升级到 v5。
- 离线用 `al_guard` 同规则扫描新种子：**violations=0**（不改一处、哈希不变）。

## 主要改动文件
- `src/app/app/src/main/java/com/folkshell/shell/tuner/TunerState.kt`：`VB_ZONES` / `zoneHarm()` / `zoneGain()` / `applyZoneInto()` / `vbCut` / `eqGuard` / `chooseVbZone()` / `chooseEqGuard()`，`selectGear()` 叠加分区，`refresh()` 反推状态。
- `src/app/app/src/main/java/com/folkshell/shell/ui/TunerPages.kt`：首屏「虚拟低音分区」卡（三档 + 收敛开关）。
- `src/app/app/build.gradle.kts`：versionCode 10 / versionName 0.8.1。
- `src/module/defaults/dax-default.xml`、`defaults/seed.version`=5、`src/module/module.prop` v0.3.1/13、`src/module/apk/audiolab-tuner.apk`。
- `src/tools-extra/build-seed-v9.ps1`：种子生成脚本（可复现）。
- 模块 shell 脚本本轮零变更。
