# Audio Lab v0.1.0 — 小米平板 6 Pro 杜比低音量低频补偿

只改杜比 DAX 的 `speaker_volume_low` 调音（低音量专用档），5 处定点修改，其余全部保持原厂。

## 安装

1. 用 APatch 管理器刷入 `audio-lab-v0.1.0.zip`，重启。
2. 开机后确认挂载生效：
   ```
   su -c "grep dolby /proc/mounts"
   su -c "cat /data/adb/audio-lab/log/boot.log"
   ```

## 生效 / 回滚（都需要 root）

```
# 热生效：重新挂载 + 重启 audioserver（约 1 秒静音）
su -c "sh /data/adb/modules/audio_lab/apply.sh"

# 一键回滚到原厂
su -c "sh /data/adb/modules/audio_lab/restore.sh"
```

## 参数文件

App 只写这一个文件，模块负责校验和挂载：

```
/data/adb/audio-lab/params/dax-default.xml
```

## 冗余机制（防无限重启）

| 机制 | 触发条件 | 行为 |
|---|---|---|
| 启动计数自禁用 | 连续 3 次开机没走到 `sys.boot_completed=1` | 同时写框架 `disable` 文件和自身 kill switch，下次开机什么都不做 |
| kill switch | 存在 `/data/adb/audio-lab/state/disable` | post-fs-data 直接退出，不计数不挂载 |
| 挂载前校验 | 大小不在 90–130 KB、缺 `device_data`、缺 `speaker_volume_low`、tuning 数 ≠ 6、尖括号不配对 | 放弃挂载，保持原厂 |
| 音频健康检查 | 开机后 `init.svc.audioserver` 连续两次不是 running | 自动执行 restore.sh |
| 只挂载不改分区 | — | 删模块 / 卸载即完全恢复，`/vendor` 从未被写入 |

另外，框架自带的强制停用仍然可用：开机时按住音量下键进入安全模式。

## 目录

```
audio-lab/
├── module.prop
├── post-fs-data.sh     # 计数 + 校验 + 挂载
├── service.sh          # 计数清零 + 音频健康检查
├── common.sh           # 校验 / 挂载 / 卸载公共函数
├── apply.sh            # 热生效
├── restore.sh          # 一键回滚
├── uninstall.sh        # 卸载时摘挂载
└── defaults/
    └── dax-default.xml # v1 调音文件
```

## 本地工具

```
tools/make-dax.ps1   # 从原厂文件生成 v1 调音文件（可复现）
tools/selftest.sh    # 校验逻辑自测，7/7 通过
```
