# Xiaomi Pad 6 Pro Bass Boost · 小米 Pad 6 Pro 低音增强

**Audio Lab — Magisk / KernelSU / APatch module `audio_lab` + built-in tuner app "AudioLab Tuner"**
**Audio Lab — Magisk / KernelSU / APatch 模块 `audio_lab` + 内置调音台 App「AudioLab 调音台」**

Xiaomi Pad 6 Pro (liuqin / 23046RP50C) Dolby DAX speaker tuning: nothing on the system partition is modified — the module bind-mounts an overridden Dolby config `dax-default.xml` to release the low frequencies and punch that the stock "safe template" suppresses at low volume.

面向小米平板 6 Pro（liuqin / 23046RP50C）的杜比 DAX 外放调音：不改分区，用 bind-mount 覆盖杜比配置文件 `dax-default.xml`，把原厂在低音量下被“安全模板”压掉的低频与鼓点释放出来。

> **Jump to / 跳转：** [English](#english) · [简体中文](#简体中文)
>
> **Current version / 当前版本：** Module 模块 `v0.4.0` (versionCode 19) / Tuner App 调音台 `v0.9.0` (versionCode 15) / Bass Boost Hook `v1.0.0` (versionCode 8) — see [Releases / 发行版](https://github.com/Yna-554/xiaomi-pad6pro-bass-boost/releases)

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

1. **Stock config and extra-tuning support exist**: the module's tuning comes from `/data/adb/audio-lab/params/dax-default.xml` (seeded from the ROM), and the dual-Dolby channel relies on DMS reading OEM extra tuning `/data/vendor/dolby/dax-extra.xml` (verified on the ROM below). On other ROMs check `dax-default.xml` at `/vendor/etc/dolby/dax-default.xml` or `/odm/etc/dolby/dax-default.xml` and DMS logs for `Add OEM Device Tuning`.
2. **`dax-default.xml` structure matches**: 90–130 KB, exactly 6 `<tuning>` blocks, contains `speaker_volume_low` (the App merges presets against the seeded params file with this structure).
3. **The four tuning names match**: `speaker_volume_low`, `speaker_volume_high`, `speaker_landscape`, `speaker_portrait` (the app's gear presets write these four).
4. **Dolby service and runtime library paths match**: service `dms-hal-2-0`, runtime library `/data/vendor/dolby/dax_sqlite3.db`.
5. **(Only for low-volume level compensation)** `/vendor/etc/audio_policy_engine_stream_volumes.xml` is 15–30 KB and contains the `SPEAKER` curve in the `music` group.

**If a prerequisite fails, nothing is broken**: the module validates before writing and skips on failure (the app reports "apply failed"); if the app fails to merge parameters, it reports an error instead of writing. The stock Dolby config is never touched, so a failed extra tuning just falls back to stock sound. The Bass Boost option itself additionally requires the Hook enabled in Vector / LSPosed with scopes `com.miui.misound` (whitelisted version `251117`) + `system`; without it the module still works through the legacy flow (system sound-effect selection / property).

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

- **No partition changes**: the stock Dolby config `dax-default.xml` is left untouched; the module writes its tuning as an OEM extra tuning file and restores stock by removing it.
- **Dual-Dolby + Bass Boost channel**: the system "Sound Effects" selector gets an extra **Bass Boost** option (via the bundled Hook module). Stock Dolby stays bit-for-bit original; Bass Boost is the module tuning. Switching between them is a runtime AudioEffect hot-switch: **no service restart, no reboot, no audio gap**.
- **Three sound gears on first screen + "Extreme Bass / 极致低音" collapsible with three legacy heavy presets**:
  - Stock / 原厂: remove the OEM extra tuning, back to factory Dolby
  - Basic Boost / 基础增强: v0.1.8 original flavor (final v6, Dolby bass enhancer off)
  - Balanced / 平衡模式: Basic Boost + Dolby bass enhancer on
  - **Extreme Bass / 极致低音** (collapsible, legacy heavy presets, ordered from lighter to heavier bass):
    - Heavy 1 / 偏重一档 (old Basic Boost): same as Balanced (v6 + bass enhancer on)
    - Heavy 2 / 偏重二档 (old Balanced): EQ 16.5/16/14.5/12.5/8/5.5/3 dB, harm -320,104,120,136 / 54, cal 280, stress 480/480/240/240, enhancer 256 / 220 / 20
    - Heavy 3 / 偏重三档 (old Extreme Bass): EQ 20/19/17/15/11/8/5/3 dB, harm -320,128,144,160 / 72, cal 360, stress 512/512/256/256, enhancer 384 / 250 / 28 (stress is clamped by the module hard ceiling)
- **Write dialog**: while writing/applying/restoring, a modal "正在写入音效，请勿关闭软件" dialog with a spinner is shown and cannot be dismissed. **Applying no longer jumps to the Sound Effects page.**
- **Bass Boost hint after applying**: if the system effect selection is not Bass Boost yet, the app shows a dialog saying "要想让音效生效，你需要进行额外的步骤。点击这里进入音质音效并且将音效选择设置为BassBoost" — "点击这里" is highlighted and tappable (opens system Sound Effects), with a "确定" button at the bottom.
- **Sound Effects entry on the main page**: one tap opens the system Sound Effects page to switch between stock Dolby and Bass Boost.
- **Hook auto-install**: the app carries the Bass Boost Hook APK (`com.audiolab.dualboost`, same debug signature) and installs/updates it automatically via root on launch; the module also ships `apk/dualboost-hook.apk` as a manual fallback.
- **Driver Protection** (red switch):
  - On: **full power at low/medium volume; at high volume the stock limiting parameters are written back** (stock stress / distortion protection / MBDrc)
  - Off: high volume also runs the full tuning (a red risk warning pops up and stays on the card)
  - No matter what, the module has a **hard driver ceiling** that clamps parameters before writing; the Hook's system_server remap (`speaker_volume_low/high → speaker_bb_low/high`) keeps this protection active on the Bass Boost channel.
- **Virtual bass zones** (below the crossover the sound is produced by virtual bass, based on measured roll-off):
  - **Max Lifespan / 最大寿命**: everything below 240 Hz is virtual (the real driver never touches the sub-bass region; safest for the driver)
  - **Balanced / 平衡**: below 180 Hz virtual (default)
  - **Best Bass / 最佳低音**: below 140 Hz virtual (the real driver does more work; fullest bass)
- **Virtual bass switch**: turning it off hands the whole low end back to the real driver — "full power" at low volume, but high volume accelerates driver aging (red warning in the UI).
- **Low-frequency EQ guard**: on = EQ below the crossover is zeroed, improves driver lifespan; off = keep the boost, better bass.
- **Low-volume level compensation (3 options)**: `+6 dB` (default) / `+3 dB` / stock curve (switch to it if minimum volume is too loud).
- **Module + APK + Hook in one**: flashing the module installs/upgrades the built-in tuner (same signature, upgrade in place); the tuner then installs/updates the Hook APK.
- **Safety nets**: parameter structure validation; auto-disable after 3 consecutive boot failures; auto-rollback to stock if `audioserver` is abnormal; `apply/restore` concurrency lock; DAX DB invalidation + headless DMS trigger (no UI launch, no page jump); if the Hook fails or the ROM version is not whitelisted, the app falls back to the original single-Dolby flow automatically.

### Installation

**Requirements**: rooted (Magisk / KernelSU / APatch); running the "guaranteed" ROM above (or self-test passes the 5 prerequisites); **Vector / LSPosed installed and working** for the Bass Boost channel (without it the module still works in the legacy single-Dolby way).

1. Flash `audio-lab-vX.Y.Z.zip` in your root manager (Magisk / KernelSU / APatch).
2. Reboot (or it takes effect right after installation).
3. If the built-in app was not installed automatically: install `apk/audiolab-tuner.apk` from the module package manually, or run `pm install -r /data/adb/modules/audio_lab/apk/audiolab-tuner.apk`.
4. **Grant superuser to `com.audiolab.tuner` in your root manager** (in APatch add it to the "Superuser" list, otherwise the app reports `su: error=13`).
5. **Enable the Hook**: open Vector / LSPosed → Modules → enable **Bass Boost Hook** (`com.audiolab.dualboost`) → check scopes **音质音效 (`com.miui.misound`)** and **系统框架 (`system`)** → reboot (or force-stop MiSound / system UI as prompted). The app installs/updates the Hook APK automatically when it opens; if it is missing, install `apk/dualboost-hook.apk` from the module package manually.
6. Open "AudioLab 调音台" → pick a gear → tap **Apply / 应用并生效**.
7. When the hint dialog appears, tap **点击这里** (or main-page **音质音效**) → set **音效选择** to **Bass Boost**. Switch back to stock Dolby at any time in the same selector — it is a seamless hot-switch with no reboot and no audio gap.

> MIUI / HyperOS may block `adb install` (`INSTALL_FAILED_USER_RESTRICTED`); use `pm install` as root or install manually.

**Restore stock**: choose "原厂" (Stock) in the app → Apply; or switch "音效选择" back to stock Dolby in system Sound Effects (module tuning is then bypassed while the extra tuning file stays harmless); or `sh /data/adb/modules/audio_lab/restore.sh` as root.
**Uninstall**: remove the module in the root manager and reboot (also disable/remove the Hook module in Vector / LSPosed if you no longer need it).

### Usage (three-page tuner)

**Page 1 · Main**
- Three gears at the top + "极致低音" collapsible (three legacy heavy presets) + "应用并生效" (Apply) button
- After applying, if Bass Boost is not selected yet: hint dialog with highlighted **点击这里** (opens Sound Effects) and **确定**
- **音质音效** entry: opens the system Sound Effects page directly
- **Driver Protection** card: protection switch → (red warning when off) → virtual bass switch → virtual bass zone (3 options) → low-frequency EQ guard
- Low-volume level (3 options): `+6 dB` / `+3 dB` / off (stock curve)
- "详细调整" (Advanced details) collapsible: core EQ, virtual bass parameters, loudness compensation and other raw parameters

**Page 2 · Advanced**: all tuning / profile sliders, grouped (usually no need to touch).

**Page 3 · Misc**: parameter hash / mount state, restore stock, log path, troubleshooting notes, Hook status (`com.audiolab.dualboost` + scope hints).

> Tip: Bass Boost vs stock Dolby switches seamlessly; when applying new tuning the DMS database is rebuilt in the background (no page jump, no forced mute). If the app says "请在下方「音质音效」中把音效选择设为 Bass Boost", follow the hint once — after that switching channels is instant.

### How it works (short version)

1. On Xiaomi devices, Dolby DAX reads `/vendor/etc/dolby/dax-default.xml` (and the `odm` copy) as the stock tuning definition; runtime parameters live in `/data/vendor/dolby/dax_sqlite3.db`.
2. **Stock Dolby is never touched.** The module writes an OEM extra tuning file `/data/vendor/dolby/dax-extra.xml` containing four extra tunings: `speaker_landscape → speaker_bb`, `speaker_portrait → speaker_bb_portrait`, `speaker_volume_low → speaker_bb_low`, `speaker_volume_high → speaker_bb_high`. DMS parses them into OEM device tunings mapped to `internal_speaker`.
3. After writing, the module invalidates `dax_sqlite3.db`, restarts `dms-hal-2-0` so DMS rebuilds it from XML, and runs a **headless DMS trigger** (`app_process -Djava.class.path=.../tools/dolby-trigger.jar ... com.audiolab.trigger.TriggerMain`) to make the DMS client register the tunings and select `speaker_bb_low / speaker_bb_high` by current media volume. No MiSound activity is launched, so the app never jumps to the Sound Effects page.
4. **Hook (`com.audiolab.dualboost`)**: in `com.miui.misound` it adds a **Bass Boost** option (`bassboost`) to "音效选择"; selecting it writes `Settings.Global.audio_lab_bassboost=1` and hot-switches the Dolby AudioEffect device via `setParameter(4, port0 + device)` (UUID `ec7178ec-…`). In `system_server`, `AudioEffectCenter.setSelectedTuningDevice` is hooked to remap `speaker_volume_* → speaker_bb_*` on volume/rotation changes, so driver protection and low/high-volume switching keep working on the Bass Boost channel. Switching stock Dolby ↔ Bass Boost is a pure AudioEffect parameter switch: **no service restart, no reboot, no audio dropout**.
5. Optionally the module bind-mounts `audio_policy_engine_stream_volumes.xml` to raise the low-volume level curve (`+6 / +3 dB`).
6. Before writing, `al_guard` clamps in place to the hard limits: EQ (≤150 Hz +20 dB / 150–500 Hz +18 dB / 500 Hz–1 kHz +12 dB / >1 kHz +12 dB), stress ≤432/432/224/224 (high-volume block 384/192), bass boost ≤384, calibration ≤400, virtual bass overall gain ≤80, and the high-volume block forces distortion protection + MBDrc on.
7. **Redundancy**: `audio_lab_bb_ready=0` (e.g. stock mode or invalid extra) makes the Hook skip injecting Bass Boost; if the Hook fails to load or the MiSound version is not whitelisted, the app/scripts fall back to the original flow (control via the system sound-effect selector or property/flag) without breaking stock audio.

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
| "Apply failed" after tapping Apply | Check the last lines of `/data/adb/audio-lab/log/boot.log`; usually parameter validation, extra XML validation or DMS trigger failure |
| App shows "已写入 ✓ · 请在下方「音质音效」中把音效选择设为 Bass Boost" but sound is unchanged | Open Sound Effects (main-page entry or tap "点击这里" in the dialog) and set "音效选择" to **Bass Boost**; verify the Hook is enabled with scopes `com.miui.misound` + `system` in Vector / LSPosed and reboot once after enabling |
| Bass Boost option does not appear in Sound Effects | Check `dumpsys package com.audiolab.dualboost` versionCode ≥ 8, Hook enabled, MiSound version `251117` (the whitelisted build), and `settings get global audio_lab_bb_ready` = `1` |
| "Merge failed: XML missing" | That ROM's tuning/Profile structure differs from the Pad 6 Pro (see compatibility self-test) |
| Want to go fully back to stock | Switch "音效选择" back to stock Dolby; or App → "原厂" → Apply; or `sh /data/adb/modules/audio_lab/restore.sh`; or uninstall the module and reboot |
| About 1 second of silence when applying | Applying writes the extra tuning and rebuilds the DMS database (no page jump) |
| App reports `Cannot run program "su": error=13` | `com.audiolab.tuner` has not been granted superuser in the root manager |

Logs: `/data/adb/audio-lab/log/boot.log`; parameters: `/data/adb/audio-lab/params/`; backups: `/data/adb/audio-lab/params/backup/`.

### Repository layout

| Path | Description |
|---|---|
| `src/module/` | The module itself (scripts, `module.prop`, `defaults/` seed params, `apk/audiolab-tuner.apk`) |
| `src/app/` | Tuner app Gradle project (Kotlin + Compose + Material3, FolkShell UI framework; carries `assets/dualboost-hook.apk`) |
| `src/hook/` | Bass Boost Hook APK project (`com.audiolab.dualboost`, libxposed API 102, `build.ps1`, `debug.jks`, built APK) |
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

1. **原厂配置与 OEM extra 支持存在**：模块调音来自 `/data/adb/audio-lab/params/dax-default.xml`（由 ROM 种子生成），双杜比通道依赖 DMS 读取 OEM extra tuning `/data/vendor/dolby/dax-extra.xml`（已在下方 ROM 实测通过）。其他 ROM 请检查 `dax-default.xml`（`/vendor/etc/dolby/dax-default.xml` 或 `/odm/etc/dolby/dax-default.xml`）以及 DMS 日志里的 `Add OEM Device Tuning`。
2. **`dax-default.xml` 结构一致**：大小 90–130 KB、恰好 6 个 `<tuning>`、包含 `speaker_volume_low`（App 的档位合并按这个结构的种子参数进行）
3. **4 个调音段的名字一致**：`speaker_volume_low`、`speaker_volume_high`、`speaker_landscape`、`speaker_portrait`（App 的档位预设按这 4 个写）
4. **杜比服务与运行时库的位置一致**：服务名 `dms-hal-2-0`、运行时库 `/data/vendor/dolby/dax_sqlite3.db`
5. **（仅小音量电平补偿用到）** `/vendor/etc/audio_policy_engine_stream_volumes.xml` 大小 15–30 KB 且含 `music` 组的 `SPEAKER` 曲线

**不满足时不会破坏系统**：模块会在写入前校验参数，校验不过就跳过（App 会提示“生效失败”）；App 合并参数失败会直接提示而不写入。原厂杜比配置完全不碰，extra 校验失败就退回原厂声音。Bass Boost 选项本身还需要在 Vector / LSPosed 启用 Hook 并勾选 `com.miui.misound`（白名单版本 `251117`）+ `system` 作用域；没有 Hook 时模块仍可走原有流程（系统音效选择 / 属性控制）。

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

- **不改分区**：原厂杜比配置 `dax-default.xml` 完全不碰；模块调音写到 OEM extra tuning 文件，恢复原厂只需清掉它。
- **双杜比 + Bass Boost 通道**：通过内置 Hook 在系统「音质音效」的音效选择中新增 **Bass Boost** 选项。原厂杜比保持原汁原味，Bass Boost 就是模块调音；两者切换是 AudioEffect 运行时热切换：**不重启服务、不需重启、不断音**。
- **三档首屏音效 +「极致低音」折叠（三档旧版偏重音效）**：
  - 原厂：摘掉 OEM extra 调音，回到出厂杜比
  - 基础增强：v0.1.8 原味（定稿 v6，杜比低音增强关）
  - 平衡模式：基础增强 + 开杜比低音增强
  - **极致低音**（折叠区内三档，按低音由弱到强排序）：
    - 偏重 · 一档（旧基础增强）：与平衡模式同款（v6 + 低音增强开）
    - 偏重 · 二档（旧平衡模式）：EQ 16.5/16/14.5/12.5/8/5.5/3 dB，谐波 -320,104,120,136 / 54，校准 280，应力 480/480/240/240，低音增强 256 / 220 Hz / 20
    - 偏重 · 三档（旧极致低音）：EQ 20/19/17/15/11/8/5/3 dB，谐波 -320,128,144,160 / 72，校准 360，应力 512/512/256/256，低音增强 384 / 250 Hz / 28（应力由模块硬上限钳制）
- **写入弹窗**：写入参数 / 应用 / 恢复原厂期间显示不可关闭的「正在写入音效，请勿关闭软件」加载弹窗。**写入时不再自动跳转到音质音效页。**
- **写入后引导提示**：写入完成但系统音效选择还不是 Bass Boost 时，弹出提示「要想让音效生效，你需要进行额外的步骤。点击这里进入音质音效并且将音效选择设置为BassBoost」——「点击这里」染色可点（直接进入系统音质音效页），底部有「确定」按钮。
- **主页「音质音效」入口**：点一下直接进入系统音质音效页，方便在原厂杜比与 Bass Boost 之间对比切换。
- **Hook 自动安装**：App 内置 Bass Boost Hook APK（`com.audiolab.dualboost`，同 debug 签名），启动时经 root 自动安装/更新；模块包内也附带 `apk/dualboost-hook.apk` 供手动兜底。
- **单元保护**（红色开关）：
  - 开：**中低音量满血，大音量档整段写回原厂限幅参数**（原厂应力/失真保护/MBDrc）
  - 关：大音量也跑满档调音（会弹红色风险警告，关掉后卡内常驻警示）
  - 无论怎么关，模块底层还有一道**硬性单元上限**在写入前就地钳制；Hook 的 system_server 侧重映射（`speaker_volume_low/high → speaker_bb_low/high`）保证 Bass Boost 通道下单元保护继续生效。
- **虚拟低音分区**（分频点以下改由虚拟低音发声，按实测下潜划界）：
  - **最大寿命**：240 Hz 以下全虚拟（真单元不碰下潜段，最省单元）
  - **平衡**：180 Hz 以下虚拟（默认）
  - **最佳低音**：140 Hz 以下虚拟（真单元多发声，低频量感最足）
- **虚拟低音开关**：关闭后低频整段交回真单元硬推 —— 小音量下“满血”，但大音量会加速单元老化（界面会红字提示）
- **低频 EQ 收敛**：开 = 低于分频点的 EQ 归零，可改善单元寿命；关 = 保留提升，更好的低音效果
- **小音量电平三档**：`+6 dB`（默认）/ `+3 dB` / 原厂曲线（最低音量嫌大就切它）
- **模块 + 调音台 + Hook 一体**：刷入模块即自动安装/升级内置调音台（签名一致可覆盖安装）；调音台再自动安装/更新 Hook APK
- **防呆与兜底**：参数结构校验；连续 3 次启动失败自动禁用；`audioserver` 异常自动回滚原厂；`apply/restore` 并发锁；DAX 库作废 + 无界面触发 DMS 重建（不拉起界面、不跳页）；Hook 版本不符或加载失败时自动退回原有流程，不影响原厂声音

### 安装

**要求**：已 root（Magisk / KernelSU / APatch）；系统为上面“保证支持”的 ROM（或自测满足 5 条前提）；安装并启用 **Vector / LSPosed**（Bass Boost 通道需要；没有也能走原有单杜比流程）。

1. 在 root 管理器（Magisk / KernelSU / APatch）中刷入 `audio-lab-vX.Y.Z.zip`。
2. 重启（或安装完成后直接生效）。
3. 若内置 App 未自动装上：在管理器里手动安装模块包里的 `apk/audiolab-tuner.apk`，或执行 `pm install -r /data/adb/modules/audio_lab/apk/audiolab-tuner.apk`。
4. **在 root 管理器里把 `com.audiolab.tuner` 设为超级用户**（APatch 需在“超级用户”列表里授权，否则 App 报 `su: error=13`）。
5. **启用 Hook**：打开 Vector / LSPosed → 模块 → 启用 **Bass Boost Hook**（`com.audiolab.dualboost`）→ 勾选作用域 **音质音效（`com.miui.misound`）** 和 **系统框架（`system`）** → 按提示重启（或强制停止音质音效 / 系统界面）。App 启动时会自动安装/更新 Hook APK；若缺失可手动安装模块包里的 `apk/dualboost-hook.apk`。
6. 打开「AudioLab 调音台」→ 选一个档位 → 点 **应用并生效**。
7. 弹出提示时点 **点击这里**（或主页 **音质音效**）→ 把「音效选择」设为 **Bass Boost**。之后随时可在同一个选择器里切回原厂杜比——顺滑热切换，不用重启也不断音。

> MIUI / HyperOS 可能拦截 `adb install`（`INSTALL_FAILED_USER_RESTRICTED`），用 root 身份 `pm install` 或手动点安装即可。

**恢复原厂**：在系统「音质音效」把「音效选择」切回原厂杜比（模块调音被旁路，extra 文件保留无害）；或 App 选「原厂」→ 应用并生效；或 root 下执行 `sh /data/adb/modules/audio_lab/restore.sh`。
**卸载**：root 管理器里移除模块并重启（不再需要时记得在 Vector / LSPosed 里停用或卸载 Hook 模块）。

### 使用说明（三页调音台）

**第一页 · 主要调整**
- 顶部三档音效 +「极致低音」折叠（旧版三档偏重音效）+ 「应用并生效」按钮
- 写入完成后若还没选 Bass Boost：弹出提示框，高亮 **点击这里**（进入音质音效）与底部 **确定**
- **音质音效**入口：直接跳到系统音质音效设置页
- **单元保护**卡：保护开关 →（关闭时红字警告）→ 虚拟低音开关 → 虚拟低音分区三档 → 低频 EQ 收敛
- 小音量电平三档：`+6 dB` / `+3 dB` / 关闭（原厂曲线）
- 「详细调整」折叠区：核心 EQ、虚拟低频各项、响度补偿等原始参数

**第二页 · 高级调整**：全部 tuning / profile 参数滑杆，按分组展开（平时不用动）。

**第三页 · 其他设置**：参数哈希/挂载状态、恢复原厂、日志路径、出问题时的兜底说明、Hook 状态（`com.audiolab.dualboost` 与作用域提示）。

> 提示：原厂杜比与 Bass Boost 之间切换不断音；重新应用调音时会在后台重建 DMS 数据库（不跳转界面、不强制静音）。App 提示“请在下方「音质音效」中把音效选择设为 Bass Boost”时按提示切一次即可，之后切换通道是即时的。

### 工作原理（简版）

1. 杜比 DAX 在小米设备上读取 `/vendor/etc/dolby/dax-default.xml`（及 `odm` 同名文件）作为原厂调音定义；运行时参数存在 `/data/vendor/dolby/dax_sqlite3.db`。
2. **原厂杜比完全不动。** 模块把调音写成 OEM extra tuning 文件 `/data/vendor/dolby/dax-extra.xml`，包含四个额外 tuning：`speaker_landscape → speaker_bb`、`speaker_portrait → speaker_bb_portrait`、`speaker_volume_low → speaker_bb_low`、`speaker_volume_high → speaker_bb_high`。DMS 自动把它们解析成映射到 `internal_speaker` 的 OEM 设备调音。
3. 写入后作废 `dax_sqlite3.db` → 重启 `dms-hal-2-0` 让 DMS 从 XML 重建 → 用**无界面 DMS 触发工具**（`app_process -Djava.class.path=.../tools/dolby-trigger.jar ... com.audiolab.trigger.TriggerMain`）让 DMS 客户端注册调音并按当前媒体音量下发 `speaker_bb_low / speaker_bb_high`。全程不拉起音质音效界面，所以 App 写入时不会自动跳页。
4. **Hook（`com.audiolab.dualboost`）**：在 `com.miui.misound` 的音效选择里新增 **Bass Boost** 选项（value `bassboost`）；选中时写 `Settings.Global.audio_lab_bassboost=1`，并通过 Dolby AudioEffect 的 `setParameter(4, port0 + device)`（UUID `ec7178ec-…`）热切换设备。`system_server` 侧 hook `AudioEffectCenter.setSelectedTuningDevice`，在音量/旋转变化时把 `speaker_volume_*` 重映射为 `speaker_bb_*`，保证 Bass Boost 通道下单元保护和大小音量档继续生效。原厂杜比 ↔ Bass Boost 切换只是 AudioEffect 参数切换：**不重启服务、不需重启、不断音**。
5. 可选：同时挂 `audio_policy_engine_stream_volumes.xml`，抬高小音量段的电平曲线（`+6 / +3 dB`）。
6. 写入前 `al_guard` 按硬上限就地钳制：EQ（≤150 Hz +20 dB / 150–500 Hz +18 dB / 500 Hz–1 kHz +12 dB / >1 kHz +12 dB）、应力 ≤432/432/224/224（大音量档 384/192）、低音增强 ≤384、校准 ≤400、虚拟低音总增益 ≤80，且大音量档强制失真保护 + MBDrc 开。
7. **冗余**：`audio_lab_bb_ready=0`（如原厂模式或 extra 无效）时 Hook 不注入 Bass Boost；Hook 加载失败或音质音效版本不在白名单时，App / 脚本自动退回原有流程（用系统音效选择或原属性/开关控制），不影响原厂音频。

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
| 应用后显示“生效失败” | 看 `/data/adb/audio-lab/log/boot.log` 最后几十行；多为参数校验、extra XML 校验或 DMS 触发失败 |
| App 显示“已写入 ✓ · 请在下方「音质音效」中把音效选择设为 Bass Boost”但听感没变 | 进入音质音效（主页入口或提示框里的「点击这里」），把「音效选择」设为 **Bass Boost**；确认 Vector / LSPosed 里 Hook 已启用且勾选了 `com.miui.misound` 与 `system` 作用域，启用后重启过一次 |
| 音质音效里没有出现 Bass Boost 选项 | 检查 `dumpsys package com.audiolab.dualboost` 的 versionCode ≥ 8、Hook 已启用、音质音效版本为白名单 `251117`、`settings get global audio_lab_bb_ready` 是否为 `1` |
| 提示“合并失败：XML 丢失” | 该 ROM 的 tuning/Profile 结构与平板 6 Pro 不一致（见兼容性自测） |
| 想要彻底回原厂 | 在音质音效里把「音效选择」切回原厂杜比；或 App 选「原厂」→ 应用并生效；或 `sh /data/adb/modules/audio_lab/restore.sh`；或直接卸载模块重启 |
| 应用时静音约 1 秒 | 正常现象（写入 extra 并重建 DMS 数据库，不跳转界面） |
| App 报 `Cannot run program "su": error=13` | root 管理器里没把 `com.audiolab.tuner` 设为超级用户 |

日志：`/data/adb/audio-lab/log/boot.log`；参数：`/data/adb/audio-lab/params/`；备份：`/data/adb/audio-lab/params/backup/`。

### 仓库结构

| 路径 | 说明 |
|---|---|
| `src/module/` | 模块本体（脚本、`module.prop`、`defaults/` 种子参数、`apk/audiolab-tuner.apk`） |
| `src/app/` | 调音台 App 的 Gradle 工程（Kotlin + Compose + Material3，FolkShell UI 框架；内置 `assets/dualboost-hook.apk`） |
| `src/hook/` | Bass Boost Hook APK 工程（`com.audiolab.dualboost`，libxposed API 102，含 `build.ps1`、`debug.jks` 与构建产物） |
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
