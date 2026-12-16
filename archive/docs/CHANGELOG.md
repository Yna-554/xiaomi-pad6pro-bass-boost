# 变更日志

## AudioLab 调音台 App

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
