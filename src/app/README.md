# AudioLab 调音台 App — 工程说明

- 本目录是**完整可构建工程**（v0.9.0 / versionCode 15，applicationId `com.audiolab.tuner`），Gradle 8.10 + AGP 8.7.3 + Kotlin 2.0.21 + JDK 17 + compileSdk 35。v0.9.0 集成双杜比 Bass Boost 通道：主页「音质音效」入口、写入后 Bass Boost 引导提示、内置并自动安装 `assets/dualboost-hook.apk`（Bass Boost Hook v1.0.0）。
- 来源：v0.4.2 源码原在源主机（离线）不可得；v0.5.0 于 HOOMPC2 以「FolkShell 框架源码（`D:\APP\FolkShell\src`）+ 反编译自 v0.4.2 APK 的 tuner 语义」重建并改造 UI。

## 目录

```
src\app\
  settings.gradle.kts / build.gradle.kts / gradle.properties / local.properties / keystore.properties
  keystore\folkshell.jks                       # 签名（与 FolkShell / v0.4.2 同一证书）
  app\build.gradle.kts                         # :app 模块配置（appId / versionCode / signing）
  app\src\main\
    AndroidManifest.xml
    java\com\folkshell\shell\
      MainActivity.kt / FolkApp.kt             # 入口：FolkTheme { TunerShell(settings, background, backgroundStrong) }
      data\AppState.kt, Settings.kt            # 框架：DataStore 设置流（主题/材质/动效/触感）
      theme\*.kt                               # 框架：FolkTheme / tokens / 配色方案 / 壁纸 Backdrop
      util\*.kt                                # 框架：Haptics / ImageUtil / LocaleUtil
      ui\components\*.kt                       # 框架：FolkCard / SettingRow / SwitchRow / SliderRow(+valueRange,summary) / ChipGrid / PageScaffold / BarSurface
      ui\PageTransitions.kt                    # 框架保留（本版未用二级页）
      ui\TunerShell.kt                         # 外壳：顶栏 barSurface + 底栏/悬浮栏/Rail + HorizontalPager 三页
      ui\TunerPages.kt                         # 三页：MainTunePage / AdvancedTunePage / OthersPage + FieldControl
      tuner\DaxTuner.kt                        # Dax / FSpec / FKind / TunerEdits / TuningSnapshot / Root / buildAttrs
      tuner\TunerState.kt                      # 状态与动作：refreshNow / saveAndApply / restoreOriginal / selectGear / applyGear / discardAndReload / Bass Boost 状态与提示
      tuner\DualBoost.kt                       # Bass Boost Hook 自动安装（双签名覆盖）与跳转系统音质音效页
    assets\dualboost-hook.apk                  # 内置 Bass Boost Hook（v1.0.0 / versionCode 8；由 src\hook\build.ps1 构建后复制）
    res\                                       # 图标 / 主题 / strings（app_name=AudioLab 调音台；nav_home/nav_modules/nav_settings=主要调整/高级/其他设置）
  README.md                                    # 本文件
  recovery-fragments.md                        # 旧版轨迹片段（仅供比对，已过时）
```

## 三页结构

| 页 | 内容 |
|---|---|
| 主要调整 | 状态卡（点按重读）· 一键预设（理论优解 v4 / EQ 归零）· 核心参数（EQ 47/141Hz + 6 滑杆 + 虚拟低音/音量均衡/失真保护三开关）· 调音段（6 档 + 同步写入全部外放 tuning） |
| 高级调整 | virtual-bass 12 项 · bass-enhancer 5 项 · regulator 6 项 · 音量与响度 · Profile 层（9 Profile + 10 项） |
| 其他设置 | 保存并生效 / 恢复原厂 / 丢弃未保存的修改并重读 · 说明 · 关于 |

## 构建

```powershell
$env:JAVA_HOME='D:\java\zulu17.58.21-ca-jdk17.0.15-win_x64'
& 'C:\Users\Administrator\.gradle\wrapper\dists\gradle-8.10-bin\6kumu7oldsafui08lakapy4xt\gradle-8.10\bin\gradle.bat' -p D:\APP\audio-lab\src\app assembleRelease
# 产物：src\app\app\build\outputs\apk\release\app-release.apk
```

## 与模块的关系

- 模块 zip 内 `apk/audiolab-tuner.apk` 即本工程 `app-release.apk`（v0.1.7 起为 v0.5.0，sha256 `58026617846a71d0…`）。
- App 通过 `su -c` 调用模块脚本：`/data/adb/modules/audio_lab/apply.sh` / `restore.sh`，读写 `/data/adb/audio-lab/params/dax-default.xml`。
- 设备需在 APatch 管理器授予 `com.audiolab.tuner` 超级用户，否则 su error=13。
- 已编译历史产物：v0.4.2（sha256 `b3a339cde7267e1e…`，存于 v0.1.5/v0.1.6 发布包）。