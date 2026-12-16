# audio-lab v0.3.0（模块）+ 调音台 v0.8.0（App）

发布时间：2026-12-16　｜　模块 `v0.3.0`（versionCode 12）　｜　App `v0.8.0`（versionCode 9）

## 本轮新增

### 1. 单元保护（App 首屏红色开关 + 模块硬上限，两层）

App 侧（`speaker_volume_high` 大音量档的写法由开关决定）：

| 状态 | 低音量三段（low / landscape / portrait） | 大音量档 `speaker_volume_high` |
|---|---|---|
| **开**（默认） | 满档调音（EQ 提档、虚拟低频、boost、cal 全开） | 写回**原厂限幅参数**：原厂 20 段 EQ、`regulator-enable/bass-mbdrc/dist-enable=true`、应力 `240,240,96,96`、boost 192 / cutoff 200 / width 16、cal 0 |
| **关** | 同上 | 写满档调音（EQ ≤200/180/120、boost ≤384、cal ≤360），仅剩模块硬上限兜底 |

- 关机选项前弹警告：「关闭单元保护后大音量可能会导致单元更快的老化甚至损坏风险！」
- 开关状态从 `speaker_volume_high` 的 `regulator-enable` 反推，重装/重启后不丢；切换后**自动重写档位并热生效**，不会出现「开关变了、挂载没变」。
- 中低音量之所以能「满血」：限幅器（regulator / 失真保护）是电平触发的，小音量下信号低于阈值不介入，等于不损失动态；一旦进入大音量档，原厂限幅参数接管。

模块侧 `common.sh: al_guard()`（挂载前对 `params/dax-default.xml` 就地钳制，越界才改写，未越界不动文件、不改哈希）：

| 项目 | 硬上限 |
|---|---|
| EQ ≤150 Hz | +20.0 dB（200） |
| EQ 150~500 Hz | +18.0 dB（180） |
| EQ 500 Hz~1 kHz | +12.0 dB（120） |
| EQ >1 kHz | +12.0 dB（120）（原厂 11.25k/13.875k 就有 +7.6 dB，必须放行） |
| `regulator-stress-amount` | 前两值 ≤432、后两值 ≤224；**大音量档 ≤384 / ≤192** |
| `bass-enhancer-boost` / cutoff / width | ≤384 / ≤250 Hz / ≤28 |
| `volume-modeler-calibration` | ≤400 |
| `virtual-bass-overall-gain` | ≤80 |
| 大音量档附加 | 强制 `regulator-speaker-dist-enable=true`、`bass-mbdrc-enable=true`（关掉保护也不能裸奔） |

钳制前的原始文件留在 `params/backup/dax-default.pre-guard.xml`，越界次数写 `log/boot.log`。

### 2. 小音量电平三档（修「最低音量还是偏响」）

新增 `params/sv.mode`（`std` / `low` / `off`），`apply.sh` 与 `post-fs-data.sh` 都走 `al_sv_prepare()` 按档位取模板挂载：

| 档位 | 模板 | music-SPEAKER 曲线 |
|---|---|---|
| `std`（默认） | `defaults/stream_volumes.xml` | index ≤33 段 +6 dB，33→99 线性归零 |
| `low` | `defaults/stream_volumes-low.xml` | index ≤33 段 **+3 dB**，其余同上 |
| `off` | 不挂载 | 完全原厂曲线，最低音量最小、解析最干净 |

App 首屏「小音量电平」三选一，点选即写 `sv.mode` 并调 `apply.sh` 热生效。

### 3. 种子升 v4

`defaults/dax-default.xml` = `params/params-v8-protect.xml`（102,819 B，md5 `cd142703ee73be9a1709103356d37c01`）＝ v7（v6 定稿 + 9 个 Profile 低音增强）**大音量档改回原厂限幅参数**。升级时旧参数自动备份到 `params/backup/`。

## 单元配置调研（小米平板 6 Pro / 23046RP50C）

- 官方口径为**四颗超线性扬声器** + 杜比全景声；对照 6S Pro 的「4 中低频 + 2 高频」六单元可知米系平板走「低频单元 + 独立高音」路线，故 6 Pro 推断为左右各一组（中低频 + 高音）四单元、小口径大后腔：F0 偏高、下潜有限，低频主要靠 DAX 虚拟低音补。
- 原厂 DAX 的工程痕迹佐证：`speaker_volume_low` 与 `high` 的 20 段 EQ **逐字节相同**，且在 234 Hz~1031 Hz 大幅负增益（-6.8 / -4.4 / -10.3 / -10.9 / -10.5 / -5.0 dB）——典型的「小型单元中频淤积 + 保护冲程」处理；11.25k/13.875k 反而 +7.6 dB 补高音。
- 风险主因不是整体响度，而是**低频段（≤250 Hz）EQ 正增益带来的冲程（Xmax）与音圈热**，以及关掉限幅后的大音量瞬态过冲。所以保护的正确做法是「**保留电平触发的限幅 + 卡住低频正增益上限**」，而不是一刀切降音量——这正是本轮两层设计。

## 验证记录（云主机 POSIX sh + awk 实测）

- `sh -n` 通过：`common.sh` / `apply.sh` / `post-fs-data.sh`。
- `al_guard` 对**纯净 v4 种子**：0 处越界，文件与哈希完全不变（不误伤已定稿音效）。
- 人为越界样本（EQ 47=250、234=130、boost 500、cal 500、应力 512/512/256/256、大音量档应力 500/500/300/300 + dist/mbdrc=false）：钳到 200 / 130 / 384 / 400 / 432,432,224,224 / 384,384,192,192 + dist,mbdrc=true，共 10 处；二次运行幂等。
- 「极致低音」档样本：EQ 全部原样保留（47=200、141=190、234=170、328=150…），只有应力 512→432/224 被钳（该档 regulator 本为关，听感不受影响）。
- `al_sv_prepare` 三档实测：`std`→md5 `a7dec7d3…`、`low`→md5 `67048981…`、`off`→文件移除，`sv.mode` 缺省回落 `std`。

## 安装 / 使用

1. 刷入 `audio-lab-v0.3.0.zip`（APatch / Magisk），开机后 `dax_sqlite3.db` 会按新 XML 重建。
2. 首屏顺序：**音效档位 → 应用并生效 → 单元保护 → 小音量电平 → 详细调整**。
3. 听感建议：日常用「平衡模式 + 单元保护开 + 电平 std」；想更猛切「极致低音」，此时中低音量满血、大音量仍被保护。

## 校验

- 模块 zip：10,7xx,xxx B，sha256 见交付消息。
- App APK：10,971,872 B，`versionCode=9`，签名证书 SHA-256 `d6466e31…c4127ad`（与历版一致，可覆盖安装）。
