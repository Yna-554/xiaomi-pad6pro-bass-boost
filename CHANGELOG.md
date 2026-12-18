# 变更日志

## 2026-12-18（3） v0.4.0（versionCode 19，App v0.9.0 / versionCode 15，Bass Boost Hook v1.0.0 / versionCode 8）—— 双杜比（Bass Boost）方案转正 + 调音台集成

- **双杜比架构转正**：原厂杜比继续使用未被修改的 `/vendor/etc/dolby/dax-default.xml`；模块调音写入 OEM extra tuning `/data/vendor/dolby/dax-extra.xml`（`speaker_bb` / `speaker_bb_portrait` / `speaker_bb_high` / `speaker_bb_low`，由 `device_tunings` 映射到 `internal_speaker`），不再 bind-mount 覆盖原厂 `dax-default.xml`
- **模块脚本（`src/module/`）**：
  - `common.sh`：新增 `AL_EXTRA`、`al_validate_extra`、`al_sync_extra`、`al_trigger_dms`；无界面触发用 `app_process -Djava.class.path=$MODDIR/tools/dolby-trigger.jar /system/bin com.audiolab.trigger.TriggerMain <none|auto> <timeout>`（Android 17 必须用 `-Djava.class.path`，类名为 `TriggerMain`）
  - `apply.sh`：校验/钳制 → 同步 extra → `audio_lab_bb_ready=1` → 电平补偿 → `al_restart_audio` → 作废 DAX DB → 按 `audio_lab_bassboost`（1=auto，否则 none）重启 `dms-hal-2-0` → `al_trigger_dms` 最多重试 3 次 → 等待库稳定 → 终检输出 `applied mounts=0 extra=ok sv=… db=ok`；**移除 `am start com.miui.misound/...`、`input keyevent 4`、`am force-stop`，写入不再自动跳转音质音效页**
  - `restore.sh`：摘挂载、删除 extra、归零 `audio_lab_bassboost` / `audio_lab_bb_ready`、作废 DB、重启 DMS + `al_trigger_dms none` 重试、终检 `restored mounts=0 db=ok`
  - `post-fs-data.sh`：stock 分支清除 extra；不再挂载 `dax-default`；同步 extra；电平补偿；作废 DB
  - `service.sh`：开机置 `audio_lab_bb_ready=1/0`；ready 时延迟 3 秒执行 `al_trigger_dms auto/none`；保留 audioserver 健康检查与 `install-apk.sh`
  - `uninstall.sh`：额外清理 `/data/vendor/dolby/dax-extra.xml` 与 `audio_lab_bassboost` / `audio_lab_bb_ready`
  - 新增 `tools/dolby-trigger/TriggerMain.java` 与 `tools/dolby-trigger.jar`（2864 B，实机验证 `trigger db=ok dev=speaker_bb_low rc=0`）
- **Bass Boost Hook（`src/hook/`，`com.audiolab.dualboost`）**：libxposed API 102 模块，`HookEntry.java` 在 `com.miui.misound` 音效选择中注入 Bass Boost 选项（选中写 `Settings.Global.audio_lab_bassboost=1`，AudioEffect `setParameter(4, port0+device)` 热切设备）；`system_server` hook `AudioEffectCenter.setSelectedTuningDevice` 将 `speaker_volume_*` 重映射为 `speaker_bb_*`；依赖 `audio_lab_bb_ready==1`，失败或版本不符自动不注入/退回原逻辑。`build.ps1` 修复 `resources.arsc` 被压缩导致 Android 11+ 安装失败的问题（`NoCompression` + zipalign 4 字节对齐），签名沿用 `debug.jks`（SHA-256 `cf33dff5…9130b`）
- **调音台 App v0.9.0（`src/app/`，versionCode 15）**：
  - 新增 `tuner/DualBoost.kt`：启动时自动检测并安装/更新内置 `assets/dualboost-hook.apk`（版本 <8 时经 `/data/local/tmp/audio-lab-dualboost-hook.apk` 执行 `pm install -r -t` 并校验）；`openSoundEffect()` 打开 `com.miui.misound/.HeadsetSettingsActivity`
  - `DaxTuner.kt`：新增 `Root.writeRootBytes`、`Dax.currentDolbyDevice()`、`Dax.bassBoostEffective()`
  - `TunerState.kt`：新增 `hookStatus` / `bbActive` / `bbReady` / `showBassBoostHint`；`saveAndApply()` 与 `chooseSvMode()` 成功且 `!Dax.bassBoostEffective()` 时弹引导提示；写入状态改为双杜比语义
  - `TunerPages.kt` / `TunerShell.kt`：主页新增「音质音效」入口；新增写入后提示弹窗「要想让音效生效，你需要进行额外的步骤。点击这里进入音质音效并且将音效选择设置为BassBoost」——「点击这里」染色加粗可点击（跳转系统音质音效并关闭弹窗），底部「确定」按钮；其他设置页新增 Hook 状态与作用域说明；版本号 v0.9.0
- **打包与发布**：模块包内置 `apk/audiolab-tuner.apk`（v0.9.0）与 `apk/dualboost-hook.apk`（v1.0.0 兜底）；清理 `tools/build-tmp`；README 双语更新（特性 / 安装 Hook 作用域 / 使用说明 / 工作原理 / 排错 / 仓库结构 / 版本行）；重打包 `v0.4.0/audio-lab-v0.4.0.zip` 并发布 GitHub Release `v0.4.0`，删除测试预发布 `v0.9.0-test`

## 2026-12-18（2）— 双杜比方案实机可行性验证完成，重写设计文档（文档改动，版本不变）

- 推翻 2026-12-18（1）的「apply.sh/restore.sh 双镜像切换（重启 DMS/audioserver、数秒断音）」方案，改为实测验证的原生双通道热切换方案：
  - OEM 额外调音文件 `/data/vendor/dolby/dax-extra.xml`（与 dax-default.xml 同格式，`format_version` 3.3.0），额外 `<tuning>`+`<device_id>` 自动入库为 `device_tunings(custom_name='oem', port='internal_speaker')`，不改原厂 XML、不需 bind mount
  - AudioEffect（type `ec7178ec-…` / impl `9d4921da-…`，session 0）`setParameter(4, int32 port + device_id UTF-8)` = `DapEffectContext::setSelectedTuningDevice` 运行时热切换 tuning 设备：实测 port 0=internal_speaker，logcat `Complete setting port[internal_speaker] use tuning device[speaker_bb_test]` + `onDapParamUpdate()`，零服务重启、零断音
  - 反编译 MiSound 251117 确认 hook 点：`t.h` 的 `effect_selection` DropDownPreference（字段 f9307B）、`V0()`/`I0(Object)`/`D0()`，切换底层用 `c.C0128a`（DolbyAudioEffect，param 5 原始命令）
  - 反编译 miui-services.jar 确认 system_server `DolbyEffectController` 会在音量跨阈值/旋转/设备变化时调用 `AudioEffectCenter.setSelectedTuningDevice(port, deviceId)` 选 `speaker_volume_low/high` 等，需在 system_server 侧 hook 该汇聚点做 `speaker_volume_* → speaker_bb_*` 重映射，保证 Bass Boost 下单元保护继续生效
  - 冗余：hook 纯增量，版本白名单（MiSound 251117）+ 结构校验 + 紧急开关；hook/extra XML 任一失败均退回原厂杜比且不影响 v0.3.6 原逻辑
- 设备实测后已清理：删除测试 dax-extra.xml、重建干净 dax 数据库、恢复音量与模块挂载状态
- 重写 `docs/sound-effect-hook-design.md` 为验证结果 + 实施方案 + 验收用例 + 待实施清单

## 2026-12-18（1）— 系统「音质音效」双模式（Bass Boost）方案设计（文档改动，版本不变）

- 新增 `docs/sound-effect-hook-design.md`：规划在系统 音质音效 → 音效选择 中注入「Bass Boost」项（原厂杜比 ↔ 模块调音切换，复用 apply.sh / restore.sh，不改现有脚本）
- 明确冗余与自动回退：LSPosed 未启用 / `com.miui.misound` 版本不在白名单 / 结构校验失败 / 初始化异常 → 零注入、自动退回 v0.3.6 原有逻辑；切换脚本失败如实提示
- 待设备连接 PC 后先拉取 `com.miui.misound` 反编译确认注入点与版本闸门，再实施

## 2026-12-17（4） v0.3.6（versionCode 18，App v0.8.5 不变）—— 修复热生效偶发无效（写入成功但声音不变，重启后再应用才生效）

- 现象：应用音效后 App 显示成功、挂载/XML 哈希一致，但听感不变；重启后再次应用才生效
- 根因（设备 `boot.log` 实录）：`18:38:07` 那次 apply 中 DMS 重启后 15 秒内未重建 `dax_sqlite3.db`（`等待 dax db 重建超时`），旧逻辑仍继续重启 audioserver 并输出 `applied mounts=2 sv=0 db=timeout` → 表面成功，实际 DAX 运行时库是旧参数/缺失；全部历史日志中该类超时出现过 2 次（18:18:36、18:38:07），属偶发
- `common.sh`：
  - 新增 `al_wait_dax_stable`：库出现后再等大小连续两次一致（间隔 1s）+ 1s 落盘，避免 audioserver 读到写了一半的库
  - `al_restart_audio` 改为校验 pid 变化：`setprop ctl.restart audioserver` 后逐秒查 `pidof audioserver`，8 秒内未变化则 `kill -9` 旧进程兜底，并记录新旧 pid
- `apply.sh`：DMS 重建库失败最多重试 3 次（每次重新作废库并重启 DMS）；库重建成功才 `db=ok`；若 3 次均超时则如实返回 `failed: 挂载已写入但 DAX 库重建超时（热生效未完成，请再点一次应用，仍无效请重启）`（exit 4），不再假成功
- `restore.sh`：同一套重试 + 稳定等待 + pid 校验，库重建失败时同样如实报 failed
- 顺带修复：l_wait_dax_db/l_wait_dax_stable 内部变量与调用方状态变量 db 重名，导致终检误判 db 非 ok（实测后修正）
- 模块 `v0.3.5`→`v0.3.6`（versionCode 17→18）；App/APK、种子、调音参数零变更；重打包 `v0.3.6/audio-lab-v0.3.6.zip`，README / v0.3.6/README 版本行同步
## 2026-12-17（3） v0.3.5（App v0.8.5，versionCode 17 / 14）—— 首屏三档 +「极致低音」折叠收纳旧版偏重三档 + 写入音效加载弹窗

- 用户反馈现版本音效「差一些」，要求把之前偏重的三档音效加回，并单开「极致低音」折叠、按低音从弱到强排序
- 首屏「音效档位」只保留三档：原厂 / 基础增强（v0.1.8 原味，低音增强关）/ 平衡模式（基础增强 + 杜比低音增强开）
- 新增「极致低音」折叠卡（默认收起，可展开/收起），收纳 v0.3.3 时代三档偏重音效（低音由弱到强）：
  - 偏重 · 一档（旧基础增强）= 平衡模式同款（v6 EQ 150/150/130/110/60/45，谐波 -320,88,104,120 / 44，cal 240，应力 432/432/224/224，boost 192 / 200 / 16，低音增强开）
  - 偏重 · 二档（旧平衡模式）= EQ 165/160/145/125/80/55/30，谐波 -320,104,120,136 / 54，cal 280，应力 480/480/240/240（模块钳到 432/432/224/224），boost 256 / 220 / 20，低音增强开
  - 偏重 · 三档（旧极致低音）= EQ 200/190/170/150/110/80/50/30，谐波 -320,128,144,160 / 72，cal 360，应力 512/512/256/256（模块钳到 432/432/224/224），boost 384 / 250 / 28，低音增强开
- 新增模态加载弹窗：写入参数 / 恢复原厂 / 切换小音量电平时显示「正在写入音效，请勿关闭软件」+ 转圈进度，期间不可关闭
- 代码：`TunerState.kt`（GEARS / GEAR_TUNES 扩为 6 档，新增 `applying` 状态）；`TunerPages.kt`（首屏三档 + 折叠卡 + 文案）；`TunerShell.kt`（AlertDialog 弹窗）
- 版本：App v0.8.4→v0.8.5（versionCode 13→14），模块 v0.3.4→v0.3.5（versionCode 16→17）；顺带修复 `module.prop` 中 v0.3.1 起描述文本错位到 `LATESTARTSERVICE=true` 行尾的问题，描述合并回 `description` 单行
- 模块脚本、种子 defaults/dax-default.xml、stream_volumes 零变更；重打包 `v0.3.5/audio-lab-v0.3.5.zip`，README / src/app/README / v0.3.5/README / logs/build-v0.3.5.log 同步
## 2026-12-17（2）— 开源协议定为 GPL-3.0 + README 末尾加 AI 开发声明（文档改动，版本不变）

- 新增根目录 `LICENSE`（GNU General Public License v3.0 官方全文，674 行）
- `README.md` 末尾新增「License / 开源协议」段落（English + 中文）：自有代码与模块采用 GPL-3.0；`reference/` / `archive/` / `audio-lab-test/` 内第三方参考资料不在授权范围
- README 最末加声明：**本项目由 AI 开发，不保证完美的代码质量。**（附英文）
- `v0.3.4/README.md` 同步
## 2026-12-17（1）— 仓库托管到 GitHub：README 双语化 + 全历史版本发布（文档/发布改动，版本不变）

- 公开仓库：https://github.com/Yna-554/xiaomi-pad6pro-bass-boost（Xiaomi Pad 6 Pro Bass Boost · 小米 Pad6Pro 低音增强）
- 根 `README.md` 重写为双语（English + 简体中文），四档音效 / 参数速查 / 兼容性表全部同步到 v0.3.4（App v0.8.4）现状
- 全部工程文件首次提交到 git；`vX.Y.Z/` 中 13 个历史模块 zip（v0.1.0 ~ v0.3.4）逐一创建 GitHub Release（标题双语，最新 v0.3.4 标为 Latest）
- 仓库文案双语：仓库描述、Release 标题与说明均为 English / 中文
## 2026-12-16（11） v0.3.4（App v0.8.4，versionCode 16 / 13）—— 首屏四档重定义：低音不再「偏重」
- 用户反馈「目前的低音有点偏重了」：把四档按新口径重排
  - 基础增强 = v0.1.8 原味（定稿 v6，ass-enhancer-enable 关，EQ 150/150/130/110/60/45）
  - 平衡模式 = 基础增强 + 开杜比低音增强（ass-enhancer-enable=true）
  - 极致低音 = 平衡模式 + EQ 再拉一档（165/160/145/125/80/55/30）
- 三档的 harmgains -320,88,104,120 / overall 44、cal 240、stress 432/432/224/224、boost 192 / cutoff 200 / width 16 统一回 v6 值（旧档位 2/3 的更高谐波/应力/增强幅度已撤下）
- TunerState.kt：GearTune 增加 assOn，gearProfileEdits(vbOn, bassOn) 按档位写 ass-enhancer-enable
- 模块脚本与种子 defaults/dax-default.xml（seed 5）未变；重打包 zip，README / README(app) 版本行与四档参数表同步
## 2026-12-16（10）— 文档：GitHub 版 README + ROM 兼容性调查（文档改动，版本不变）

### 改动
- `README.md` 重写为面向 GitHub 的模块介绍：开头显著位置加入免责声明（「仅用于提升音频效果，因模块/操作不当或其他原因导致单元损坏等问题作者概不负责」）、支持 ROM 表、5 条硬性兼容前提与自检命令、特性、安装/恢复/卸载、三页使用说明、工作原理、四档与三分区参数速查、排错表。
- 原开发向 README 存档为 `docs/开发说明.md`（构建/发版流程等未丢）。
- 模块与 App 代码、参数、zip：**零变更**（仍为模块 v0.3.3 / App v0.8.3）。

### 兼容性调查结论（静态分析，未实机验证旧版）
- 模块/App 对 ROM 有 5 条硬依赖：① `/vendor/etc/dolby/dax-default.xml` 与 `/odm/...` 两份都存在（apply 终检要求 2/2）；② XML 90–130 KB、恰好 6 个 `<tuning>`、含 `speaker_volume_low`（`al_validate`）；③ 4 个 tuning 名 `speaker_volume_low/high/landscape/portrait`（App `GEAR_TUNINGS`）；④ 服务 `dms-hal-2-0` + 库 `/data/vendor/dolby/dax_sqlite3.db`；⑤ 电平补偿需 stream_volumes 15–30 KB 且含 music/SPEAKER（`al_validate_sv`）。
- 不满足时安全失败：校验不过不挂载；App 合并失败提示「合并失败：XML 丢失」，不会写坏。
- 已查酷安移植包（feed/74388102）：其底包为 6 Pro OS3.0.7.0，杜比调音仅 6 Max 内置、6 Pro 不予内置 → 6 Pro 移植包沿用 6 Pro 自身原厂杜比配置。推论：官方 HyperOS 3（澎湃 3）高概率同构可用；HyperOS 2/1、MIUI Pad 14 及其他机型必须按自检命令确认（手机通常缺 landscape/portrait 两段、tuning 数不为 6）。
- 潜在可放宽点（未改）：终检要求 2/2 会把「只有一份 dax 文件」的 ROM 误判失败；DMS 服务名硬编码；`al_validate` 大小/6 tuning 为 6 Pro 专属值。
## 2026-12-16（9）— 新增「虚拟低音」开关（App v0.8.3 / 模块 v0.3.3）

### 需求
用户要一个能彻底关掉虚拟低音的开关：关掉后低频整段交回真单元硬推，小音量下能得到“满血”低频；但大音量下可能加速单元老化，需要提示。

### App v0.8.3（versionCode 12）
- 「单元保护」卡内、分区之上新增 `虚拟低音` 开关（默认开）：
  - 开：低频由谐波合成，真单元不硬推下潜段（与之前听感一致）
  - 关：不写 `virtual-bass-src/mix-freqs`、不清低频 EQ、9 个 Profile speaker 端点 `virtual-bass-process-enable=0` —— 低频整段交回真单元
- 关闭时卡内常驻红色提示：`关闭则可在小音量下获得满血低频效果，但大音量下可能会加速单元老化，请酌情使用。`
- 关闭后分区三档与低频 EQ 收敛自动隐藏（此时二者无意义），重开即恢复显示与原值。
- 状态从 `parseProfile(xml, 0, "speaker")["virtual-bass-process-enable"]` 反推，仍不加状态文件。
- 新增 `vbOn` / `chooseVbEnabled()`；`gearProfileEdits(vbOn)` 改为按开关写 1/0；`selectGear()` 在 `vbOn=false` 时跳过 `applyZoneInto()`。
- 大音量档：保护开时仍写原厂限幅（原厂本身 VB 基本关闭、overall 0），所以大音量不会因关 VB 而失控；风险集中在保护关闭 + 大音量这一组合。

### 模块 v0.3.3（versionCode 15）
- 仅替换内置 APK（v0.8.3）；`defaults/`、shell、seed.version=5 全不动。
- 模块包 10,736,366 B，sha256 `58df733a94ee32f052f132b00bae4af0061a71d5a367b7f400731757dc963eab`
- 内置 APK sha256 `effe11014d2ea6b99d58bf8595edf9c0a6256eab214fd68dc294f99b8d1001ff`

### 验证
- `aapt2 dump badging`：versionCode 12 / versionName 0.8.3
- 编译一次通过
## 2026-12-16（8）— UI 归并：虚拟低音分区并入单元保护（App v0.8.2 / 模块 v0.3.2）

### App v0.8.2（versionCode 11）
- 「虚拟低音分区」不再是独立分区，整块并入首屏「单元保护」卡：保护开关 → （关闭时警告行）→ 分区三档 → 低频 EQ 收敛开关，一张卡讲完“单元怎么活”。
- 三档改名，按用户听感语汇：`最大寿命`（240 Hz 以下全虚拟）/ `平衡`（180 Hz，默认）/ `最佳低音`（140 Hz 以下虚拟，真单元多发声）。副文案相应改为「真单元不碰下潜段 / 与实测 120 Hz 已明显变小对齐 / 低频量感最足」，不再堆参数。
- 低频 EQ 收敛文案改为用户指定口径：`开启：可改善单元寿命` / `关闭：更好的低音效果`。
- 首屏因此少一张卡、少一段标题，纵向更短；「详细调整」位置不变。
- 参数逻辑零变更：`VB_ZONES` 仅改显示名（240/180/140 与对应 src/mix/harmgains/overall 全部不变），种子仍为 v5。

### 模块 v0.3.2（versionCode 14）
- 仅替换内置 APK（v0.8.2）；`defaults/`、shell 脚本、seed.version=5 全部不动。
- 模块包 10,735,779 B，sha256 `ee0255e00e52ef5e00e7a38709f897ec3b696aac524449bf85bb20fe0043bab8`。

### 验证
- `aapt2 dump badging`：versionCode 11 / versionName 0.8.2。
- 编译期无警告；ProtectionCard 新引入 VB_ZONES 已在同文件导入，无新增依赖。
## 2026-12-16（7）— 虚拟低音分区（App v0.8.1 / 模块 v0.3.1）

### 依据（用户实测低音压力测试）
80 Hz 基本不可闻、120 Hz 明显变小 → 真实单元在 140 Hz 以下基本没有输出能力，此前在小音量段堆 +20 dB EQ 只是白推冲程、加热音圈，还会触发保护把鼓点压回去（这也是「鼓点单薄/打底」的一个根因）。结论：分频点以下全部交给虚拟低音（谐波合成），真实单元只负责它能做出来的频段。

### App v0.8.1（versionCode 10）
- 首屏新增「虚拟低音分区」卡，三档分频点：保守 240 Hz / 平衡 180 Hz / 激进 140 Hz（默认 180）。
  - 基频提取 `virtual-bass-src-freqs = 30, 分频点`
  - 谐波混回 `virtual-bass-mix-freqs = 分频点, 3×分频点`
  - 两段谐波起始 `virtual-bass-mix-frequency = 分频点, 2×分频点`
  - 谐波增益 `harmgains` / 总增益 `overall-gain` 随分频点加深：240 → -320,128,144,160 / 72；180 → -320,112,128,144 / 60；140 → -320,96,112,128 / 48
- 新增「低频 EQ 收敛」开关（默认开）：低于分频点的 EQ 段归零，避免空推冲程（听感由虚拟低音补）；关掉则保留原 EQ 提升（冲程/发热上升）。
- `selectGear()` 在写档位后叠加分区参数（保护关时大音量档同样叠加）；分区/收敛状态从 `speaker_volume_low` 的 `virtual-bass-src-freqs` 与 47 Hz band 反推，无需额外状态文件。
- 新增 `chooseVbZone()` / `chooseEqGuard()`（后者因与属性 setter 同名触发 JVM 签名冲突，已改名前缀与其他选择类方法一致）。

### 模块 v0.3.1（versionCode 13）
- 种子升 v5（`params/params-v9-zone180.xml`，102,798 B，md5 `fbcf3a2a4e58080b3e4e38f12b7a63de`）：三个低音量 tuning（`speaker_landscape` / `speaker_portrait` / `speaker_volume_low`）写入平衡档 180 Hz 分区 + 47/141 Hz EQ 归零，大音量档保持原厂限幅参数不变。
- 模块脚本零变更；已用 `al_guard` 同规则离线扫描新种子：**violations=0**（不触发任何钳制、不改哈希）。

### 验证
- 新种子在 Linux 云主机用 `al_guard` 的 awk 规则逐行扫描：EQ/应力/boost/cal/虚拟低音增益全部在硬上限内，0 处越界。
- APK `com.audiolab.tuner` versionCode 10 / versionName 0.8.1（aapt2 校验）。
- 兼容：`al_validate` 尺寸 102,798 B 落在 90–130 KB 窗口内；XML 结构解析通过。
## 2026-12-16（6）— 单元保护 + 小音量电平三档（App v0.8.0 / 模块 v0.3.0）

### App v0.8.0（versionCode 9）
- 首屏新增「单元保护」红色开关：开 = 大音量档写回原厂限幅参数（原厂 20 段 EQ + regulator/dist/mbdrc 全开 + 应力 240,240,96,96 + boost 192/cutoff 200/width 16 + cal 0），中低音量三段仍满档；关 = 大音量档也写满档调音，弹出警告「关闭单元保护后大音量可能会导致单元更快的老化甚至损坏风险！」。
- 保护状态从 `speaker_volume_high` 的 `regulator-enable` 反推持久化；切换后自动重写档位并 `apply.sh` 热生效。
- 首屏新增「小音量电平」三档（std +6dB / low +3dB / off 原厂），写 `params/sv.mode` 后立即重挂生效。
- `selectGear()` 增加高音量档写入分支（保护开→原厂、关→满档）；`TunerState` 新增 `protectionOn` / `svMode` / `setProtection()` / `chooseSvMode()`；`Dax` 新增 `readSvMode()` / `writeSvMode()` / `boolOf()`。

### 模块 v0.3.0（versionCode 12）
- `common.sh` 新增 `al_guard()`：挂载前就地钳制 `params/dax-default.xml`（EQ ≤150Hz +20dB、150~500Hz +18dB、500Hz~1kHz +12dB、>1kHz +12dB；应力 ≤432/224，大音量档 ≤384/192；boost ≤384、cutoff ≤250、width ≤28、cal ≤400、v-b overall ≤80；大音量档强制 dist+mbdrc=true）。未越界则完全不动文件；越界前留 `params/backup/dax-default.pre-guard.xml`。
- `common.sh` 新增 `al_sv_mode()` / `al_sv_prepare()`：按 `params/sv.mode`（std/low/off）选模板，`off` 时删文件使 apply 阶段摘挂载。
- 新增 `defaults/stream_volumes-low.xml`（+3dB，md5 67048981…）与 `defaults/stream_volumes-stock.xml`（原厂曲线），`defaults/stream_volumes.xml`（+6dB）与 v0.2.0 逐字节一致（md5 a7dec7d3…）。
- `apply.sh` / `post-fs-data.sh` 接入 `al_guard` + `al_sv_prepare`；`post-fs-data.sh` 移除旧的内联 SV 播种（避免开机把用户所选档位覆盖回默认）。
- 种子升 **v4**：`defaults/dax-default.xml` = `params/params-v8-protect.xml`（102,819 B，md5 cd142703…）＝ v7 的大音量档改回原厂限幅参数，旧参数自动备份。
- 修 `al_guard` 变量遮蔽 bug（`al_validate` 会改全局 `f`，导致 `mv` 自己搬自己、钳制不落盘）；修扫描阶段输出污染数字解析。

### 调研与验证
- 硬件：Pad 6 Pro 官方「四颗超线性扬声器」，对照 6S Pro 六单元推断为左右各一组（中低频+高音）四单元，小口径大后腔、下潜有限，低频靠虚拟低音。
- 原厂 `speaker_volume_low` 与 `high` 的 20 段 EQ 逐字节相同，且 234~1031 Hz 大幅负增益、11.25k/13.875k +7.6dB —— 保护应以「保留电平触发限幅 + 卡死低频正增益」实现。
- 云主机实测：`sh -n` 全通过；纯净种子 0 改动；越界样本 10 处全部钳回；极致档 EQ 零误伤、仅应力被钳；`sv.mode` 三档 + 缺省回落全部正确。

## 调音参数（params）

### 2026-12-16（5）— 鼓点/小音量最终定稿 v6：n2（EQ 提档 + 关 MBDrc/regulator）+ 小音量电平补偿 +6dB
- **听测结论汇总**（平板 a7928bef，试听期间电平未拉大）：
  - h 系列（`h1~h6`）：h1（关 low3 bass-mbdrc）鼓点增强中等、h2（关 low3 regulator）中低音量有提升、h3（speaker 端点 volmax-boost→96）小幅提升、h4（volume-leveler on）提升不大、h5（bass-enhancer on）低频质感更好但鼓点一般、h6（volume-modeler-calibration 240→512）中低频提升。
  - k 系列（组合）：k1（h1+h2）不糊、虚拟低音突出但鼓点不够；k2/k3/k4 凡带 bass-enhancer（h5）均变糊 → **判定 bass-enhancer 弃用**（原厂配置下开启会把中低频糊成一片）。
  - m 系列（h1+h2+h6 组合）：cal 512 与 1024 差异不大。
  - n 系列（低音量分支 EQ 再提档）：`n1`（EQ 47/141:100→150、234:90→130、328:80→110、469:40→60、656:30→45）低频更好；**`n2`（n1 + 关 MBDrc + 关 regulator）综合体验最好**；n3（再叠 cal 512）/n4（EQ 拉到 180/180/160/140/80/60）发糊。
  - 小音量电平补偿（`lift.sh`，覆盖 `/vendor/etc/audio_policy_engine_stream_volumes.xml` 与 `/odm/etc/...` 的 music 组 SPEAKER 曲线）：+6/+12/+18 dB 三档；+12 与 n2 叠加过响；**综合最优 = n2 + +6 dB**（用户原话「22加6最好」）。
- **机制结论**：lift 实验证明低音量低频薄弱的主因之一是等响度/输出电平——抬电平低频会跟着出来，但属于整体变响而非低音局部改变；局部提升只能动 low3 的 band_optimizer EQ（n1/n2）；bass-enhancer 会破坏分离度；MBDrc 与 regulator 是压制低音量鼓点瞬态的主要限制器。
- **定稿参数（v6）**：
  - `params/params-v6-best.xml` = `gears/n2-eqplus-mb-reg.xml`（102,762 B，基于 g5-max：low3 `bass-mbdrc-enable=false`、`regulator-enable=false`、EQ 47/141=150、234=130、328=110、469=60、656=45，其余同 g5-max；high 分支不动）。
  - `params/stream_volumes-lift06.xml` = `gears/stream-vol-06.xml`（20,901 B，仅 music-SPEAKER；index≤33 段 +6 dB，33..99 线性降到 0，index≥100 原厂不变，单调钳制且不超过 100 索引电平）。
- 全部挡位与生成脚本已归档：`audio-lab-test/gears/`（g/h/k/m/n 系列 + stream-vol-06/12/18 + `switch.sh` 序号式切换 + `lift.sh` 电平补偿开关），`audio-lab-test/build-gears*.py`、`build-lift.py`。

### 2026-12-16（4）— 试听梯度挡位 g0~g5（遍历试听用，不改模块/App）
- 用户听测 v5「对比原厂好很多」；按「做几个挡位逐个尝试」需求，以 v5 为基线生成 6 个梯度挡位（`audio-lab-test/gears/`，生成脚本 `build-gears.py`），同一时间只改「小音量三分支的鼓点段 EQ + regulator-stress」，大音量分支全程不动：
  - `g0-stock`：原厂对照（stock，102,950 B）
  - `g1-modeler`：原厂 + 仅开 volume-modeler 响度补偿（其他全原厂，用于隔离变量）
  - `g2-light`：低音量 EQ 4.0/4.0/3.0/2.0/1.0/0 dB · stress 288,288,112,112
  - `g3-mid`：= v5 现役（6.0/6.0/5.0/4.0/2.0/1.0 dB · stress 336,336,160,160）← 当前生效
  - `g4-strong`：8.0/8.0/7.0/6.0/3.0/2.0 dB · stress 384,384,192,192
  - `g5-max`：10.0/10.0/9.0/8.0/4.0/3.0 dB · stress 432,432,224,224
- 设备端部署：`/data/adb/audio-lab/gears/` 存放 6 个挡位 + `switch.sh`（`su -c "sh /data/adb/audio-lab/gears/switch.sh"` 列挡位并标星当前；`… switch.sh N` 切换并调用 apply.sh 热生效）。
- **重要实测（修正对 apply 流程的认识）**：`dax_sqlite3.db` 不是 DMS 重启即重建，而是在**有音频播放、DMS 真正下发参数时**才从 XML 重建（暂停状态重启 DMS/audioserver 后 30s 仍未建库；dispatch play 后 ~3s 出现）。`switch.sh` 仅在检测到库已重建时再补一次 audioserver 重启，否则提示「开始播放时自动重建」。暂停/播放状态切换验证：g3 重建库 volume_modeler 18/18、low stress 336/dist 0、high 保持 280/dist 1。
- 提醒：试听挡位期间不要用调音台 App 点「保存并生效」（会整文件覆盖 params）。

### 2026-12-16（3）— v5 小音量低频重做（params-v5-lowvol.xml，调音版本 v4 → v5）
- **背景**：鼓点单薄排查排除模块版本（v0.1.2≈v0.1.4）、参数文件（v4/v3/af04/原厂均复现）、volume-leveler（speaker 端点全关）后，关键实测：`speaker_volume_low` 与 `speaker_volume_high` 在原厂与 v4 中均**逐字节相同**（仅 device_id 名属性不同）——「照搬高音量调音」是空操作，小/大音量听感差异来自响度感知与小音量无补偿，不是调音参数差异。故 v5 重做方向：让小音量分支获得等效「大音量听感」。
- **改动 3 处**（生成脚本 `src/tools-extra/build-v5.py`，基于设备现役 v4 内容）：
  1. 9 处 profile `volume-modeler-enable` false→true（杜比自带响度补偿，音量越低补低频越多——「照搬高音量听感」的正确实现）；
  2. `speaker_volume_low` / `speaker_portrait` / `speaker_landscape` 三分支：band_optimizer 47/141/234/328/469/656 = 60/60/50/40/20/10（0.1dB，鼓身/敲击段 141–328Hz 加重）、`regulator-stress-amount` → 336,336,160,160、`regulator-speaker-dist-enable` → false（小音量分支放宽保护=解锁限制）；
  3. `speaker_volume_high` 保持 v4 不动（大音量好听且寿命考虑保持保护强度）。
- **产物**：`params/params-v5-lowvol.xml`（102,732 B，sha256 前16 `0108962ca0766243`）；已推送平板（a7928bef）bind-mount 生效并核验：挂载哈希一致、dax_sqlite3.db 17:56:21 重建、profiles volume_modeler 18/18 启用、low stress=336,336,160,160 dist=0、high 保持 280,280,128,128 dist=1。
- 本轮为调音参数版本升级（v4→v5），模块 / App 版本暂不升；听测定稿后随 v0.1.8 打包升版。

## 工程 / 仓库

### 2026-12-16（2）— 源主机项目文件全量迁入 HOOMPC2 `D:\APP\audio-lab`（仓库归档，模块/App 行为零变更）
- 从源主机（DESKTOP-PF7VCDR，`...\2026-12-15\new-chat`）全量迁移工程文件，经 FileBatchUpload 打包传输（`source-migration-audio-lab.zip` 52.9 MB / 140 文件，sha256 `405D06B2F8833E6E…`，附 MANIFEST 清单），解包合入仓库，无同名冲突：
  - `reference/10s-audio-config/`、`reference/pad-audio-config/`：米 10S 与平板 6 Pro 的整套原厂音频配置拉取（audio_effects / audio_policy / acdb 等，哈曼移植对照素材）；
  - `archive/module-src-v0.1.4/`、`archive/app-src-old/`：v0.1.4 时代模块源码与旧 App 源码（含 keystore，不含 build 产物）；
  - `archive/samples/`：历史参数快照（params-current/now/v2/v4/optimal）与 5 份 dax_sqlite3.db 样本；`archive/screenshots/`：调音台界面演进截图 6 张；`archive/docs/`：迁移前的 README 与 CHANGELOG 快照；
  - `audio-lab-test/`：鼓点回退实测现场（testB/testC 参数、旧版 v0.1.4/v0.1.5 模块解包、replace-to-v014.sh 替换脚本）；
  - `src/tools-extra/`：源主机 tools 下全部脚本（diff-tunings / dump-dax / dump-vb / make-optimal / make-v2 / verify-optimal / selftest 等 12 个）；gradle-8.10.2 发行包（288 MB）视为构建工具非工程文件，未迁移；
  - 历史发布包归位版本目录：`v0.1.0/audio-lab-v0.1.0.zip`、`v0.1.4/audio-lab-v0.1.4-with-apk.zip`（v0.1.5 与仓库已有同哈希副本，已去重）。
- FolkShell 源码 + lp_d.aar 与 `D:\APP\FolkShell` 逐文件哈希比对 41/41 完全一致，无需覆盖。
- 仓库现有 248 文件 / 98.7 MB（不含构建缓存）。本次无功能改动，不升模块 / App 版本号。

### 2026-12-16 — 工程文件归拢到 HOOMPC2 `D:\APP\audio-lab`（仓库化准备，模块/App 行为零变更）
- 新增仓库根 `README.md`（目录结构、构建命令、发版流程、仓库说明）与 `.gitignore`（排除 Gradle 缓存 / `build/` / 本机 `local.properties` 等）。
- 新增 `reference/audio-lab-v0.4.2-decompiled-tuner-src/`（jadx 反编译的 v0.4.2 tuner 内核 + MainActivity 参考源码，仅作语义对照，不参与构建）。
- 所有工程文件（模块源码、App 工程、参数快照、构建日志、发布 zip、参考源码）现均位于 `D:\APP\audio-lab`；本机未安装 git，待安装后 `git init` 首次提交；暂不创建 GitHub 远端。
- 本次无功能改动，不升模块 / App 版本号。

## AudioLab 调音台 App


### v0.7.0 (2026-12-16) — 首屏四档音效（原厂 / 基础增强 / 平衡模式 / 极致低音）+ 应用按钮，详细调整折叠
- **听测发现**：以 v0.1.8 定稿 v6 为基底、开启杜比自带低音增强（Profile 层 `bass-enhancer-enable=true`）效果奇佳（此前 k 系列「开低音增强就糊」的结论是在旧调音底座上得出的，作废）。
- 第 1 页「主要调整」首屏只保留 **四个档位 + 「应用并生效」按钮 + 一行状态**：
  - **原厂**（0 档）：不写参数，点应用走 `restore.sh`，摘掉 DAX 与 stream_volumes 全部挂载，重启保持原厂；
  - **基础增强**（1 档）：= v6（v0.1.8 音效）+ 低音增强开。EQ 47/141=150、234=130、328=110、469=60、656=45；`bass-enhancer-boost` 192 / `cutoff` 200Hz / `width` 16；谐波 -320,88,104,120、总增益 44、cal 240；stress 432,432,224,224、dist/regulator/mbdrc 关；
  - **平衡模式**（2 档）：EQ 47/141=165/160、234=145、328=125、469=80、656=55、844=30；低音增强 boost 256 / cutoff 220 / width 20；谐波 -320,104,120,136、总增益 54、cal 280；stress 480,480,240,240；
  - **极致低音**（3 档）：EQ 47/141=200/190、234=170、328=150、469=110、656=80、844=50、1031=30；低音增强 boost 384 / cutoff 250 / width 28；谐波 -320,128,144,160、总增益 72、cal 360；stress 512,512,256,256（量程上限）。
  - 1~3 档统一：只写低音量三段（`speaker_volume_low/landscape/portrait`，**高音量档保持原厂保护不动**）+ 9 个 Profile 的 speaker 端点（虚拟低音开、`bass-enhancer-enable=true`、音量均衡关）。每档显式写全 EQ 20 段与全部差异字段，档位间来回切换不会残留上一档参数。+6 dB 电平补偿仍由模块 `stream_volumes.xml` 负责。
- **详细调整折叠**：原核心参数（EQ 47/141、虚拟低频滑杆、开关、失真保护）、调音段选择、指引全部收进首屏底部「详细调整」折叠卡（默认收起，AnimatedVisibility 展开）；折叠区新增「杜比低音增强（bass-enhancer，作用于全部 Profile）」开关。
- 第 2 页「高级」保持不变；第 3 页「其他设置」不变（关于文案更新为 v0.7.0）。
- 逻辑改进：`saveAndApply()` 改为写入**所有有改动的 tuning**（不再依赖「同步写入」开关），避免档位切换只写一半；`selectGear/applyGear` 取代 `loadPresetV6/loadPreset/zeroEq`，新增 `gearSel / gearApplied` 状态（当前生效档位在标题后缀「· 当前生效」）。
- versionCode 7→8 / versionName 0.6.0→0.7.0，签名证书 `d6466e31…` 不变可覆盖安装；APK sha256 `fb2b54827a3ddd26a3251cd9c03e50257bf97edcfd37fba658da1fcef1cc8684`（10,971,872 B）。

### v0.6.0 (2026-12-16) — 两版音效一键预设：模块 v0.1.8 音效（定稿 v6） / 理论最佳（理论优解 v4）
- 第 1 页「一键预设（两版音效）」改为两张卡：
  - **模块 v0.1.8 音效（定稿 v6 · 推荐）** `loadPresetV6()`：只写低音量三档（low/landscape/portrait），高音量档保持原厂不动；EQ 47/141=150、234=130、328=110、469=60、656=45（0.1dB，其余 14 段归零）；`bass-mbdrc-enable=false`、`regulator-enable=false`、stress 432,432,224,224、dist=false；虚拟低频与 cal 240 沿用定稿；9 Profile：virtual-bass 开 / bass-enhancer 关 / volume-leveler 关。对应模块 v0.1.8 `defaults/dax-default.xml`（n2-eqplus-mb-reg）+ 模块自带 stream_volumes +6dB。
  - **理论最佳（理论优解 v4）**：保留原 v4 预设与「EQ 归零」（4 个外放档同步写入，EQ 47/141/234=50/30/10、stress 280/128、dist 1、cal 240）。
- 新增可编辑参数：`bass-mbdrc-enable`（BOOL「低音动态压缩 MBDrc」）加入 `Dax.SPECS` 与第 2 页「扬声器保护 regulator」分组（此前不在参数表，App 看不见也改不了）。
- 「关于」文案更新为 v0.6.0 / 配套模块 v0.1.8+。versionCode 7 / versionName 0.6.0，签名证书不变可直接覆盖安装。
- 构建与验证见 `logs/build-v0.1.9.log`、`v0.1.9/README.md`；APK sha256 `732b02262dd4110032703475c1350af89f6e8dd6611512bc51012c5f3b70cb00`。

### v0.5.0 (2026-12-16) — UI 重构：FolkShell 框架为主体，三页式调音台（主要 / 高级 / 其他）
- 源主机离线后仅存的反编译 APK（v0.4.2 / versionCode 5，jadx 反编译 tuner 包语义），本轮在 HOOMPC2 重建完整可构建 Kotlin 工程 `src\app\`：框架层取自 `D:\APP\FolkShell\src`（theme / data / util / ui.components），tuner 内核重写为 `tuner/DaxTuner.kt` + `tuner/TunerState.kt`，UI 为 `ui/TunerShell.kt` + `ui/TunerPages.kt`。
- **直接把 FolkShell UI 框架作为主体**：顶栏（barSurface 毛玻璃 / 渐变模糊）、底栏（BOTTOM / FLOATING）与平板横屏 Rail 侧栏、HorizontalPager 三页左右滑动 + 弹簧切页、主题与壁纸透射全部沿用框架本体；移除框架自带 FolkShell 页面 / ShellApp，入口 `MainActivity` 改为 `TunerShell(settings, background, backgroundStrong)`。
- **三页结构**：
  - 第 1 页「主要调整」：状态卡（点按重读、挂载/参数双哈希）、一键预设（理论优解 v4 / EQ 归零）、核心参数（EQ 47/141 Hz + 6 条核心滑杆 + 虚拟低音总开关 / 音量均衡 / 失真保护）、调音段（6 档 ChipGrid + 同步写入全部外放 tuning）。日常调音只动这一页。
  - 第 2 页「高级调整」：virtual-bass（12 项）/ bass-enhancer（5 项）/ regulator（6 项）/ 音量与响度 分组全部参数 + Profile 层（9 个 Profile 切换 + 10 项参数）；每项按 FSpec 渲染（BOOL→开关行，SCALAR/LIST/ATTRS→按子项展开滑杆，量程/提示/缺席项「本 Profile 无此参数」与原版一致）。
  - 第 3 页「其他设置」：操作卡（保存并生效（约 1 秒静音）/ 恢复原厂（跨重启生效，可再次保存恢复调音）/ 丢弃未保存的修改并重读 + 状态行）、说明、关于。
- 框架 `SliderRow` 增加 `valueRange`（量程，缺省 0..1f）与可选 `summary` 提示；核心与高级滑杆均按 `FSpec.range` 真实量程工作。
- 行为修正：①「载入理论优解 v4」先清空全部未保存改动（含任意手调字段与 Profile 改动）再写入 v4，避免残留污染；②「保存并生效」成功后清空改动缓存，界面以重读后的文件为准；③ 状态文案严格按 apply.sh / restore.sh 终检输出（`已生效 ✓ · applied…` / `生效失败 ✗ · failed…` / `已恢复原厂 ✓（重启保持原厂，原调音已备份）· restored…` / `回滚不完整 ✗ …`）。
- 版本：versionCode 6 / versionName 0.5.0，`applicationId=com.audiolab.tuner`，`keystore/folkshell.jks` 签名（证书 SHA-256 `d6466e31…` 与 v0.4.2 一致，可直接覆盖安装）。构建：Gradle 8.10 + AGP 8.7.3 + Kotlin 2.0.21 + JDK 17（见 `logs\build-v0.1.7.log`）。

### v0.4.2 (2026-12-15) — 预设彻底清 EQ 残留（鼓点回退修复）
- 「载入理论优解 v4」现在会把 20 段 EQ 全部显式写值：47/141/234Hz = +5.0/+3.0/+1.0dB，其余 17 段一律归零。此前预设只写 47/141/234 三段、不清 328Hz 以上，手调极端值验证后残留的脏 EQ（如 landscape 328Hz +15dB）在载入预设后继续污染音色——这就是「虚拟低音有了但鼓点又不行了」的根因。
- 虚拟低频谐波合成加强（补贝斯，不走 EQ 硬拉）：harmgains 2/3/4 次谐波 64/80/96 → 88/104/120，overall-gain 32 → 44。EQ 保持小台阶不加码，避免中频糊掉鼓点。
- 预设按钮状态文案同步为 v4。

### v0.4.1 (2026-12-15) — 生效状态如实汇报
- 「保存并生效」不再无条件显示「已生效 ✓」：按 apply.sh 的真实输出解析（`applied mounts=N db=ok` / `failed: 原因`），失败显示「生效失败 ✗」并带原因（参数校验未通过/摘挂载残留/并发锁冲突等）。
- 「恢复原厂」同理：只有 restore.sh 真正返回 `restored` 才显示成功；摘挂载残留时显示「回滚不完整 ✗」。
- 配合模块 v0.1.3 的终检输出，UI 状态与设备实际生效状态一一对应。

### v0.4.0 (2026-12-15) — UI 精简重构 + 「理论优解」一键预设
- **UI 精简**：全部参数从平铺改为「核心参数 + 折叠高级参数」结构——
  - 常驻：状态一行卡、一键预设、核心参数（EQ 47/141Hz + 谐波 2/3 次增益 + 虚拟低频总增益 + 低频点位混入上下限 + 小音量响度补偿 + 三个关键开关：虚拟低音/音量均衡/失真保护）；
  - 折叠：完整 virtual-bass / bass-enhancer / regulator / Profile 层全部参数（默认收起）；
  - Profile 核心开关改为作用于全部 9 个 Profile（不再逐个切换）。
- **修复滑杆量程**：SliderRow 原缺省 0..1 导致所有滑杆顶格显示（截图中「谐波 2 次增益显示 1」即此 bug）；现按 FSpec.range 显示真实量程。
- **「理论优解」一键预设**（新增 tools/make-optimal.py 同源参数）：
  - 基线 = v2 实听有效值（EQ 47/141/234 = +5.0/+3.0/+1.0 dB、harmgains -320,64,80,96、subgains -24,-96,-120、overall 32、blend -8）；
  - 低频点位：基频提取 35~160Hz、谐波混入 100~400Hz（扬声器高效区）、混入点 120/320Hz；
  - 痛点①小音量鼓点被削：volume-modeler-calibration 160→240 + volume-leveler 关闭（9 Profile 全关）；
  - 痛点②真放低频（对标米10s降保护）：regulator-stress-amount 240,240,96,96→280,280,128,128，**保留失真保护**（安全边界）。
- 部署：v0.4.0 已装机；`params-optimal.xml` 已推送到设备并 apply 生效（挂载哈希=参数哈希 `ae00608b1b2732b9` ✓）。

### v0.3.0 (2026-12-15) — 虚拟低频详细调参 + Profile 层 + 修复恢复原厂
- **修复「恢复原厂」按钮无效**（双根因）：
  1. 旧版 restore 后 UI 仍读参数文件（里面还是 v2 调音值），滑杆与状态看起来"没变"——现改为 restore 后读取挂载已摘除的 `/vendor` 原厂文件显示原厂值；
  2. **重启后 post-fs-data 会自动重新挂载 v2 参数**，导致"恢复原厂"完全不持久——模块 v0.1.2 新增 stock 标记（见下）。
  另新增：restore 前自动备份当前调音到 `dax-default.xml.bak-<时间>`。
- **虚拟低频详细设置（可设点位）**：`virtual-bass-src-freqs`（基频提取范围 frequency_low/high）、`virtual-bass-mix-freqs`（谐波混入范围）、`virtual-bass-mix-frequency`（混入频率点）、`virtual-bass-hybgains` 6 路、`subgains` 3 路、`blend/overall/rolloff/slope-gain`、`virtual-bass-mode`、`compressor-tuning`。
- **扬声器保护（对标米10s"降保护"）**：`regulator-enable` / `regulator-speaker-dist-enable`（失真保护开关）/ `regulator-stress-amount` 4 路应力限额（原厂 240,240,96,96）/ `regulator-overdrive` / `regulator-distortion-slope` / `regulator-timbre-preservation`。
- **Profile 层编辑**（Dynamic/Movie/Music… 9 个 profile 独立切换）：`virtual-bass-process-enable`、`bass-enhancer-enable`、`volume-leveler-enable/amount`（小音量被削的嫌疑通路）、`volmax-boost`、`hearing-protection-enable`、`ieq-*`、`calibration-boost`、`virtualizer-enable`。
- **音量依赖低频**：新增「小音量响度补偿」`volume-modeler-calibration` 滑杆；tuning 选择器标注 DAX 按音量切档逻辑（低音量→speaker_volume_low），配合「同步写入全部外放 tuning」可统一或分档调。
- UI 调参架构重写：字段用 FSpec 描述（SCALAR/LIST/ATTRS/BOOL），同一套解析/写回引擎覆盖 tuning 段与 profile 段。

### v0.2.0 (2026-12-15) — 可视化调音首版
- 基于 FolkShell UI 框架（Compose + Material3）新建工程 `audio-lab-app`，applicationId `com.audiolab.tuner`，FolkShell 签名（folkshell.jks）。
- 功能：
  - 读取设备 `/data/adb/audio-lab/params/dax-default.xml`，解析 6 个 tuning 段并可视化编辑；
  - 20 段 `band_optimizer` 均衡滑杆（0.1 dB 精度）、`virtual-bass-harmgains` 4 路谐波增益、`volume-leveler-amount`、`volmax-boost`、`bass-enhancer-boost`、`bass-enhancer-enable`；
  - 「保存并生效」写回参数文件后调用模块 `apply.sh` 热生效（约 1 秒静音）；「恢复原厂」调用 `restore.sh` 回滚；「丢弃修改并重读」；
  - 状态区实时显示挂载哈希 vs 参数哈希，用于确认生效链路；
  - 「极端测试预设」一键把低频拉到 +15 dB 等极端值，便于确认 DAX 是否真的读取该 tuning。
- 安装备注：MIUI/HyperOS 限制 `adb install`（INSTALL_FAILED_USER_RESTRICTED），改用 `su -c pm install` 成功；root 授权需在 APatch 管理器把 `com.audiolab.tuner` 设为超级用户（漏授权时 App 报 `Cannot run program "su": error=13`）。
- 部署验证：已安装到 liuqin（a7928bef），读取 102952 字节参数文件成功，挂载哈希与参数哈希一致（`3c51672696b648a9`），slider 正确显示 v1 调音值（47Hz +3.0dB / 141Hz +2.4dB / 234Hz -4.8dB）。

## audio-lab 模块


### v0.2.0 (2026-12-16) — 调音 v7 默认种子（v6 + 杜比低音增强开）+ 内置调音台 v0.7.0（四档音效）
- 默认种子 `defaults/dax-default.xml` 升级为 `params/params-v7-gear-basic.xml`（102,753 B，md5 `872773ee0d729f3963e7d2cae31a4836`）：= v6 基础上仅把 9 个 Profile 的 `speaker` 端点 `<bass-enhancer-enable>` false→true（其余 18 个 headphone/other 端点仍 false，其余字节与 v6 完全一致）= App 的「基础增强」档。
- `defaults/seed.version` 2→3：已有设备升级模块后首次开机自动备份旧参数到 `params/backup/` 并覆盖为新种子（post-fs-data 现有逻辑）。
- `module.prop` version v0.2.0 / versionCode 11，description 追加 v0.2.0 说明。
- 内置 APK 替换为调音台 v0.7.0（versionCode 8，md5 `0950c53650593ecb2e9f9528cccefccf`，sha256 `fb2b5482…f1cc8684`）；脚本（apply/common/post-fs-data/restore/service/install-apk/customize/uninstall）与 v0.1.9 逐字节一致。
- 发布包 `v0.2.0\audio-lab-v0.2.0.zip`（10,718,256 B）sha256 `3fc2116530c432458823182fe918eb9d99a85705e4adbc671b86775e96f22999`，zip 与 `src\module` 逐文件哈希 15/15 一致。

### v0.1.9 (2026-12-16) — 内置调音台升级 v0.6.0（两版音效一键预设）
- 替换 `apk/audiolab-tuner.apk` 为 AudioLab 调音台 v0.6.0（versionCode 7，10,971,872 B，sha256 `732b02262dd4110032703475c1350af89f6e8dd6611512bc51012c5f3b70cb00`；旧 v0.5.0 `58026617846a71d0…`）。
- 模块脚本、defaults 种子（dax-default.xml = v6、stream_volumes.xml = +6dB、seed.version 2）与 v0.1.8 逐字节一致；仅 `apk/audiolab-tuner.apk` 与 `module.prop` 变化（version v0.1.9 / versionCode 10）。
- App v0.6.0 变更详见上方「AudioLab 调音台 App」；发布包 `v0.1.9\audio-lab-v0.1.9.zip` sha256 `d42dabe9af8adb7f8570dc5d4e0d88549314e7ff484176f4305d22caef1c6634`（10,715,999 B）。

### v0.1.8 (2026-12-16) — 调音定稿 v6 + 小音量电平补偿（stream_volumes 挂载）+ seed v2
- **调音定稿 v6**（详见「调音参数 2026-12-16（5）」）：`defaults/dax-default.xml` 换为 `n2-eqplus-mb-reg.xml`（low3 关 bass-mbdrc / regulator + EQ 47/141=150、234=130、328=110、469=60、656=45；high 分支保持原厂）；`defaults/seed.version` 1→2。
- **新增小音量电平补偿（可选挂载）**：`defaults/stream_volumes.xml`（= stream-vol-06，music-SPEAKER index≤33 段 +6 dB，33..99 线性降到 0，index≥100 原厂不变；单调钳制、不超过 100 索引电平）。
  - `common.sh`：新增 `AL_SV_TARGETS`（`/vendor/etc/audio_policy_engine_stream_volumes.xml` + `/odm/etc/...`）、`al_validate_sv`（大小 15–30 KB、volumeGroups/music/SPEAKER/point≥100、尖括号配对）、`al_mount_sv`；`al_umount_all` 同时摘除 DAX 与 SV 两组挂载。
  - `post-fs-data.sh`：播种/升级 `params/stream_volumes.xml`（旧文件备份到 `params/backup/`）；校验通过才挂，失败只跳过电平补偿、不影响 DAX 参数。
  - `apply.sh`：`params/stream_volumes.xml` 存在且合法则挂载 SV 两份；否则摘除可能残留的旧 SV 挂载；终检要求 DAX 2/2 且 SV 2/2 哈希一致，输出 `applied mounts=2 sv=2 db=ok`（保持 `applied` 前缀兼容 App 解析）。
  - `restore.sh`：终检同时统计 DAX + SV 四份挂载是否全部摘净。
  - 兼容性：无 `params/stream_volumes.xml` 时行为等同 v0.1.7。
- 内嵌调音台 APK 仍为 v0.5.0（未改 App 代码）。
- 发布包：`v0.1.8/audio-lab-v0.1.8.zip`。
- 设备端部署（DESKTOP-PF7VCDR → 平板 a7928bef）：模块脚本就地升级至 v0.1.8，params 置为 v6 + stream_volumes（+6 dB），`apply.sh` 输出 `applied mounts=2 sv=2`。

### v0.1.7 (2026-12-16) — 内置调音台升级 v0.5.0（三页式 UI）
- 替换 `apk/audiolab-tuner.apk` 为 AudioLab 调音台 v0.5.0（versionCode 6，10,971,872 B，sha256 `58026617846a71d0a701568321b4b0df6fe4faf21945a4da7d4481784cd50f50`；旧 v0.4.2 `b3a339cde7267e1e…`）；模块脚本、defaults 种子与调音参数零改动（其余 18 个条目与 v0.1.6 逐字节一致）。
- `module.prop` version v0.1.7 / versionCode 8，description 追加 v0.1.6 / v0.1.7 记录。
- 刷入或开机时由 `customize.sh` / `service.sh` 的幂等安装器（`state/apk.md5` 变化即重装）自动覆盖安装新 APK。
- App v0.5.0 变更详见上方「AudioLab 调音台 App」；发布包 `v0.1.7\audio-lab-v0.1.7.zip` sha256 `82e0d73b9245f7fd21e879ac8fff9ddbbbe8e3f955ea8fc2e3cbccea0d621a7c`（10,709,029 B）。

### v0.1.6 (2026-12-15) — 迁移与恢复整理（功能与 v0.1.5 完全一致）
- 项目迁移至 HOOMPC2 并按 D:\APP 约定归档（src / 版本目录 / logs / docs / CHANGELOG）。
- 模块行为与 v0.1.5 逐条目哈希一致：仅 module.prop 版本号 v0.1.6 / versionCode 7，内嵌 APK 仍为 AudioLab v0.4.2。
- 新增 `params/`：params-optimal.xml（v3-optimal 逐字节还原基线，sha256 `ae00608b1b2732b9…` 核验通过）、params-testB-relax-limiter.xml、params-testC-leveler-off.xml、rollback-test-plan.md、limits-diagnostic.md —— 鼓点回退测试三件套。
- 新增 `docs/技术设计.md`、`tools/`（4 个恢复脚本）、`src/app/`（部分恢复，缺口清单见其 README）。

### v0.1.5 (2026-12-15) — 调音 v4 + 种子升级机制（鼓点回退修复）
- 默认种子升级为调音 v4（sha256 5b5af6839aad989c）：以 v3-optimal（用户实听「鼓点非常好」基线）为底，仅加强虚拟低频谐波合成（harmgains 2/3/4 次谐波 64/80/96 → 88/104/120、overall-gain 32 → 44）补贝斯；EQ 47/141/234Hz 小台阶保持，328Hz 以上全零。
- **鼓点回退根因**：此前设备现役配置（params-now）在 4 个 speaker tuning 的 328Hz 以上留有极端值验证残留 EQ（speaker_landscape 328/469Hz 高达 +15.0dB、speaker_volume_high 469~4688Hz 最深 -19.2dB、speaker_portrait 左右不对称乱值）。虚拟低频层参数与 v3-optimal 完全一致（故「虚拟低音有了」），但残留 EQ 把中频抬糊/掏坑，鼓点冲击被吞（故「鼓点又不行了」）。v4 已全部清零。
- **种子升级机制**：post-fs-data 新增 seed.version 对比——模块更新时自动备份旧参数到 params/backup/dax-default.v<旧版本>.<时间戳>.xml 再替换种子，杜绝旧版残留 EQ 污染新调音；首次安装照旧播种。
- 内置 AudioLab 调音台 v0.4.2（「载入理论优解 v4」显式写全 20 段 EQ，清残留）。

### v0.1.4 (2026-12-15) — 模块 APK 一体化（刷入即装 App）
- **内置 AudioLab 调音台 APK**（v0.4.1，`apk/audiolab-tuner.apk`）：刷入模块后自动安装，无需单独 sideload。
- 新增 `install-apk.sh`（幂等安装器）：已装且 md5 与内置 APK 一致则跳过；拷到 `/data/local/tmp` 后 `pm install -r -d`（绕开 MIUI 对 shell 直装的 USER_RESTRICTED 拦截）；结果写 `state/apk.md5` 标记与日志。
- 两条安装通道：`customize.sh` 刷入时立即装（best-effort，pm 不可用静默跳过）；`service.sh` 每次开机兜底重试（等待 pm 就绪最多 30 秒）。安装失败只记日志，不影响挂载与开机。
- **默认种子升级**：`defaults/dax-default.xml` 由 v1 调音（`3c516726…`）换成现役调音（`af04025e…`，102,880 B）——全新安装/重置后直接得到当前实听满意的参数，不用再手动载入。
- 打包为标准 Magisk/APatch zip（META-INF 最小安装器），APatch `apd module install` / 管理器本地安装均可。

### v0.1.3 (2026-12-15) — 修复「偶尔不生效 / 无法回退」
排查 App 调参时灵时不灵、恢复原厂无效，定位三个叠加根因并修复：
1. **连点两次 apply 的竞态（时灵时不灵主因）**：boot.log 实录 19:03:02 与 19:03:04 连续两次 apply，第二次 `mv dax_sqlite3.db` 扑空（库正被 DMS 重建中）→ 重启 DMS 杀掉重建进程 → 库内容不可预期。现加 mkdir 原子并发锁（20 秒过期防死锁），且 apply/restore 重启 DMS 后**等待 dax_sqlite3.db 重建完成**（最多 15 秒）才返回。
2. **umount EBUSY 静默失败（无法回退主因）**：摘挂载时文件被占用（如播放中）umount 失败，旧版把错误静默丢弃且继续 mount → 叠挂多层，「恢复原厂」永远差一层。现 umount 失败自动 `umount -l` 懒卸载兜底；摘不掉就**拒绝叠挂**并如实报错。
3. **终检缺失**：apply/restore 结束前核对挂载数与哈希（apply 要求 mounts=2 且挂载哈希=参数哈希；restore 要求 mounts=0），输出机器可读结果（`applied mounts=N db=ok` / `restored mounts=0 db=ok` / `failed: 原因`）供 App 如实显示，不再「永远显示已生效」。

### v0.1.2 (2026-12-15) — stock 标记：恢复原厂跨重启生效
- **修复「恢复原厂」重启后失效**：post-fs-data 每次开机都会挂载参数文件，导致 App 里恢复原厂后一重启又变回调音版。现 `restore.sh` 置 `state/stock` 标记，`post-fs-data.sh` 见到标记跳过挂载；`apply.sh`（App「保存并生效」）时删除标记恢复正常挂载。
- 效果语义：恢复原厂 = 摘挂载 + 重建 DAX 库 + **重启后保持原厂**；再次保存生效 = 退出原厂模式。

### v0.1.1 (2026-12-15) — 关键修复：改 XML 无效的根因
排查「调到极端值也几乎没变化」发现两个叠加的根因，均已修复：
1. **SELinux 标签错误**：bind-mount 源文件在 /data/adb 下是 `adb_data_file`，DMS HAL（`hal_dms_default`）读挂载后的 `/vendor/etc/dolby/dax-default.xml` 被 `avc: denied { getattr }` 拒绝——XML 改了但杜比服务根本读不到。修复：挂载前 `chcon u:object_r:vendor_configs_file:s0`（与原厂标签一致）。
2. **DAX 运行时参数在 SQLite 而非 XML**：DMS 的真实配置库是 `/data/vendor/dolby/dax_sqlite3.db`（tunings/profiles/profile_endpoints 等表，含全部 band_optimizer 增益），仅当该库缺失时才从 `dax-default.xml` 重新导入。修复：apply/restore/开机时作废旧库（`.old`）+ `setprop ctl.restart dms-hal-2-0` 强制重建。
- 验证：修复后删库重建，新库 `speaker_volume_low` 行增益与 XML 极端值一致（150,150,150,150,150,80,…）；挂载标签 = `vendor_configs_file`。
- 新增 `al_invalidate_dax_db()` / `al_restart_dms()` 于 common.sh；apply.sh / restore.sh / post-fs-data.sh 全部接入。
- 备份：`/data/adb/audio-lab/backup/dax_sqlite3.db.stock`（原厂库）、设备端 `dax_sqlite3.db.bak`（修复前）。

### v0.1.0-deploy1 (2026-12-15) — 部署记录
- 在小米平板 6 Pro（liuqin / a7928bef）完成安装部署，模块文件未改动，版本维持 v0.1.0。
- 部署顺序：`apd module install` → 免重启试挂载（apply.sh）→ 重启进入 post-fs-data 自动挂载。
- 验证结果：
  - 模块从 `modules_update/audio_lab` 正常合并到 `modules/audio_lab`，9 个模块全部启用；
  - `/vendor` 与 `/odm` 两份 `dax-default.xml` 均已挂载为 v1 调音版（sha256 `3c51672696b648a9f978c699c7f5ed4dac706c8c9d0a230c651f915c54ff5961`）；
  - `boot.log` 显示 `boot_count=1 → mounted ×2 → post-fs-data 完成`，`service.sh` 确认开机完成并清零计数器（防重启死锁的第一道锁正常闭环）；
  - audioserver running，Dolby 效果映射 `speaker=dolby` 保持生效。
- 已知偏差：设备时区未同步（RTC 显示 01-15），日志时间戳前两行为设备早期时钟，不影响逻辑判断。
- 同日部署前置兜底：神仙自动救砖 v3（`Automatic_brick_rescue`）已激活，与 APatch 自带音量下键安全模式构成双保险。

### v0.1.0 (2026-12-15)
首个版本。目标设备：小米平板 6 Pro（liuqin / 23046RP50C / taro，Android 17，CP2A.260605.016）。

- 新增 `defaults/dax-default.xml`：在原厂 `dax-default.xml`（sha256 `2bd165671f6b1ebc186676b3e4ff1d140231417c29e4fd36b921f3e734c18eee`，102,950 B）基础上只改 `speaker_volume_low` 这一段 tuning，共 5 处：
  - `band_optimizer 47Hz` 0 → 30（0.0 dB → +3.0 dB）
  - `band_optimizer 141Hz` 0 → 24（0.0 dB → +2.4 dB）
  - `band_optimizer 234Hz` -68 → -48（-6.8 dB → -4.8 dB）
  - `band_optimizer 328Hz` -44 → -36（-4.4 dB → -3.6 dB）
  - `virtual-bass-harmgains` `-1452,48,48,48` → `-624,64,80,96`
- 新增冗余机制：启动计数自禁用、kill switch、挂载前结构校验、audioserver 健康检查自动回滚、uninstall 摘挂载。
- 生效方式：`post-fs-data.sh` 内 bind-mount 覆盖 `/vendor/etc/dolby/dax-default.xml` 与 `/odm/etc/dolby/dax-default.xml`，不改分区；`SKIPMOUNT=true`，不使用模块 overlay。
- 未改动：音量曲线、MiSound、蓝牙/耳机相关 tuning、`speaker_volume_high` / `speaker_landscape` / `speaker_portrait`。

### 已知限制
- DAP 是否真的在低音量切到 `speaker_volume_low` 尚未在实机上验证；若不切换，本版本不会产生可闻变化（此时改 `speaker_landscape` 才有效果）。
- 未做实时调参：改参数需要 `apply.sh` 重启 audioserver（约 1 秒静音）。

## 迁移与恢复记录

### 2026-12-15 — 源主机离线应急迁移
- 触发：源主机 DESKTOP-PF7VCDR 不可用；项目自 `C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\` 迁出，落位 `D:\APP\audio-lab\`（参照 FolkShell / FolkShare 目录约定）。
- 完整保留：v0.1.5 发布包（sha256 `fdb234c9…`）及内置 App v0.4.2（apk sha256 `b3a339cde7267e1e…`）、模块源码（自发布包解包，逐字节即源）。
- CHANGELOG 全文恢复：此前误判「deploy1 首行原文永久缺失」，实为 head -80 与 tail -25 之间 4 行被双侧截断——v0.1.1 尾条目「备份：dax_sqlite3.db.stock…」、空行、deploy1 标题 + 首行——全部自轨迹原文（rec397 Edit / Read 行号版）逐字找回；12 段字符尺寸对照标题偏移 dump 核验全绿，无缺口、无猜测补写。
- 轨迹恢复：tools 4 个脚本（diff-tunings / make-v4 / dump-limits / dump-limits2）、App build.gradle.kts 全文与 TunerScreen / DaxTuner 片段、params-optimal.xml（由 v4 反向还原，sha256 `ae00608b1b2732b9…` / 102,713 B 与既录哈希一致）。
- 未恢复（仅存源主机，待恢复后补）：App Kotlin 主源码（DaxTuner.kt 全文、Widgets.kt、TunerScreen.kt 其余段）、tools 7 个脚本、dax_sqlite3.db 副本、stock XML 副本。
- 版本策略：每轮改动升版本号并记变更日志 —— v0.1.6 为迁移整理版（无功能变更），字节级差异仅 module.prop。
