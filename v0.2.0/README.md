# audio-lab v0.2.0 — 调音 v7 默认种子（v6 + 杜比低音增强开）+ 调音台 v0.7.0（首屏四档音效）

## 内容

- **调音 v7 默认种子**（`defaults/dax-default.xml` = `params/params-v7-gear-basic.xml`，102,753 B，md5 `872773ee0d729f3963e7d2cae31a4836`）：
  - 在 v6（定稿 n2）基础上，**仅把 9 个 Profile 的 `speaker` 端点 `<bass-enhancer-enable>` 由 false 改为 true**；headphone/other 端点 18 处仍 false；其余字节与 v6 完全一致（`bass-enhancer-boost` 192、cutoff 200Hz、width 16 为文件内原有值）。
  - 即 App「基础增强」档 = v0.1.8 音效 ⊗ 杜比自带低音增强开——用户本轮听测「效果奇佳」的组合。
  - `defaults/seed.version` 2 → 3：已有设备升级后首次开机，post-fs-data 自动把旧参数备份到 `params/backup/` 再覆盖为新种子。
  - `stream_volumes.xml`（+6 dB 小音量电平补偿）不变。
- **内置调音台 v0.7.0**（`apk/audiolab-tuner.apk`，versionCode 8，md5 `0950c53650593ecb2e9f9528cccefccf`，sha256 `fb2b54827a3ddd26a3251cd9c03e50257bf97edcfd37fba658da1fcef1cc8684`，10,971,872 B）：
  - 首屏只剩四档音效 + 「应用并生效」按钮 + 一行状态：
    - **原厂**：应用时走 `restore.sh`，摘掉 DAX 与 stream_volumes 挂载，重启保持原厂；
    - **基础增强**：v6 + 低音增强开（= 模块默认种子）；
    - **平衡模式**：EQ 47/141/165/160…（47=16.5、141=16.0、234=14.5、328=12.5、469=8.0、656=5.5、844=3.0 dB）；boost 256 / cutoff 220 / width 20；谐波 -320,104,120,136、总增益 54、cal 280；stress 480,480,240,240；
    - **极致低音**：EQ 47=20、141=19、234=17、328=15、469=11、656=8、844=5、1031=3 dB；boost 384 / cutoff 250 / width 28；谐波 -320,128,144,160、总增益 72、cal 360；stress 512,512,256,256（量程上限）。
  - 1~3 档只写低音量三段（low/landscape/portrait），高音量档保持原厂保护；统一写 9 个 Profile：虚拟低音开、低音增强开、音量均衡关；每档写全 20 段 EQ 与全部差异字段，切档不残留。
  - 其余（核心参数、调音段选择、指引）折叠进首屏底部「详细调整」卡（默认收起）；折叠区新增「杜比低音增强」总开关。
  - 「高级」页不变；「其他设置」页不变（关于文案更新）。
- version：模块 `v0.2.0`（versionCode 11）；模块脚本 9 个与 v0.1.9 逐字节一致，变化仅 `module.prop`、`defaults/dax-default.xml`、`defaults/seed.version`、`apk/audiolab-tuner.apk`。

## 验证清单

- [x] Gradle `:app:assembleRelease` 成功（1m 40s，`logs/build-app-v0.7.0.log`）
- [x] aapt2：package `com.audiolab.tuner` versionCode 8 versionName 0.7.0 label `AudioLab 调音台`
- [x] apksigner：证书 SHA-256 `d6466e310cc0e8575643b2cf620d74a694cbd197b316099b08c6dfa85c4127ad`（与前版一致，可覆盖安装）
- [x] dex 字符串：`selectGear` `applyGear` `GEAR_TUNES` `bass-enhancer-boost` `基础增强` `平衡模式` `极致低音` `详细调整` `应用并生效（约 1 秒静音）` `杜比低音增强（bass-enhancer，作用于全部 Profile）` `AudioLab 调音台 v0.7.0` 全部命中；旧 `loadPresetV6` / `zeroEq` 已移除
- [x] v7 种子：`bass-enhancer-enable` true=9 / false=18；尖括号 1780/1780；6 个 tuning；逐标签核对档位写入的 15 个 tuning 标签与 4 个 Profile 标签在三个低音量段 / 9 个 Profile speaker 端点中全部存在
- [x] zip 与 `src\module` 逐文件 sha256 15/15 一致；发布包 `v0.2.0\audio-lab-v0.2.0.zip`（10,718,256 B）sha256 `3fc2116530c432458823182fe918eb9d99a85705e4adbc671b86775e96f22999`
- [ ] 实机：刷入/升级后首屏四档显示、逐档切换听感与「当前生效」标记、原厂档往返

## 产物

- `audio-lab-v0.2.0.zip`（module v0.2.0 / versionCode 11，内嵌 AudioLab 调音台 v0.7.0 / versionCode 8）