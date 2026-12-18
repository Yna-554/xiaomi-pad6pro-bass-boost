# 系统「音质音效」双模式（Bass Boost）技术方案

> 状态：设计稿（等设备连上 PC 后先反编译 `com.miui.misound` 再定 hook 细节）
> 目的：让用户在系统 设置 → 声音与振动 → 音质音效 → 音效选择 里直接对比「原厂杜比」与「修改后的低音增强」，且任何异常都自动退回 v0.3.6 原有逻辑。

## 1. 目标体验

系统「音效选择」列表：

| 选项 | 实际效果 |
|---|---|
| 杜比全景声 | 原厂 `dax-default.xml`，未修改的杜比（`restore.sh` 摘挂载） |
| **Bass Boost**（新增） | 模块调音 XML（`apply.sh` 挂载 `params/dax-default.xml`，即 App 当前档位） |
| 小米音效 | 系统原生逻辑；同时摘掉我们的调音挂载，避免残留 |
| 原声（部分输出设备出现） | 系统原生逻辑 |

- 选中 Bass Boost 时系统侧仍走「杜比全景声」的设置值（保证 DMS/Dolby 引擎被启用），只是挂载的配置换成调音版；UI 上显示为 Bass Boost。
- 切换与系统原生切换手感一致（列表里点选即生效）；实际底层切换需要重建 DAX 库 + 重启 DMS/audioserver，约数秒，期间播放会短暂断音。

## 2. 硬约束

1. 杜比是单实例 vendor 效果（`dms-hal-2-0` + 单份 `dax_sqlite3.db` + 单份挂载 XML），没有第二条「通道」，只能双镜像切换。
2. 「音效选择」列表由 `com.miui.misound` 提供，选项是它自己的枚举（杜比 / 小米音效 / 原声），不读取额外配置文件。
3. 同一时间只存在一个状态：挂载调音 XML（Bass Boost）或不挂载（原厂杜比）。

## 3. 状态模型（复用现有模块）

- `/data/adb/audio-lab/state/stock` **不存在** = 调音 XML 已挂载 = **Bass Boost**
- `/data/adb/audio-lab/state/stock` **存在** = 未挂载 / 原厂 = **杜比全景声 / 小米音效 / 原声**

复用现有脚本，不新增切换逻辑：

| 操作 | 调用 | 效果 |
|---|---|---|
| 选 Bass Boost | `apply.sh` | 校验 + 钳制 + 挂两份 dax + 作废库 + 重建 + 重启服务；清 `state/stock` |
| 选 杜比全景声 | `restore.sh` | 摘挂载 + 重建库 + 重启服务；置 `state/stock` |
| 选 小米音效 / 原声 | `restore.sh` | 同上（保证 Dolby 关闭期间不残留调音） |
| App 应用档位 | `apply.sh` | 同上 → 系统页面随之显示 Bass Boost |
| App 恢复原厂 | `restore.sh` | 同上 → 系统页面随之显示 杜比全景声 |

开机：`post-fs-data.sh` 现有逻辑不变（有 `state/stock` 不挂，否则挂调音 XML）——所以上次选什么，重启后还是什么。

## 4. LSPosed Hook 模块

- 作用域：`com.miui.misound`（可从现有 LSPosed 模块 HyperVolumeANC 在澎湃 OS 4 Beta 上用同作用域推断可行）
- 注入点（待反编译确认）：
  1. 音效选择列表/弹窗的数据源：追加一项 `Bass Boost`
  2. 选项点击回调：拦截 `Bass Boost` → 先走系统原生「杜比全景声」选中逻辑，再请求 root 侧执行 `apply.sh`
  3. 杜比 / 小米音效 / 原声选中：走原生逻辑后请求 `restore.sh`
  4. 当前选中态显示：系统值为「杜比」且 `state/stock` 不存在时，把当前项标成 Bass Boost
  5. 可加一个 Toast 提示「正在切换音效…」（切换期间）
- UI 名称：`Bass Boost`（不使用拼写 Baas Bost）

## 5. Hook 进程 → root 的桥

`com.miui.misound` 以 system uid 运行，不能直接读写 `/data/adb/audio-lab`，也未必能 `su`。

- 方案 A（优先测试）：hook 进程直接 `Runtime.exec("su -c sh /data/adb/modules/audio_lab/apply.sh")`（HyperCeiler 等模块的常见做法，待实机确认 Magisk 是否放行 uid 1000）。
- 方案 B（保底，纯文件桥）：
  - `service.sh` 在开机完成后启动一个 root 轮询守护：读 `/data/user/0/com.miui.misound/files/audio_lab_req`（misound 自己的 files 目录，hook 可写、root 可读写，无 SELinux 跨域问题）
  - 请求内容：`apply` / `restore` / `status`
  - 守护执行对应脚本，把结果写到同目录 `audio_lab_res`，并把当前模式镜像到 `audio_lab_mode`（`bassboost` / `dolby`）供 hook 立即读取
  - 守护每 1 秒轮询一次；不存在请求文件时几乎零开销

## 6. 冗余与自动回退（硬要求）

| 场景 | 行为 |
|---|---|
| LSPosed 未启用 / 未勾选 `com.miui.misound` 作用域 | 不加载 hook；系统页面只有原选项；模块 = v0.3.6 原逻辑（开机按 `state/stock` 决定挂调音 XML 或原厂，App 正常） |
| `com.miui.misound` 版本不在白名单 | hook **不注入任何东西**（不改列表、不拦点击），只写日志 `unsupported version=<ver>`；模块原逻辑不变 |
| 版本在名单但结构校验失败（关键类/方法/字段反射不到） | 同上，全部放弃，零注入 |
| hook 初始化抛出任何异常 | 捕获并放弃全部 hook，不崩溃系统应用；只写日志 |
| hook 回调执行异常 | 单个回调内 try/catch，异常时直接走原逻辑 |
| 紧急总开关 | 存在 `audio_lab_hook_disable`（misound files 目录或模块脚本可创建）→ 直接跳过所有 hook |
| 切换脚本失败（DAX 库重建超时等） | 桥返回 failed；hook 弹提示并让 UI 重新读取真实状态（不谎称成功） |
| 模块脚本异常 | 与 v0.3.6 一致：校验失败保持原厂；`post-fs-data` 失败不阻塞开机；boot_count 自禁用保护不变 |

原则：**hook 层是纯增量；失败 = 什么都不做，而不是降级成半坏状态。模块侧脚本、种子、App 逻辑在无 hook 时与 v0.3.6 完全等价。**

## 7. 设备连上后待确认清单

1. `pm path com.miui.misound` → 拉 APK → jadx 反编译
2. 「音效选择」列表数据来源（写死数组 / 动态查询）、选中回调、写入的 Settings key、切换 Dolby / 小米音效 的调用链
3. 版本闸门：记录当前 `versionCode`，确认可用的结构校验点（类名/方法名/字段）
4. `com.miui.misound` 的 uid / SELinux context；hook 内 `su` 是否可用；misound `files/` 目录读写是否正常
5. 本机可用的 LSPosed 版本（Zygisk/其他）在 Android 17 / 澎湃 4 上的状态
6. 切换耗时、断音表现；DTO 显示「Bass Boost」时的选中态细节

## 8. 验收用例

1. 不装/禁用 hook：系统页面无 Bass Boost，App 应用/恢复、重启行为与 v0.3.6 完全一致
2. 版本不匹配：Xposed 日志出现跳过信息，页面无注入，原逻辑可用
3. hook 正常：选 Bass Boost → 实际挂载调音 XML 且 `db=ok`；选 杜比全景声 → 挂载摘除且 `db=ok`；选 小米音效 → 挂载摘除
4. 播放中切换：数秒后新音色生效，无假成功
5. 重启：上次 Bass Boost → 开机仍为调音；上次 杜比/小米音效 → 开机为原厂