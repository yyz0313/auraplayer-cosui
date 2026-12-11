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
| 尚未验证 | 真机运行行为（见第 2 节）、Release 签名包（需配置签名 Secrets） |

## 1. 每次上游同步后

- [ ] `git log --oneline -5`：最上方是上游最新提交，其后是 cosui 适配提交
- [ ] `git diff upstream/main --stat` 只出现：`COSUI.md`、`cosui-docs/`、`tools/`、`.github/workflows/sync-upstream.yml`、`.github/workflows/build-cosui.yml`、`NOTICE-cosui.md`、`README.md`、`AndroidManifest.xml`，以及 5 个 Kotlin 补丁文件
- [ ] Actions「cosui · 同步上游」为绿；若为红，Issue 里的冲突文件已处理
- [ ] Actions「cosui · 构建」产出 APK，且 `cosui-latest` Release 已更新
- [ ] 应用能启动，`设置 → ColorOS 适配` 能打开，不闪退

## 2. 每次发版前（真机，ColorOS）

- [ ] 冷启动 → 播放本地歌曲 → 锁屏：系统锁屏卡片显示封面/标题/进度，可暂停、切歌
- [ ] 打开「流体云同步」→ 播放 30 秒：`诊断信息` 里 `payload` 的标题/歌词/进度在变化
- [ ] 打开「锁屏歌词」→ 息屏：出现歌词通知；亮屏解锁：通知消失
- [ ] 拒绝通知权限时：不崩溃，开关打开也不发通知
- [ ] 「自启动」入口能打开系统页面（打不开时回退到应用详情）
- [ ] 「忽略电池优化」能弹出系统授权框
- [ ] 后台播放 30 分钟：不被 ColorOS 冻结/杀进程（必要时手动允许自启动）
- [ ] 深色/浅色、字体缩放 200%：「ColorOS 适配」页面无截断

## 3. 改动适配代码时

- [ ] 新代码只放在 `app/src/main/java/btm/m/auraplayer/cosui/` 下
- [ ] 必须改上游文件时，改动控制在 1–3 行，并在 `cosui-docs/UPSTREAM_DIFF.md` 里说明原因
- [ ] 不新增 Gradle 依赖（避免上游 `app/build.gradle.kts` 变动引发冲突）；确需新增时单独一个提交
- [ ] 不修改上游的 `AppUiStyle` 枚举（会触发大量穷尽 `when` 编译错误）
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
