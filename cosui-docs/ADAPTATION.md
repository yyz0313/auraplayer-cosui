# ColorOS 适配清单与技术说明

本文记录三块适配的**事实依据、已落地实现、未落地原因和后续路径**，避免把“系统白名单能力”说成“已经实现”。

---

## A. 基于 COUI-Kit 构建

### 现状

上游本身已经在用 COUI-Kit（`io.github.itoseo:coui:0.0.1-alpha9`），但只用在歌单标题栏搜索与主题包裹。本分支新增：

- `cosui/CosuiSkin.kt`：`ProvideCosuiSkin`，在 `ProvideAuraCouiTheme` 内层再包一层 `CouiTheme`，并提供 ColorOS 17 语义令牌 `CosuiTokens`（强调色、表面色、卡片/控件圆角）；
- 皮肤开关（默认关闭）：`设置 → ColorOS 适配 → ColorOS 皮肤层`；
- 「套用 ColorOS 蓝」：把上游外观里的自定义主题色写成 `#0A59F7`，全局立即生效（复用上游主题引擎，不额外造轮子）。

### 为什么没有一次性全量换皮

上游有 280 个 Kotlin 文件、Hyper/Material/One 三套界面风格，且多处 `when (LocalAppUiStyle.current)` 是穷尽分支。直接给 `AppUiStyle` 加枚举值会连锁改几十个文件，后续每次上游更新都会冲突。因此采用**增量皮肤**：

1. 先把主题/令牌/入口打通（本版本）；
2. 再按页面迁移到 COUI 组件（路线图 R2），每页一个提交，冲突可局部解决。

### COUI 版本升级路径

- 当前跟随上游 `0.0.1-alpha9`；
- Maven Central 已有正式版 `17.0.0`（2026-12-05 发布）。升级需要同步核对 `CouiTheme`、`CouiColorScheme`、`Coui.initialize` 的签名变化，并在真机逐页看效果；
- 建议单独开一个 `chore: bump coui to 17.0.0` 提交，失败可整体 revert，不影响其它适配。

---

## B. OPPO 流体云

### 事实

1. **官方接入是“服务授权 + UPK + SDK”模式**，不是普通 API：
   - 流体云属于泛在服务卡片，API 2.0（ColorOS 14.0）起支持，需要在 Pantanal DevStudio 建工程、在 `config.json` 里声明 `seedling-type` 和 `notification_sm/md/lg` 形态；
   - 音乐场景有专门的 `media` 模板（封面、歌名、歌手、进度、播放/上一首/下一首、设备按钮）；
   - 数据通过 **SeedlingSupportSDK** 推送（`SeedlingTool.updateData` / 触发卡片），并且要继承 `SeedlingCardWidgetProvider`、在清单里声明 `com.oplus.seedling.action.SEEDLING_CARD`；
   - 服务授权码、`serviceId`（如 `fluidCloud`/`launcher`）需要 OPPO 分配。
2. **状态栏媒体胶囊由系统组件 `com.oplus.mediacontroller` 按包名白名单渲染**。第三方模块 Asteria 的实现说明得很直接：它 hook 的只是“往白名单里追加包名”，前提仍然是应用提供合法的 MediaSession 与元数据。也就是说，**普通三方包名无法靠代码强行唤起胶囊**。
3. **ColorOS 16 的锁屏岛歌词是合作能力**：官方更新日志里点名的是酷狗音乐、网易云音乐等；三方无法自行接入。

参考资料：

- 流体云卡片（工程配置、模板、组件）：<https://open.oppomobile.com/documentation/page/info?id=12965>
- 音乐模板字段与事件：<https://open.oppomobile.com/documentation/page/info?id=12658>
- SeedlingSupportSDK 接入指南：<https://open.oppomobile.com/documentation/page/info?id=12719>
- 流体云功能介绍与开关路径（设置 → 通知与控制中心 → 流体云）：<https://support.oppo.com/cn/self-service/#/articleDetail?aid=2212889>
- 白名单机制的第三方佐证：<https://modules.lsposed.org/module/io.github.lilymilongc.asteria>

### 本分支做了什么

`cosui/oppo/OppoFluidCloud.kt`：

- 每 700ms 生成 `FluidCloudPayload`：标题、歌手、专辑、**当前歌词行**、播放状态、位置、时长、封面 URI、进度千分比；
- 写入 `MediaSession` extras（`cosui.fluid_cloud.*`），供桥接层读取；
- `FluidCloudBackend` 接口 + `registerBackend()`：拿到 OPPO 授权与 SDK 后，实现该接口即可接入官方卡片，**不需要改上游文件**。

### 接入 Seedling 的步骤（拿到授权后）

1. 在 OPPO 开放平台申请泛在卡片服务，拿到授权码与 `serviceId`；
2. 用 UPK 做音乐模板卡片（`category="media"`），上传服务库；
3. 引入 SeedlingSupportSDK（Maven 或 AAR），实现 `FluidCloudBackend`：
   - `publish(payload)` → 组装 `IntelligentData` / 更新卡片数据（`SeedlingTool.updateData`）；
   - `clear()` → 销卡（`actionStatus = 2`）；
   - `isAvailable()` → 检查授权与卡片是否被订阅；
4. 在 `CosuiRuntime.attach()` 之后注册：`CosuiRuntime.fluidCloud?.registerBackend(SeedlingBackend(context))`。

---

## C. 锁屏

| 能力 | 实现方式 | 状态 |
|---|---|---|
| 系统锁屏媒体卡片（封面/标题/进度/播放控制） | 上游 Media3 `MediaSession` + 媒体通知，元数据已包含标题、歌手、专辑、时长、封面 | ✅ 直接复用 |
| 锁屏歌词（通用） | `OppoScreenLyricsController`：息屏时发 `IMPORTANCE_LOW`、无声、`VISIBILITY_PUBLIC` 的通知显示当前歌词行；亮屏/解锁立即撤销 | ✅ 默认关闭，可在「ColorOS 适配」打开 |
| ColorOS 16 锁屏岛歌词 | 系统合作能力，需 OPPO 白名单 | ⚠️ 无法直接接入 |
| 背屏播放页 | 上游 `RearPlayerActivity` 已 `showWhenLocked` | ✅ 上游能力 |

锁屏歌词的边界：

- 需要 `POST_NOTIFICATIONS` 权限；
- 通知渠道一旦被用户调成“静默/隐藏锁屏内容”，系统会按用户设置处理，应用无法绕过；
- 深度 Doze 下息屏广播可能延迟，歌词行可能晚 1–2 秒更新。

---

## D. ColorOS 系统适配

已落地：

- 设备识别：`Build.MANUFACTURER/BRAND` + `ro.build.version.oplusrom` 等属性（反射读取，失败降级）；
- 自启动管理：依次尝试 `com.coloros.safecenter` / `com.oplus.safecenter` / `com.coloros.phonemanager` 的启动项页面，全部失败回退到应用详情；
- 电池优化：`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`，失败回退到优化列表；
- 通知/应用详情：标准 `Settings` Action；
- 诊断信息：一键复制机型、ROM、包名、版本、通知/电池状态、当前流体云载荷。

未落地 / 待验证（路线图）：

- ColorOS 的“应用速冻”“智能省电”没有公开接口，只能引导用户在系统设置里手动放行；
- 高刷/帧率、O-Haptics、杜比音效等属于系统级能力，三方播放器没有公开开关；
- 小布建议/桌面卡片接入同样走泛在服务授权，未申请。

---

## E. 路线图

| 编号 | 事项 | 验收标准 |
|---|---|---|
| R1 | 首次 CI 编译通过 | Actions 绿；Debug APK 可安装启动；`cosui_settings` 页面可打开 |
| R2 | 逐页 COUI 迁移 | 首页/播放页/设置页使用 COUI 组件与令牌，三套上游风格不回归 |
| R3 | 流体云后端 | 拿到授权后，状态栏出现官方媒体卡片，进度/切歌/歌词同步 |
| R4 | 应用内更新 | 指向本仓库 Release 的 `update.json`，不再提示上游版本 |
| R5 | 设置搜索 | 「ColorOS 适配」进入 `SettingsSearch` 索引 |
| R6 | 锁屏增强 | 锁屏歌词支持翻译行、双行显示、点击跳转播放页 |
| R7 | 后台稳定性 | ColorOS 实机 8 小时后台播放不中断（自启动+电池白名单） |
| R8 | 视觉验收 | 深/浅色、动态色、字体缩放 200% 三种场景无截断/错位 |
