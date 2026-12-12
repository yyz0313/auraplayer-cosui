# 检查清单

## 0. 本分支已完成的验证（2026-12-12）

| 项目 | 结果 |
|---|---|
| 工具链 | JDK 21.0.13（Temurin）、SDK Platform 37.2、Build-Tools 37.0.0、NDK 29.0.13113456、Gradle 9.6.1 |
| `:app:assembleDebug` | ✅ `BUILD SUCCESSFUL`，产出 `app-debug.apk`（75 MB，arm64-v8a） |
| APK 元信息 | ✅ `package=btm.m.auraplayer`、`versionName=1.0.2`、`minSdk 33`、`targetSdk 37` |
| 适配类进入产物 | ✅ dex 中可检索到 `btm/m/auraplayer/cosui`（119 处） |
| 编译期修正 | 1 处：`mutableStateFlow` 工厂改为 `MutableStateFlow(...)`；另清理 1 处多余 `!!` |
| GitHub Actions 首跑 | ✅ `cosui · 构建` 成功：单测 → Debug APK（75 MB）→ Actions 产物 → `cosui-latest` Release |
| v0.2.0 编译 | ✅ 补齐 `AppUiStyle.COSUI` / `NavigationStyle.COSUI` / `WidgetStyle.COSUI` 后，`:app:compileDebugKotlin` 与 `:app:assembleDebug` 均通过 |
| 签名 Secrets | ✅ `SIGNING_KEY_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD` 已写入仓库（值不在仓库内） |
| 签名 Release | ✅ CI run `48930191255`（commit `1596ce2`）产出 `AuraPlayer-cosui-1.0.2-20261212-1596ce2-release.apk`（15 MB） |
| 正式版校验 | ✅ `apksigner` V2 通过，证书 `CN=auraplayer-cosui`，SHA-256 `c24c9ae5…67c23a`；APK SHA-256 `441ae7e9…9aba61d` |
| 尚未验证 | 真机运行行为（见第 2 节）；ColorOS 17 风格观感需实机确认 |

## 1. 每次上游同步后

- [ ] `git log --oneline -5`：最上方是上游最新提交，其后是 cosui 适配提交
- [ ] `git diff upstream/main --stat` 只出现：`COSUI.md`、`cosui-docs/`、`tools/`、`.github/workflows/sync-upstream.yml`、`.github/workflows/build-cosui.yml`、`NOTICE-cosui.md`、`README.md`、`AndroidManifest.xml`、`cosui/` 自有包，以及 `UPSTREAM_DIFF.md` 列出的 UI 枚举分支文件
- [ ] Actions「cosui · 同步上游」为绿；若为红，Issue 里的冲突文件已处理
- [ ] Actions「cosui · 构建」产出 APK，且 `cosui-latest` Release 已更新
- [ ] 应用能启动，`外观 → ColorOS 适配` 分组能显示，不闪退
- [ ] `主题与颜色 → 界面风格` 可选 `ColorOS 17`，切换后卡片/背景/文字色立即变化

## 2. 每次发版前（真机，ColorOS）

- [ ] 冷启动 → 播放本地歌曲 → 锁屏：系统锁屏卡片显示封面/标题/进度，可暂停、切歌
- [ ] `主题与颜色 → 界面风格 → ColorOS 17`：浅色/深色下背景分别为 `#F0F1F2` / 纯黑，卡片为白色 / `#1E1E1E`
- [ ] `外观 → 材质 → ColorOS 纯色卡片`：工具栏、卡片不再透出背景模糊，改为实色
- [ ] `外观 → 底部导航栏样式 → ColorOS 悬浮导航栏`：胶囊居中悬浮、选中项使用 COUI 蓝
- [ ] `外观 → ColorOS 适配` 在 ColorOS 17 风格下使用 COUI 原生设置行（圆角 24dp、0.33dp 分隔线）
- [ ] `桌面小部件 → 样式 → ColorOS 卡片`：白色/深色卡片、封面圆角、COUI 蓝进度条
- [ ] 打开「流体云同步」→ 播放 30 秒：`诊断信息` 里 `payload` 的标题/歌词/进度在变化
- [ ] 打开「锁屏歌词」→ 息屏：出现歌词通知；亮屏解锁：通知消失
- [ ] 拒绝通知权限时：不崩溃，开关打开也不发通知
- [ ] 「自启动」入口能打开系统页面（打不开时回退到应用详情）
- [ ] 「忽略电池优化」能弹出系统授权框
- [ ] 后台播放 30 分钟：不被 ColorOS 冻结/杀进程（必要时手动允许自启动）
- [ ] 深色/浅色、字体缩放 200%：「ColorOS 适配」分组与各下拉菜单无截断

## 3. 改动适配代码时

- [ ] 新代码只放在 `app/src/main/java/btm/m/auraplayer/cosui/` 下
- [ ] 必须改上游文件时，改动控制在 1–3 行，并在 `cosui-docs/UPSTREAM_DIFF.md` 里说明原因
- [ ] 不新增 Gradle 依赖（避免上游 `app/build.gradle.kts` 变动引发冲突）；确需新增时单独一个提交
- [ ] 新增 UI 风格/材质/导航枚举值时，必须补齐所有穷尽 `when` 并让 `:app:compileDebugKotlin` 通过
- [ ] 上游文件改动只加分支标签或配色映射，不重写既有分支逻辑
- [ ] 新增设置项写入 `aura.cosui`，不要塞进上游 `AuraSettings`

## 4. 接入 OPPO 官方能力前

- [ ] 已拿到泛在服务授权码与 `serviceId`
- [ ] UPK 音乐模板（`category="media"`）已上传并通过审核
- [ ] SeedlingSupportSDK 以 `compileOnly`/`implementation` 引入，且能整体开关
- [ ] `FluidCloudBackend.isAvailable()` 在未授权设备返回 false（不能崩）
- [ ] 拔掉授权/卸载卡片后，播放链路不受影响

## 5. 回滚

- 只回滚某个适配提交：`git revert <sha>`（会自动生成反向提交，保持线性）
- 回滚到“纯净上游”：`git reset --hard upstream/main`，再按需挑回 `cosui/` 目录的提交
- 构建产物回滚：在 `cosui-latest` Release 里下载上一份带日期的 APK
