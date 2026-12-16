# 限幅类参数诊断（v0.1.5 种子 = 调音 v4）

样本：`defaults/dax-default.xml`，sha256 `5b5af6839aad989c…`，102,721 B。DAX：internal_speaker 下 4 个 speaker tuning（landscape / portrait / volume_high / volume_low）。

## 关键参数现值（按 tuning）

| tuning | regulator-speaker-dist | regulator-stress-amount | volmax-boost | volume-modeler-cal |
|---|---|---|---|---|
| speaker_landscape | `true` | `280,280,128,128` | `?` | `240` |
| speaker_portrait | `true` | `280,280,128,128` | `?` | `240` |
| speaker_volume_high | `true` | `280,280,128,128` | `?` | `240` |
| speaker_volume_low | `true` | `280,280,128,128` | `?` | `240` |
| headphone | `false` | `96,96,96,96` | `?` | `160` |
| unknown | `false` | `96,96,96,96` | `?` | `0` |

## volume-leveler-enable=true 的分布（15/27）

- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#headphone/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`
- `data/endpoint_type#other/volume-leveler-enable`

## 结论

- `hearing-protection-enable` 全部 false（听力保护未启用，排除）。
- `volume-leveler-enable` 共 27 个、其中 15 处 true —— 字面意义的「音量限制」（压低响部、吃动态）。但 v3-optimal（实听「鼓点非常好」基线）与 v4 逐行 diff 仅 8 行虚拟低频参数，**这些 true 在好评基线时就一字不差地存在**，所以不是鼓点回退的回归根因；不过若 true 落在 profile_endpoint 层而 2026-12-15「理论优解」预设只关了 9 个 Profile 层开关，则属于**预设覆盖缺口**，本身值得一测（Test C）。
- `regulator-speaker-dist-enable`：4 个 speaker tuning 全 true、headphone/unknown false；`regulator-stress-amount=280,280,128,128`（原厂 240,240,96,96，v3-optimal 已放松 17%）—— 唯一的「高音量保护性限幅」通路。
- **核心推断**：v3-optimal→v4 全量逐行 diff 仅 `virtual-bass-harmgains`(64/80/96→88/104/120) 与 `virtual-bass-overall-gain`(32→44) 共 8 行，**期间没有新增任何限制**。「音量限制吞鼓点」直觉对应的真实机制：低频总能量变大 → regulator 应力限幅更频繁介入 → 瞬态被压。限幅器不是新加的，是被更强的低频「喂饱」了。
- `volume-modeler-calibration=240`（speaker 4 档小音量响度补偿，headphone 160 / unknown 0）与 `volmax-boost=32/16/48` 为 boost 性质，不构成限幅。
