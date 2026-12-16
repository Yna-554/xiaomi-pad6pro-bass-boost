# audio-lab v0.3.3 — 新增「虚拟低音」开关

- 模块 `audio_lab` **v0.3.3**（versionCode 15）+ 内置调音台 App **v0.8.3**（versionCode 12）
- 音效参数、种子 v5、模块脚本：全部零变更

## 新增开关（在「单元保护」卡内，分区之上）
**虚拟低音**（默认开）

- **开**：低频由谐波合成，真单元不硬推下潜段 —— 与之前验收的听感完全一致
- **关**：低频整段交回真单元硬推
  - 不再写 `virtual-bass-src-freqs` / `mix-freqs` / `mix-frequency`
  - 不再清低频 EQ（47 / 141 / 234 Hz 保留档位增益）
  - 9 个 Profile 的 speaker 端点 `virtual-bass-process-enable = false`
  - 效果：**小音量下真单元满血硬推低频**；大音量下会加速单元老化
  - 关闭时卡内常驻红色提示：「关闭则可在小音量下获得满血低频效果，但大音量下可能会加速单元老化，请酌情使用。」
- 关闭期间，分区三档与「低频 EQ 收敛」自动隐藏（此时两者都不生效），重开即恢复原显示与数值。

## 安全性说明
- 单元保护开启时，大音量档仍写回**原厂限幅参数**（原厂本身 VB 基本关闭、overall-gain 0），所以「关 VB + 大音量」不会叠加失控。
- 真正的高风险组合是：**关闭单元保护 + 关闭虚拟低音 + 大音量长播**，此时只靠模块底层 `al_guard` 硬上限兜底。
- 模块硬上限照旧：EQ（≤150Hz +20dB / 150–500Hz +18dB / 500Hz–1kHz +12dB / >1kHz +12dB）、应力 ≤432/432/224/224、boost ≤384、cal ≤400、VB overall ≤80。

## 状态与持久化
从 `parseProfile(xml, 0, "speaker")["virtual-bass-process-enable"]` 反推，不新增状态文件；重装/重启/恢复原厂后显示均正确。

## 校验
- `com.audiolab.tuner` versionCode 12 / versionName 0.8.3（aapt2）
- 模块包 10,736,366 B，sha256 `58df733a94ee32f052f132b00bae4af0061a71d5a367b7f400731757dc963eab`
- 内置 APK sha256 `effe11014d2ea6b99d58bf8595edf9c0a6256eab214fd68dc294f99b8d1001ff`
