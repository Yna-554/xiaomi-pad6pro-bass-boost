# audio-lab v0.1.6 — 迁移与恢复整理（功能与 v0.1.5 完全一致）

## 迁移：源主机离线，项目应急迁移至 HOOMPC2 并按 D:\APP 约定归档

源主机 DESKTOP-PF7VCDR 离线不可用，项目自 `C:\Users\Administrator\Doubao\chats\2026-12-15\new-chat\` 迁出，落位 `D:\APP\audio-lab\`，参照 FolkShell / FolkShare 目录约定（`src\` + 版本目录 + `logs\` + `docs\` + CHANGELOG，均非 git）。

### 内容

- **模块行为零变更**：v0.1.6 zip 与 v0.1.5 zip 逐条目哈希对比，仅 `module.prop` 版本号 v0.1.5→v0.1.6 / versionCode 6→7 不同，其余全部字节一致；内置 APK 仍为 AudioLab v0.4.2
- **CHANGELOG 全文恢复**：此前误判「deploy1 首行原文永久缺失」，实为 head/tail 双侧截断出 4 行缺口——v0.1.1 尾条目「备份：dax_sqlite3.db.stock…」、空行、deploy1 标题 + 首行，全部自运行轨迹原文逐字找回；12 段字符尺寸对照标题偏移 dump 核验全绿，无缺口、无猜测补写
- **轨迹抢救重建**：tools 4 个脚本（diff-tunings / make-v4 / dump-limits / dump-limits2）、App `build.gradle.kts` 全文与 TunerScreen / DaxTuner 片段、`params-optimal.xml`（由 v4 反向还原 harmgains/overall-gain 8 处，sha256 `ae00608b1b2732b9…` / 102,713 B 与既录哈希一致）
- **鼓点回退测试三件套**：`params\params-optimal.xml`（Test A 回滚基线）、`params-testB-relax-limiter.xml`、`params-testC-leveler-off.xml` + `rollback-test-plan.md` + `limits-diagnostic.md`

### 兼容性

- 可直接覆盖刷入，设备端行为与 v0.1.5 完全一致；不需要为本版重刷

## 验证清单

- [x] v0.1.5 发布包 sha256 复核 `fdb234c9…`
- [x] v0.1.6 与 v0.1.5 逐条目 diff 仅 `module.prop`
- [x] params-optimal 反向还原哈希 `ae00608b1b2732b9…` 一致
- [x] CHANGELOG 12 段字符尺寸核验全绿
- [ ] 实机：Test A/B/C 鼓点回退单变量实测（待设备回线）

## 已知说明

- **未恢复（仅存源主机，待其恢复后补入 src\）**：App Kotlin 主源码（DaxTuner.kt 全文、Widgets.kt、TunerScreen.kt 其余段）、tools 7 个脚本、dax_sqlite3.db 副本、stock XML 副本 —— 清单详见 `src\app\README.md`、`src\tools\README.md`
- 鼓点回退结论（详见 `params\limits-diagnostic.md`）：v3-optimal↔v4 仅 8 行虚拟低频差异、期间无新增限制；核心推断是更强的低频把 regulator 应力限幅「喂饱」，瞬态被压 —— 用户怀疑的「音量限制」通路 = `regulator-speaker-dist-enable` + `regulator-stress-amount`
- 产物：`audio-lab-v0.1.6.zip`（module versionCode 7，内含 `apk/audiolab-tuner.apk` = AudioLab 调音台 v0.4.2 / app versionCode 5）
