# audio-lab v0.1.8 — 调音定稿 v6（n2）+ 小音量电平补偿（stream_volumes +6 dB）

本轮相对 v0.1.7：**调音参数换为听测最优的 v6（n2）**，并在模块里新增**可选**的小音量电平补偿挂载（`stream_volumes.xml`）。内嵌调音台 APK 仍为 v0.5.0（未改 App 代码）。

## 内容

- **调音定稿 v6**（`defaults/dax-default.xml` ← `n2-eqplus-mb-reg.xml`，102,762 B，md5 `7e1ac429d47b19c64e41e2cd1522f7b1`）：
  - 基线 g5-max；low3（`speaker_volume_low` / `speaker_portrait` / `speaker_landscape`）：
    - `bass-mbdrc-enable` true→false（关低音多带动态压缩，鼓点瞬态不再被压）
    - `regulator-enable` true→false（关 20 段多带限幅）
    - `audio-optimizer-bands` 47/141: 100→150、234: 90→130、328: 80→110、469: 40→60、656: 30→45（0.1 dB）
  - `speaker_volume_high` 及其他 5 个 tuning 保持原厂不动（大音量输出与保护强度不变）。
- **小音量电平补偿**（`defaults/stream_volumes.xml` ← `stream-vol-06.xml`，20,901 B，md5 `a7dec7d32ed175c80f4a055528453e9f`）：
  - 仅改 `music` 组 `DEVICE_CATEGORY_SPEAKER` 曲线：index≤33（约滑块 22% 以下）+6 dB，index 33..99 线性降到 0，index≥100（约滑块 67% 以上）完全原厂；
  - 单调钳制，任何低档位都不会比 index 100 处更响。
- **模块脚本**：
  - `common.sh`：新增 `AL_SV_TARGETS`、`al_validate_sv`、`al_mount_sv`；`al_umount_all` 同时摘 DAX 与 SV 两组挂载。
  - `post-fs-data.sh`：播种/升级 `params/stream_volumes.xml`（旧文件备份到 `params/backup/`）；校验通过才挂，失败只跳过电平补偿。
  - `apply.sh`：`params/stream_volumes.xml` 存在且合法则挂 SV 两份，否则摘除残留 SV 挂载；终检要求 DAX 2/2 + SV 2/2 哈希一致，输出 `applied mounts=2 sv=2 db=ok`（`applied` 前缀保持兼容 App 解析）。
  - `restore.sh`：终检同时统计 DAX + SV 四份挂载是否摘净。
  - `defaults/seed.version` 1→2：旧参数自动备份后升级。
- `module.prop`：version v0.1.8 / versionCode 9 / description 追加 v0.1.8 记录。

## 听测依据（2026-12-16 平板 a7928bef）

- h 系列单旋钮：关 MBDrc（鼓点中等增强）、关 regulator（中低音量提升）、volmax 96（小幅）、cal 512（中低频提升）、bass-enhancer（低频质感好但鼓点无益）。
- k 系列组合：凡带 bass-enhancer 均发糊 → 弃用；仅关 MBDrc + regulator 不糊。
- n 系列 EQ 提档：n1 低频更好；**n2（n1 + 关 MBDrc + regulator）综合最好**；n3/n4 发糊。
- 电平补偿：+6/+12/+18 三档；与 n2 叠加时 +12 过响，**综合最优 n2 + 6 dB**。

## 兼容性

- 无 `params/stream_volumes.xml` 时行为等同 v0.1.7。
- `apply.sh` 输出多了 `sv=N` 字段，仍以 `applied` 开头，App 状态解析不受影响。

## 验证清单

- [x] zip 与 `src\module\` 逐条目哈希一致（15 文件，0 不一致）；发布包 sha256 `92ac5c2486a6eaa02f5020087df82db3f9f35775f824e69bfc5a480559cae715`（10,712,395 B）
- [x] 全部 `.sh` 保持 LF 换行；`stream_volumes.xml` 291 个 point
- [x] 设备端就地升级并 `apply.sh` → `applied mounts=2 sv=2 db=ok`
- [ ] 重启回归：开机后自动挂载 DAX 2 + SV 2、seed v2 不覆盖现役参数

## 产物

- `audio-lab-v0.1.8.zip`（module v0.1.8 / versionCode 9，内嵌 `apk/audiolab-tuner.apk` = AudioLab 调音台 v0.5.0 / versionCode 6）