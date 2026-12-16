# audio-lab v0.1.5 — 调音 v4 + 种子升级机制（鼓点回退修复）

## 修复：鼓点冲击力回退（设备现役配置 328Hz 以上残留极端值 EQ）

「理论优解」预设应用后虚拟低音正常但鼓点变差。逐行 diff 定位根因。

### 根因：极端值验证残留 EQ 污染现役配置

此前验证调音链路时手调过极端 EQ 值，旧预设只写 3 段 EQ、不清其余段，残留叠加在设备现役配置（params-now）上：

- `speaker_landscape` 328/469Hz 高达 **+15.0dB**
- `speaker_volume_high` 469~4688Hz 最深 **-19.2dB**
- `speaker_portrait` 左右不对称乱值

虚拟低频层与 v3-optimal 完全一致（故「虚拟低音有了」），但残留 EQ 把中频抬糊/掏坑，鼓点瞬态被吞（故「鼓点又不行了」）。

### 修法

- 默认种子升级为调音 v4：EQ 47/141/234Hz 小台阶保持（+5.0/+3.0/+1.0dB），328Hz 以上全部清零；虚拟低频谐波合成加强（`virtual-bass-harmgains` 2/3/4 次谐波 64/80/96 → 88/104/120，`virtual-bass-overall-gain` 32 → 44）补贝斯
- **种子升级机制**：`post-fs-data.sh` 新增 `seed.version` 对比 —— 模块更新时自动备份旧参数到 `params/backup/dax-default.v<旧版本>.<时间戳>.xml` 再替换种子，杜绝旧残留污染新调音；首次安装照旧播种
- 内置 AudioLab 调音台 v0.4.2：「载入理论优解 v4」显式写全 20 段 EQ 清残留

### 兼容性

- 仅动 4 个 speaker tuning 的虚拟低频层与 EQ；音量曲线、MiSound、蓝牙/耳机 tuning 不变
- 与 v0.1.3/v0.1.4 模块脚本兼容，覆盖刷入即可

## 验证清单

- [x] 发布包 sha256 `fdb234c9…` 与构建记录一致
- [x] 内置默认种子 = 调音 v4（`5b5af6839aad989c` / 102,721 B）
- [x] v3-optimal ↔ v4 全量逐行 diff 仅 8 行（harmgains ×4 + overall-gain ×4）
- [ ] 实机：鼓点恢复判定（低音量 / 大音量两档分别听测）
- [ ] 实机：升级场景旧参数自动备份到 `params/backup/`

## 已知说明

- 用户实测 v4 后反馈「虚拟低音有了，但鼓点仍不行」—— 与残留 EQ 假说不符，转限幅通路排查，测试配置见 `params\rollback-test-plan.md`（v0.1.6 归档）
- 产物：`audio-lab-v0.1.5-with-apk.zip`（module versionCode 6，内含 `apk/audiolab-tuner.apk` = AudioLab 调音台 v0.4.2 / app versionCode 5）
