# 鼓点回退 — 回滚/去限幅测试方案（设备回线后执行）

## 事实基础
- v3-optimal（实听「鼓点非常好」）与 v4（现役种子）全量逐行 diff **仅 8 行**：`virtual-bass-harmgains` 64/80/96→88/104/120、`virtual-bass-overall-gain` 32→44（4 个 speaker tuning）。
- 期间**没有新增任何音量限制参数**；`hearing-protection` 全 false（已排除）。
- 唯一「高音量保护性限幅」= `regulator-speaker-dist-enable=true` + `regulator-stress-amount=280,280,128,128`（原厂 240,240,96,96，v3-optimal 已放松 17%）。
- `volume-leveler-enable` 共 27 个、15 处 true（见 limits-diagnostic.md）：一直存在、非回归根因，但若分布在 profile_endpoint 层则是「理论优解」预设（只关 9 个 Profile）的覆盖缺口，值得一测。

## 测试顺序（单变量对照）

| 配置 | 文件 | 变量 | 判定 |
|---|---|---|---|
| Test A 回滚基线 | `params-optimal.xml` | 完全回到实听好评的 v3-optimal（逐字节还原，sha256 `ae00608b1b2732b9…` / 102,713 B，哈希核验通过） | 鼓点恢复 → 根因 = 虚拟低频加码（掩蔽 / 激限幅），不是任何新增限制 |
| Test B 放松限幅 | `params-testB-relax-limiter.xml` | v4 低频不变 + 4 个 speaker tuning `regulator-speaker-dist-enable`→false、`regulator-stress-amount` 280→336 / 128→160 | 鼓点恢复 → 根因 = regulator 被更强低频激得更频繁。仅部分改善则 stress 提到 400,400,160,160 |
| Test C 关音量均衡 | `params-testC-leveler-off.xml` | v4 + 全部 `volume-leveler-enable`→false（15 处） | A/B 都不动而 C 动 → 通路是 volume-leveler（特定 profile / 音量下才暴露） |

## 每次测试的操作与记录

```
adb push params-<X>.xml /data/local/tmp/
adb shell su -c "cp /data/local/tmp/params-<X>.xml /data/adb/audio-lab/params/dax-default.xml"
adb shell su -c "sh /data/adb/modules/audio_lab/apply.sh"
adb shell su -c "grep dax /proc/mounts"          # 应为 2 处挂载
adb shell su -c "sha256sum /data/adb/audio-lab/params/dax-default.xml"
adb logcat -d | grep DolbyEffectController        # 确认实际生效 tuning 档位
```

记录：测试音量档（低/高，对应 speaker_volume_low/high 切换）与横竖屏；底鼓/军鼓 attack 与贝斯量感 1–5 分；生效哈希。
测完把结论补进 CHANGELOG 并定正式调音版本（版本号 +1）。**Test B 可能大音量破音，仅测试用，测完回 A 或正式版。**

## 后续调参路线（若 Test A 结论 = 虚拟低频加码）
折中种子：`virtual-bass-harmgains` -320,**72,88,104**、`virtual-bass-overall-gain` **36**，EQ 47/141/234Hz = +5.0/+3.0/+1.0dB 不动；
再按「低音量全力 / 大音量回原厂保护」做分档调音（speaker_volume_low 全力、speaker_volume_high 削回原厂 stress 240）—— 此前已定、未实施的方向。
