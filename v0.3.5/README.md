# Xiaomi Pad 6 Pro Bass Boost · 小米 Pad 6 Pro 低音增强

**Audio Lab — Magisk / KernelSU / APatch module `audio_lab` + built-in tuner app "AudioLab Tuner"**
**Audio Lab — Magisk / KernelSU / APatch 模块 `audio_lab` + 内置调音台 App「AudioLab 调音台」**

Xiaomi Pad 6 Pro (liuqin / 23046RP50C) Dolby DAX speaker tuning: nothing on the system partition is modified — the module bind-mounts an overridden Dolby config `dax-default.xml` to release the low frequencies and punch that the stock "safe template" suppresses at low volume.

面向小米平板 6 Pro（liuqin / 23046RP50C）的杜比 DAX 外放调音：不改分区，用 bind-mount 覆盖杜比配置文件 `dax-default.xml`，把原厂在低音量下被“安全模板”压掉的低频与鼓点释放出来。

> **Jump to / 跳转：** [English](#english) · [简体中文](#简体中文)
>
> **Current version / 当前版本：** Module 模块 `v0.3.5` (versionCode 17) / Tuner App 调音台 `v0.8.5` (versionCode 14) — see [Releases / 发行版](https://github.com/Yna-554/xiaomi-pad6pro-bass-boost/releases)

---

## English

### ⚠️ Disclaimer

**This module is only intended to improve audio quality.**

If using this module, improper operation, or any other cause leads to any consequence (including but not limited to: speaker driver damage, accelerated aging, abnormal noise, abnormal volume, system instability, data loss, etc.), **the author takes no responsibility whatsoever**.

- Flashing requires root and relies on bind-mounting system files, which is risky on its own — evaluate and accept it yourself.
- Speakers have physical limits: forcing bass out at low volume has a cost (excursion, heat, lifespan). The module has hard caps and a "Driver Protection" switch built in, but **if you disable protection or disable virtual bass and use high volume, you bear the consequences**.
- Test at low volume first; "it still makes sound" does not mean "the driver is unharmed".

### Compatibility (read first)

| ROM | Status |
|---|---|
| Xiaomi Pad 6 Pro (liuqin / 23046RP50C) + **Zuomengshu HyperOS 4 port** (base 6 Pro OS3.0.7.0, ported from Pad 8 Pro OS4.0.5.0 / Android 17) | ✅ **Tested and working (the only ROM guaranteed so far)** |
| Same device, official HyperOS 3 | ⚠️ Highly likely to work, not verified on real hardware (see reasoning below) |
| Same device, official HyperOS 1 / 2, MIUI Pad 14 | ❓ Unknown, self-test with the checklist below |
| Other Xiaomi / Redmi tablets or phones | ❓ Not guaranteed. Only possible if the ROM's Dolby config structure matches the Pad 6 Pro |

**Verified ROM source / 已验证 ROM 来源：** <https://www.coolapk.com/feed/74388102>

#### Why we cannot say "all HyperOS ROMs work"

The module does not edit a generic EQ file; it depends on the **exact structure** of the Dolby DAX config in this device's ROM. These 5 points are hard prerequisites — if one is missing, the module may have no effect or only partial effect:

1. **Both config files exist**: `/vendor/etc/dolby/dax-default.xml` and `/odm/etc/dolby/dax-default.xml` (both must be mounted, final check 2/2).
2. **`dax-default.xml` structure matches**: 90–130 KB, exactly 6 `<tuning>` blocks, contains `speaker_volume_low`.
3. **The four tuning names match**: `speaker_volume_low`, `speaker_volume_high`, `speaker_landscape`, `speaker_portrait` (the app's gear presets write these four).
4. **Dolby service and runtime library paths match**: service `dms-hal-2-0`, runtime library `/data/vendor/dolby/dax_sqlite3.db`.
5. **(Only for low-volume level compensation)** `/vendor/etc/audio_policy_engine_stream_volumes.xml` is 15–30 KB and contains the `SPEAKER` curve in the `music` group.

**If a prerequisite fails, nothing is broken**: the module validates before mounting and skips mounting on failure (the app reports "apply failed"); if the app fails to merge parameters, it reports an error instead of writing. It is a "safe failure", but there is no effect either.

#### Self-test commands (root shell)

```sh
# 1+2. Files, sizes, number and names of tuning blocks
wc -c /vendor/etc/dolby/dax-default.xml /odm/etc/dolby/dax-default.xml
F=/vendor/etc/dolby/dax-default.xml; [ -f "$F" ] || F=/odm/etc/dolby/dax-default.xml
wc -c "$F"; grep -c '<tuning ' "$F"; grep -o 'tuning name="[^"]*"' "$F" | sort -u

# 4. Dolby service and runtime library
getprop | grep -iE 'dms|dolby'
ls -l /data/vendor/dolby/

# 5. Level compensation curve file
wc -c /vendor/etc/audio_policy_engine_stream_volumes.xml
```

Open an issue with the output and we can tell whether that ROM works and what needs changing.

#### About HyperOS 3 / older versions (inference, not a guarantee)

- This HyperOS 4 port uses **official Xiaomi Pad 6 Pro OS3.0.7.0** as the base and ports the Pad 8 Pro OS4.0.5.0 (Android 17) system layer; its release notes explicitly state "Dolby tuning is built in only for 6 Max; 6 Pro has side effects and is not included", which means **the Dolby config in the 6 Pro port is still the 6 Pro's own stock config**.
- Therefore official **HyperOS 3 (same OS3.0.7.0 generation)** on the same device very likely has the same DAX structure and the module very likely works, but it is **not verified on hardware**.
- **HyperOS 2 and earlier, MIUI Pad 14**: we cannot confirm whether the Dolby config already had the `speaker_volume_low / high / landscape / portrait` segmentation (especially landscape/portrait) — check with the commands above.
- **Other devices**: phones usually lack the landscape/portrait blocks and may not have 6 tunings, so the current gear presets would fail to merge — not recommended to flash directly.

### Features

- **No partition changes**: bind-mount only; restoring stock is just unmounting; uninstalling the module restores everything.
- **Three sound gears on first screen + "Extreme Bass / 极致低音" collapsible with three legacy heavy presets**:
  - Stock / 原厂: remove all mounts, back to factory tuning
  - Basic Boost / 基础增强: v0.1.8 original flavor (final v6, Dolby bass enhancer off)
  - Balanced / 平衡模式: Basic Boost + Dolby bass enhancer on
  - **Extreme Bass / 极致低音** (collapsible, legacy heavy presets, ordered from lighter to heavier bass):
    - Heavy 1 / 偏重一档 (old Basic Boost): same as Balanced (v6 + bass enhancer on)
    - Heavy 2 / 偏重二档 (old Balanced): EQ 16.5/16/14.5/12.5/8/5.5/3 dB, harm -320,104,120,136 / 54, cal 280, stress 480/480/240/240, enhancer 256 / 220 / 20
    - Heavy 3 / 偏重三档 (old Extreme Bass): EQ 20/19/17/15/11/8/5/3 dB, harm -320,128,144,160 / 72, cal 360, stress 512/512/256/256, enhancer 384 / 250 / 28 (stress is clamped by the module hard ceiling)
- **Write dialog**: while writing/mounting/restarting the audio service, a modal "正在写入音效，请勿关闭软件" dialog with a spinner is shown and cannot be dismissed.
- **Driver Protection** (red switch):
  - On: **full power at low/medium volume; at high volume the stock limiting parameters are written back** (stock stress / distortion protection / MBDrc)
  - Off: high volume also runs the full tuning (a red risk warning pops up and stays on the card)
  - No matter what, the module has a **hard driver ceiling** that clamps parameters before mounting.
- **Virtual bass zones** (below the crossover the sound is produced by virtual bass, based on measured roll-off):
  - **Max Lifespan / 最大寿命**: everything below 240 Hz is virtual (the real driver never touches the sub-bass region; safest for the driver)
  - **Balanced / 平衡**: below 180 Hz virtual (default)
  - **Best Bass / 最佳低音**: below 140 Hz virtual (the real driver does more work; fullest bass)
- **Virtual bass switch**: turning it off hands the whole low end back to the real driver — "full power" at low volume, but high volume accelerates driver aging (red warning in the UI).
- **Low-frequency EQ guard**: on = EQ below the crossover is zeroed, improves driver lifespan; off = keep the boost, better bass.
- **Low-volume level compensation (3 options)**: `+6 dB` (default) / `+3 dB` / stock curve (switch to it if minimum volume is too loud).
- **Module + APK in one**: flashing the module automatically installs/upgrades the built-in tuner (same signature, upgrade in place).
- **Safety nets**: parameter structure validation; auto-disable after 3 consecutive boot failures; auto-rollback to stock if `audioserver` is abnormal; `apply/restore` concurrency lock; DAX DB invalidation and rebuild wait.

### Installation

**Requirements**: rooted (Magisk / KernelSU / APatch); running the "guaranteed" ROM above (or self-test passes the 5 prerequisites).

1. Flash `audio-lab-vX.Y.Z.zip` in your root manager (Magisk / KernelSU / APatch).
2. Reboot (or it takes effect right after installation).
3. If the built-in app was not installed automatically: install `apk/audiolab-tuner.apk` from the module package manually, or run `pm install -r /data/adb/modules/audio_lab/apk/audiolab-tuner.apk`.
4. **Grant superuser to `com.audiolab.tuner` in your root manager** (in APatch add it to the "Superuser" list, otherwise the app reports `su: error=13`).
5. Open "AudioLab 调音台" → pick a gear → tap **Apply / 应用并生效** (audio mutes for about 1 second; normal).

> MIUI / HyperOS may block `adb install` (`INSTALL_FAILED_USER_RESTRICTED`); use `pm install` as root or install manually.

**Restore stock**: choose "原厂" (Stock) in the app → Apply; or run `sh /data/adb/modules/audio_lab/restore.sh` as root.
**Uninstall**: remove the module in the root manager and reboot.

### Usage (three-page tuner)

**Page 1 · Main**
- Three gears at the top + "极致低音" collapsible (three legacy heavy presets) + "应用并生效" (Apply) button
- **Driver Protection** card: protection switch → (red warning when off) → virtual bass switch → virtual bass zone (3 options) → low-frequency EQ guard
- Low-volume level (3 options): `+6 dB` / `+3 dB` / off (stock curve)
- "详细调整" (Advanced details) collapsible: core EQ, virtual bass parameters, loudness compensation and other raw parameters

**Page 2 · Advanced**: all tuning / profile sliders, grouped (usually no need to touch).

**Page 3 · Misc**: parameter hash / mount state, restore stock, log path, troubleshooting notes.

> Tip: when auditioning gears **do not turn the volume up** (restarting the audio service mutes for about 1 second); after switching, wait a few seconds for it to take effect before judging.

### How it works (short version)

1. On Xiaomi devices, Dolby DAX reads `/vendor/etc/dolby/dax-default.xml` (and the `odm` copy) as the tuning definition; runtime parameters live in `/data/vendor/dolby/dax_sqlite3.db`.
2. The module `bind-mount`s the tuned parameter file over both paths (with `chcon` to `vendor_configs_file`, otherwise the Dolby HAL cannot read it).
3. It invalidates `dax_sqlite3.db` → restarts `dms-hal-2-0` (Dolby manager service) so it re-imports from XML → waits for the DB to rebuild → restarts `audioserver` so the change takes effect immediately.
4. Optionally mounts `audio_policy_engine_stream_volumes.xml` at the same time to raise the low-volume level curve (`+6 / +3 dB`).
5. Before mounting, `al_guard` clamps in place to the hard limits: EQ (≤150 Hz +20 dB / 150–500 Hz +18 dB / 500 Hz–1 kHz +12 dB / >1 kHz +12 dB), stress ≤432/432/224/224 (high-volume block 384/192), bass boost ≤384, calibration ≤400, virtual bass overall gain ≤80, and the high-volume block forces distortion protection + MBDrc on.

**Why the stock low volume is so flat**: on this tablet, 120 Hz is already noticeably quieter and 80 Hz is basically inaudible; the stock config pushes 234–1031 Hz down by -6.8 to -10.9 dB as a "safe template", virtual bass is effectively off (harmonic gains -145 dB, overall gain 0), and `speaker_volume_low` is byte-for-byte identical to `speaker_volume_high`. This module replaces that conservative template with "full power at low volume, restraint at high volume" and uses virtual bass to turn the sub-bass the driver cannot reproduce into harmonics.

### Parameter reference

**Three first-screen gears + three legacy heavy gears in the "极致低音" collapsible** (`speaker_volume_low`, `speaker_landscape`, `speaker_portrait` are written identically; with protection on, `speaker_volume_high` is written back to stock limiting)

| Gear | EQ 47/141/234/328/469/656/844/1031 Hz (0.1 dB) | Dolby bass enhancer | Virtual bass harmgains / overall | Calibration | Stress | Bass boost / cutoff / width |
|---|---|---|---|---|---|---|
| Basic Boost (v0.1.8 flavor) | 150/150/130/110/60/45/0/0 | off | -320,88,104,120 / 44 (overridden by zone when virtual bass is on) | 240 | 432,432,224,224 | 192 / 200 / 16 |
| Balanced | 150/150/130/110/60/45/0/0 | on | same as above | 240 | 432,432,224,224 | 192 / 200 / 16 |
| Heavy 1 (old Basic Boost) | 150/150/130/110/60/45/0/0 | on | same as above | 240 | 432,432,224,224 | 192 / 200 / 16 |
| Heavy 2 (old Balanced) | 165/160/145/125/80/55/30/0 | on | -320,104,120,136 / 54 | 280 | 480,480,240,240 (clamped to 432,432,224,224) | 256 / 220 / 20 |
| Heavy 3 (old Extreme Bass) | 200/190/170/150/110/80/50/30 | on | -320,128,144,160 / 72 | 360 | 512,512,256,256 (clamped to 432,432,224,224) | 384 / 250 / 28 |

**Virtual bass zones** (override the `virtual-bass-*` five items of the gears above)

| Zone | Crossover | Fundamental extraction src-freqs | Harmonic mix-back mix-freqs | Mix-frequency | harmgains / overall |
|---|---|---|---|---|---|
| Max Lifespan | 240 Hz | 30–240 | 240–720 | 240 / 480 | -320,128,144,160 / 72 |
| Balanced (default) | 180 Hz | 30–180 | 180–540 | 180 / 360 | -320,112,128,144 / 60 |
| Best Bass | 140 Hz | 30–140 | 140–420 | 140 / 280 | -320,96,112,128 / 48 |

### Troubleshooting

| Symptom | Fix |
|---|---|
| "Apply failed" after tapping Apply | Check the last lines of `/data/adb/audio-lab/log/boot.log`; usually parameter validation or mount failure |
| No audible change after applying | Confirm the app shows "已生效 ✓"; make sure no other sound effect in Dolby settings overrides it; toggle "Dolby Atmos / Xiaomi Sound" once; look for `apply: 完成` in the log |
| "Merge failed: XML missing" | That ROM's tuning/Profile structure differs from the Pad 6 Pro (see compatibility self-test) |
| Want to go fully back to stock | App → "原厂" → Apply; or `sh /data/adb/modules/audio_lab/restore.sh`; or uninstall the module and reboot |
| About 1 second of silence when switching | Normal (`audioserver` restart) |
| App reports `Cannot run program "su": error=13` | `com.audiolab.tuner` has not been granted superuser in the root manager |

Logs: `/data/adb/audio-lab/log/boot.log`; parameters: `/data/adb/audio-lab/params/`; backups: `/data/adb/audio-lab/params/backup/`.

### Repository layout

| Path | Description |
|---|---|
| `src/module/` | The module itself (scripts, `module.prop`, `defaults/` seed params, `apk/audiolab-tuner.apk`) |
| `src/app/` | Tuner app Gradle project (Kotlin + Compose + Material3, FolkShell UI framework) |
| `docs/` | Technical design, development notes, archived developer README |
| `vX.Y.Z/` | Module zips and README for each release (also uploaded as GitHub Releases) |
| `params/` | Tuning parameter XML snapshots from each stage |
| `reference/` | Decompiled reference sources and stock audio config samples |
| `archive/`, `audio-lab-test/`, `logs/` | Historical archives, test captures, build logs |
| `CHANGELOG.md` | Version changelog for module and app (every change bumps the version and is logged) |

Development / build / release process: [`docs/开发说明.md`](docs/开发说明.md); technical design: [`docs/技术设计.md`](docs/技术设计.md).

### Credits

- Xiaomi Pad 6 Pro / Snapdragon 8+ / Dolby DAX hardware platform
- Port author 做梦书 and the [HyperOS 4 port notes](https://www.coolapk.com/feed/74388102) (the only verified ROM for this project)
- Magisk / KernelSU / APatch communities

**This module is for personal study and exchange only. / 本模块仅供个人学习交流使用。**

---

## 简体中文

### ⚠️ 免责声明

**本模块仅用于提升音频效果。**

如果因为使用本模块、操作不当，或其他任何原因（包括但不限于：扬声器单元损坏、加速老化、异响、音量异常、系统不稳定、数据丢失等）造成任何后果，**作者概不负责**。

- 刷入本模块需要 root，并依赖修改系统文件的挂载（bind-mount），本身有风险，请自行评估并承担。
- 扬声器有物理极限：小音量下把低频“补出来”是有代价的（冲程、发热、寿命）。模块内置了硬性上限与「单元保护」，但**关闭保护、关闭虚拟低音后的大音量使用，后果由使用者自行承担**。
- 建议先在低音量下试听；不要把“能出声”当成“没伤单元”。

### 支持情况（重要，请先看）

| ROM | 状态 |
|---|---|
| 小米平板 6 Pro（liuqin / 23046RP50C）+ **做梦书 HyperOS 4 移植包**（底包 6 Pro OS3.0.7.0，移植自小米平板 8 Pro OS4.0.5.0 / Android 17） | ✅ **实测通过（目前唯一保证支持的 ROM）** |
| 同机型 官方 HyperOS 3（澎湃 3） | ⚠️ 高概率可用，未实机验证（见下方理由） |
| 同机型 官方 HyperOS 1 / 2、MIUI Pad 14 | ❓ 未知，需按下方清单自测 |
| 其他小米 / 红米平板、手机 | ❓ 不保证。只有 ROM 的杜比配置结构与平板 6 Pro 一致时才可能工作 |

**已验证 ROM 来源（保证支持）：** <https://www.coolapk.com/feed/74388102>

#### 为什么不能直接说“澎湃都能用”

模块不是改一个通用 EQ 文件，它依赖这台设备 ROM 里杜比 DAX 配置的**具体结构**。以下 5 条是硬性前提，缺一条就可能“不生效”或“只生效一部分”：

1. **两份配置文件都存在**：`/vendor/etc/dolby/dax-default.xml` 与 `/odm/etc/dolby/dax-default.xml`（模块要求两份都挂上，终检 2/2）
2. **`dax-default.xml` 结构一致**：大小 90–130 KB、恰好 6 个 `<tuning>`、包含 `speaker_volume_low`
3. **4 个调音段的名字一致**：`speaker_volume_low`、`speaker_volume_high`、`speaker_landscape`、`speaker_portrait`（App 的档位预设按这 4 个写）
4. **杜比服务与运行时库的位置一致**：服务名 `dms-hal-2-0`、运行时库 `/data/vendor/dolby/dax_sqlite3.db`
5. **（仅小音量电平补偿用到）** `/vendor/etc/audio_policy_engine_stream_volumes.xml` 大小 15–30 KB 且含 `music` 组的 `SPEAKER` 曲线

**不满足时不会破坏系统**：模块会在挂载前校验参数，校验不过就不挂载（App 会提示“生效失败”）；App 合并参数失败会直接提示而不写入。属于“安全失败”，但也就没有效果。

#### 自测命令（root shell）

```sh
# 1+2. 文件、大小、调音段数量与名字
wc -c /vendor/etc/dolby/dax-default.xml /odm/etc/dolby/dax-default.xml
F=/vendor/etc/dolby/dax-default.xml; [ -f "$F" ] || F=/odm/etc/dolby/dax-default.xml
wc -c "$F"; grep -c '<tuning ' "$F"; grep -o 'tuning name="[^"]*"' "$F" | sort -u

# 4. 杜比服务与运行时库
getprop | grep -iE 'dms|dolby'
ls -l /data/vendor/dolby/

# 5. 电平补偿曲线文件
wc -c /vendor/etc/audio_policy_engine_stream_volumes.xml
```

把输出发 issue 即可判断该 ROM 能不能用、需要改哪里。

#### 关于澎湃 3 / 更早版本（我的推断，非保证）

- 这个 HyperOS 4 移植包是以 **小米平板 6 Pro 官方 OS3.0.7.0** 为底包、移植小米平板 8 Pro 的 OS4.0.5.0（Android 17）系统层；移植说明里明确写了「杜比调音仅 6 Max 内置，6 Pro 存在副作用不予内置」，也就是说 **6 Pro 移植包的杜比配置就是沿用 6 Pro 自己的原厂配置**。
- 因此，同机型官方 **HyperOS 3（OS3.0.7.0 同代）** 的 DAX 结构大概率与此 ROM 一致，模块大概率可用，但**没有实机验证**。
- **HyperOS 2 及更早、MIUI Pad 14**：当时杜比配置里是否已经有 `speaker_volume_low / high / landscape / portrait` 这套分段（尤其 landscape/portrait 两段），我无法确认，必须用上面的命令看一眼。
- **其他设备**：手机通常没有 landscape/portrait 两段，tuning 数量也未必是 6 → 当前的档位预设会合并失败，不建议直接刷。

### 特性

- **不改分区**：只 bind-mount 覆盖，恢复原厂只需摘挂载；随时可卸载模块还原。
- **三档首屏音效 +「极致低音」折叠（三档旧版偏重音效）**：
  - 原厂：摘掉全部挂载，回到出厂调音
  - 基础增强：v0.1.8 原味（定稿 v6，杜比低音增强关）
  - 平衡模式：基础增强 + 开杜比低音增强
  - **极致低音**（折叠区内三档，按低音由弱到强排序）：
    - 偏重 · 一档（旧基础增强）：与平衡模式同款（v6 + 低音增强开）
    - 偏重 · 二档（旧平衡模式）：EQ 16.5/16/14.5/12.5/8/5.5/3 dB，谐波 -320,104,120,136 / 54，校准 280，应力 480/480/240/240，低音增强 256 / 220 Hz / 20
    - 偏重 · 三档（旧极致低音）：EQ 20/19/17/15/11/8/5/3 dB，谐波 -320,128,144,160 / 72，校准 360，应力 512/512/256/256，低音增强 384 / 250 Hz / 28（应力由模块硬上限钳制）
- **写入弹窗**：写入参数 / 挂载 / 热重启音频服务期间显示不可关闭的「正在写入音效，请勿关闭软件」加载弹窗。
- **单元保护**（红色开关）：
  - 开：**中低音量满血，大音量档整段写回原厂限幅参数**（原厂应力/失真保护/MBDrc）
  - 关：大音量也跑满档调音（会弹红色风险警告，关掉后卡内常驻警示）
  - 无论怎么关，模块底层还有一道**硬性单元上限**在挂载前就地钳制
- **虚拟低音分区**（分频点以下改由虚拟低音发声，按实测下潜划界）：
  - **最大寿命**：240 Hz 以下全虚拟（真单元不碰下潜段，最省单元）
  - **平衡**：180 Hz 以下虚拟（默认）
  - **最佳低音**：140 Hz 以下虚拟（真单元多发声，低频量感最足）
- **虚拟低音开关**：关闭后低频整段交回真单元硬推 —— 小音量下“满血”，但大音量会加速单元老化（界面会红字提示）
- **低频 EQ 收敛**：开 = 低于分频点的 EQ 归零，可改善单元寿命；关 = 保留提升，更好的低音效果
- **小音量电平三档**：`+6 dB`（默认）/ `+3 dB` / 原厂曲线（最低音量嫌大就切它）
- **模块 APK 一体**：刷入模块即自动安装/升级内置调音台（签名一致可覆盖安装）
- **防呆与兜底**：参数结构校验；连续 3 次启动失败自动禁用；`audioserver` 异常自动回滚原厂；`apply/restore` 并发锁；DAX 库作废与重建等待

### 安装

**要求**：已 root（Magisk / KernelSU / APatch）；系统为上面“保证支持”的 ROM（或自测满足 5 条前提）。

1. 在 root 管理器（Magisk / KernelSU / APatch）中刷入 `audio-lab-vX.Y.Z.zip`。
2. 重启（或安装完成后直接生效）。
3. 若内置 App 未自动装上：在管理器里手动安装模块包里的 `apk/audiolab-tuner.apk`，或执行 `pm install -r /data/adb/modules/audio_lab/apk/audiolab-tuner.apk`。
4. **在 root 管理器里把 `com.audiolab.tuner` 设为超级用户**（APatch 需在“超级用户”列表里授权，否则 App 报 `su: error=13`）。
5. 打开「AudioLab 调音台」→ 选一个档位 → 点 **应用并生效**（会静音约 1 秒，属正常）。

> MIUI / HyperOS 可能拦截 `adb install`（`INSTALL_FAILED_USER_RESTRICTED`），用 root 身份 `pm install` 或手动点安装即可。

**恢复原厂**：App 选「原厂」→ 应用并生效；或 root 下执行 `sh /data/adb/modules/audio_lab/restore.sh`。
**卸载**：root 管理器里移除模块并重启。

### 使用说明（三页调音台）

**第一页 · 主要调整**
- 顶部三档音效 +「极致低音」折叠（旧版三档偏重音效）+ 「应用并生效」按钮
- **单元保护**卡：保护开关 →（关闭时红字警告）→ 虚拟低音开关 → 虚拟低音分区三档 → 低频 EQ 收敛
- 小音量电平三档：`+6 dB` / `+3 dB` / 关闭（原厂曲线）
- 「详细调整」折叠区：核心 EQ、虚拟低频各项、响度补偿等原始参数

**第二页 · 高级调整**：全部 tuning / profile 参数滑杆，按分组展开（平时不用动）。

**第三页 · 其他设置**：参数哈希/挂载状态、恢复原厂、日志路径、出问题时的兜底说明。

> 提示：试听不同档位时**不要拉大音量**（重启音频服务会静音约 1 秒）；切换后等几秒确认生效再评价听感。

### 工作原理（简版）

1. 杜比 DAX 在小米设备上读取 `/vendor/etc/dolby/dax-default.xml`（及 `odm` 同名文件）作为调音定义；运行时参数存在 `/data/vendor/dolby/dax_sqlite3.db`。
2. 模块把调好的参数文件 `bind-mount` 到上述两个路径（并 `chcon` 成 `vendor_configs_file`，否则杜比 HAL 读不到）。
3. 作废 `dax_sqlite3.db` → 重启 `dms-hal-2-0`（杜比管理服务）让它从 XML 重导 → 等库重建 → 重启 `audioserver` 让改动立刻生效。
4. 可选：同时挂 `audio_policy_engine_stream_volumes.xml`，抬高小音量段的电平曲线（`+6 / +3 dB`）。
5. 挂载前 `al_guard` 按硬上限就地钳制：EQ（≤150 Hz +20 dB / 150–500 Hz +18 dB / 500 Hz–1 kHz +12 dB / >1 kHz +12 dB）、应力 ≤432/432/224/224（大音量档 384/192）、低音增强 ≤384、校准 ≤400、虚拟低音总增益 ≤80，且大音量档强制失真保护 + MBDrc 开。

**为什么原厂小音量这么平**：实测这台平板 120 Hz 已明显变小、80 Hz 基本不可闻，原厂把 234–1031 Hz 整段压了 -6.8 ~ -10.9 dB 当“安全模板”，虚拟低音实际是关的（谐波增益 -145 dB、总增益 0），且 `speaker_volume_low` 与 `speaker_volume_high` 逐字节相同。本模块做的事就是把这套保守模板换成“小音量满血、大音量收手”，并用虚拟低音把单元做不出来的下潜段补成谐波听感。

### 参数速查

**首屏三档 +「极致低音」折叠内三档**（`speaker_volume_low`、`speaker_landscape`、`speaker_portrait` 三段同写；受保护时 `speaker_volume_high` 写回原厂限幅）

| 档位 | EQ 47/141/234/328/469/656/844/1031 Hz（0.1 dB） | 杜比低音增强 | 虚拟低音 harmgains / overall | 校准 cal | 应力 stress | 低音增强 boost / cutoff / width |
|---|---|---|---|---|---|---|
| 基础增强（v0.1.8 原味） | 150/150/130/110/60/45/0/0 | 关 | -320,88,104,120 / 44（开虚拟低音时由分区覆盖） | 240 | 432,432,224,224 | 192 / 200 / 16 |
| 平衡模式 | 150/150/130/110/60/45/0/0 | 开 | 同上 | 240 | 432,432,224,224 | 192 / 200 / 16 |
| 偏重 · 一档（旧基础增强） | 150/150/130/110/60/45/0/0 | 开 | 同上 | 240 | 432,432,224,224 | 192 / 200 / 16 |
| 偏重 · 二档（旧平衡模式） | 165/160/145/125/80/55/30/0 | 开 | -320,104,120,136 / 54 | 280 | 480,480,240,240（钳制到 432,432,224,224） | 256 / 220 / 20 |
| 偏重 · 三档（旧极致低音） | 200/190/170/150/110/80/50/30 | 开 | -320,128,144,160 / 72 | 360 | 512,512,256,256（钳制到 432,432,224,224） | 384 / 250 / 28 |

**虚拟低音分区**（覆盖上面档位的 `virtual-bass-*` 五项）

| 档位 | 分频点 | 基频提取 src-freqs | 谐波混回 mix-freqs | 混入频率点 mix-frequency | harmgains / overall |
|---|---|---|---|---|---|
| 最大寿命 | 240 Hz | 30–240 | 240–720 | 240 / 480 | -320,128,144,160 / 72 |
| 平衡（默认） | 180 Hz | 30–180 | 180–540 | 180 / 360 | -320,112,128,144 / 60 |
| 最佳低音 | 140 Hz | 30–140 | 140–420 | 140 / 280 | -320,96,112,128 / 48 |

### 排错

| 现象 | 处理 |
|---|---|
| 应用后显示“生效失败” | 看 `/data/adb/audio-lab/log/boot.log` 最后几十行；多为参数校验不过/挂载失败 |
| 应用后听不出变化 | 确认 App 停在“已生效 ✓”；确认没在杜比设置里被别的音效覆盖；切换一次“杜比全景声 / 小米音效”开关；看日志中 `apply: 完成` 那一行 |
| 提示“合并失败：XML 丢失” | 该 ROM 的 tuning/Profile 结构与平板 6 Pro 不一致（见兼容性自测） |
| 想要彻底回原厂 | App 选「原厂」→ 应用并生效；或 `sh /data/adb/modules/audio_lab/restore.sh`；或直接卸载模块重启 |
| 切换时静音约 1 秒 | 正常现象（`audioserver` 重启） |
| App 报 `Cannot run program "su": error=13` | root 管理器里没把 `com.audiolab.tuner` 设为超级用户 |

日志：`/data/adb/audio-lab/log/boot.log`；参数：`/data/adb/audio-lab/params/`；备份：`/data/adb/audio-lab/params/backup/`。

### 仓库结构

| 路径 | 说明 |
|---|---|
| `src/module/` | 模块本体（脚本、`module.prop`、`defaults/` 种子参数、`apk/audiolab-tuner.apk`） |
| `src/app/` | 调音台 App 的 Gradle 工程（Kotlin + Compose + Material3，FolkShell UI 框架） |
| `docs/` | 技术设计、开发说明、开发向旧 README 存档 |
| `vX.Y.Z/` | 各版本发布的模块 zip 与 README（同时作为 GitHub Releases 资源上传） |
| `params/` | 各阶段调音参数 XML 快照（调音过程记录） |
| `reference/` | 反编译参考源码、原厂音频配置样本 |
| `archive/`、`audio-lab-test/`、`logs/` | 历史归档、实测现场、构建日志 |
| `CHANGELOG.md` | 模块与 App 的版本变更日志（每轮改动必须升版本号并记录） |

开发、构建与发版流程见 [`docs/开发说明.md`](docs/开发说明.md)；技术设计见 [`docs/技术设计.md`](docs/技术设计.md)。

### 致谢

- 小米平板 6 Pro / 骁龙 8+ / 杜比 DAX 硬件平台
- 魔改移植包作者 做梦书 及 [HyperOS 4 移植包说明](https://www.coolapk.com/feed/74388102)（本项目唯一验证通过的 ROM）
- Magisk / KernelSU / APatch 社区

**本模块仅供个人学习交流使用。**

---

## License / 开源协议

本项目自有代码与模块以 **GNU General Public License v3.0 (GPL-3.0)** 发布，完整条款见 [`LICENSE`](LICENSE)。

This project's own code and module are licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [`LICENSE`](LICENSE) for the full text.

> 说明：该协议仅覆盖本项目自有代码、脚本、调音参数与文档；`reference/`、`archive/`、`audio-lab-test/` 中收录的第三方参考资料（反编译参考源码、原厂配置样本、旧版发布包等）不在此授权范围内，其权利归各自所有者。
>
> Note: the license covers only this project's own code, scripts, tuning parameters and docs. Third-party reference material collected under `reference/`, `archive/` and `audio-lab-test/` (decompiled reference sources, stock config samples, old release packages, etc.) is **not** covered and remains the property of its respective owners.

---

**本项目由 AI 开发，不保证完美的代码质量。**
**This project was developed by AI; perfect code quality is not guaranteed.**
