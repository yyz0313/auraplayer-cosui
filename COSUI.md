# Aura Player · ColorOS 适配分支（auraplayer-cosui）

这是 [ColdP/AuraPlayer](https://github.com/ColdP/AuraPlayer) 的个人适配分支，仓库为 [yyz0313/auraplayer-cosui](https://github.com/yyz0313/auraplayer-cosui)（GitHub fork，页面显示 `forked from ColdP/AuraPlayer`），分支 `main`。

目标只有三件事：

1. **基于 [COUI-Kit](https://github.com/ItosEO/COUI-Kit) 重建 ColorOS 17 观感**（强调色、材质、圆角、组件）；
2. **补齐 OPPO 流体云与锁屏相关能力**（媒体会话、歌词同步、锁屏歌词、官方 Seedling 桥接点）；
3. **针对 ColorOS 的系统适配**（后台保活、电池白名单、通知/流体云入口、设备识别）。

除上述适配提交外，**其余代码与上游保持一致**。上游有新提交时，GitHub Actions 会自动变基并重新构建，见 [cosui-docs/SYNC.md](cosui-docs/SYNC.md)。

---

## 1. 分支模型

```
ColdP/AuraPlayer:main  ──●──●──●──●──●──▶   上游
                            ╲
auraplayer-cosui:main        ●──●──●       上游 + 本分支适配提交（线性、始终可 rebase）
```

- `main` = 上游 `main` + 本分支的适配提交，**没有合并提交**；
- 自动同步做的是 `git rebase upstream/main`，所以“除适配外的文件”永远等于上游；
- 变基冲突时不会自动取舍、不会强推，而是建 Issue 让人处理（见 `sync-upstream.yml`）；
- 任何时候执行 `git diff upstream/main --stat` 都能看到本分支到底改了哪些文件，清单见 [cosui-docs/UPSTREAM_DIFF.md](cosui-docs/UPSTREAM_DIFF.md)。

## 2. 适配现状

| 方向 | 内容 | 状态 | 位置 |
|---|---|---|---|
| COUI | ColorOS 17 语义令牌（强调色/表面/圆角）、COUI 主题宿主、皮肤开关 | ✅ 已落地（基础层） | `cosui/CosuiSkin.kt` |
| COUI | 界面风格新增 `ColorOS 17`，接入上游主题引擎（表面/卡片/分割线全部换成 COUI 官方色值） | ✅ 已落地（v0.2.0） | `ui/MaterialExpressiveTheme.kt`、`cosui/CosuiMaterial.kt` |
| COUI | 材质新增 `ColorOS 纯色卡片`；底部导航栏新增 `ColorOS 悬浮导航栏` | ✅ 已落地（v0.2.0） | `ui/AppGlassMaterial.kt`、`ui/navigation/` |
| COUI | 外观页内置「ColorOS 适配」分组；ColorOS 17 风格下用 COUI 原生 Group/Item/Switch 渲染 | ✅ 已落地（v0.2.0） | `cosui/ui/CosuiAppearanceSection.kt` |
| COUI | 桌面小组件新增 `ColorOS 卡片` 样式（白/黑卡片、COUI 蓝、实色分段） | ✅ 已落地（v0.2.0） | `widget/WidgetThemeEngine.kt` |
| COUI | 逐页替换为 COUI 组件（首页、播放页、设置页…） | 🚧 待办（路线图 R2） | — |
| 流体云 | 播放快照 → 标题/歌手/当前歌词行/进度，写入 MediaSession extras | ✅ 已落地 | `cosui/oppo/OppoFluidCloud.kt` |
| 流体云 | `FluidCloudBackend` 扩展点（接 OPPO 官方 Seedling SDK） | ✅ 接口就绪，等待 OPPO 授权 | 同上 |
| 流体云 | 系统媒体胶囊（`com.oplus.mediacontroller`） | ⚠️ 系统白名单决定，三方包名无法强制唤起 | 见 [cosui-docs/ADAPTATION.md](cosui-docs/ADAPTATION.md) |
| 锁屏 | 媒体会话/元数据完备性（系统锁屏卡片、控制、进度） | ✅ 复用上游 Media3 会话 | `PlaybackService` |
| 锁屏 | 锁屏歌词（通用方案：息屏时低优先级通知，解锁即撤） | ✅ 已落地，默认关闭 | `cosui/oppo/OppoScreenLyricsController.kt` |
| 锁屏 | ColorOS 16 锁屏岛歌词 | ⚠️ 仅合作方白名单（酷狗/网易云等），三方无法直接接入 | 见 docs |
| 系统 | ColorOS 设备/ROM 识别、诊断信息复制 | ✅ 已落地 | `cosui/CosuiDevice.kt` |
| 系统 | 自启动、电池优化白名单、通知/应用详情入口 | ✅ 已落地（失败自动回退） | `cosui/oppo/OppoIntents.kt` |

> 说明：本分支没有把“流体云胶囊”和“锁屏岛歌词”包装成已经实现——这两项在 ColorOS 上是**白名单/合作制**能力，普通三方包名拿不到。本分支做的是：把系统能读到的数据（MediaSession 元数据、歌词、进度）准备到位，并预留官方 Seedling 接入点。详见 [cosui-docs/ADAPTATION.md](cosui-docs/ADAPTATION.md)。

## 3. 目录

```
app/src/main/java/btm/m/auraplayer/cosui/   # 本分支自有代码（新增，不覆盖上游）
├── CosuiRuntime.kt                          # 唯一入口：attach / onSessionAvailable
├── CosuiSettings.kt                         # 独立 SharedPreferences（aura.cosui）
├── CosuiSkin.kt                             # COUI 主题宿主 + ColorOS 令牌
├── CosuiDevice.kt                           # OPPO/OnePlus/realme + ColorOS 版本识别
├── oppo/
│   ├── OppoFluidCloud.kt                    # 播放快照 + MediaSession extras + 后端接口
│   ├── OppoScreenLyricsController.kt        # 锁屏歌词通知
│   └── OppoIntents.kt                       # 系统设置页跳转（带回退）
├── CosuiMaterial.kt                         # COUI 官方表面色 → Miuix Colors 映射
└── ui/CosuiAppearanceSection.kt             # 外观页内置的 ColorOS 分组（COUI 原生组件）
```

上游文件改动集中在枚举分支与配色映射：24 个 Kotlin 文件、约 190 行插入，不改变既有三套风格的行为（见 [cosui-docs/UPSTREAM_DIFF.md](cosui-docs/UPSTREAM_DIFF.md)）。新增 `AppUiStyle.COSUI` 后，所有穷尽 `when` 都补了 `COSUI` 分支（多数与 Hyper/Material 同臂），因此上游改动这些文件时可能产生**机械冲突**：按“保留上游逻辑 + 把 COSUI 加进同一臂”处理即可。

## 4. 构建

与上游一致：JDK 21、Android SDK 37.2（`platforms;android-37.2`）、NDK/CMake、Gradle Wrapper 9.6.1。

```bash
./gradlew :app:assembleDebug
```

本分支已在 Linux（JDK 21.0.13 + SDK 37.2 + NDK 29.0.13113456 + Build-Tools 37.0.0）真实编译通过，详见 [cosui-docs/CHECKLIST.md](cosui-docs/CHECKLIST.md) 第 0 节。

Windows：

```powershell
.\gradlew.bat :app:assembleDebug
```

- **CI 构建**：push 到 `main`、手动触发、或上游同步成功后自动执行，产物在 Actions 与 `cosui-latest` Release；
- **正式版签名**：仓库 Secrets 已配置 `SIGNING_KEY_BASE64`、`KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`，CI 会同时产出 `-debug.apk` 和已签名 `-release.apk`；最新正式版为 `AuraPlayer-cosui-1.0.2-20261212-1596ce2-release.apk`（SHA-256 `441ae7e9…9aba61d`），签名证书 `CN=auraplayer-cosui`（SHA-256 `c24c9ae5…67c23a`）。签名密钥与口令只保存在维护者本地，不进入仓库。
- 首次安装提示：本分支用自己的签名，和官方包名相同但签名不同，覆盖安装会失败，需要先卸载官方版本。

## 5. 发布到自己的 GitHub（保持 fork 关系）

本分支应当以 **fork** 的形式存在，而不是独立仓库——这样 GitHub 会显示 “forked from ColdP/AuraPlayer”，上游更新也能被 `sync-upstream.yml` 正常拉取。

当前仓库：[yyz0313/auraplayer-cosui](https://github.com/yyz0313/auraplayer-cosui)，已确认 `fork=true`、`parent=ColdP/AuraPlayer`，Actions 已启用（`cosui · 同步上游`、`cosui · 构建` 均为 active）。

```bash
# Token 需要 repo + workflow 权限（要推 .github/workflows）
GH_TOKEN=github_pat_xxx ./tools/cosui/push-to-github.sh
```

脚本做四件事：创建（或复用）`<你的账号>/auraplayer-cosui` fork → 推送 `main` → 把 `origin` 指到 fork、`upstream` 指回 ColdP/AuraPlayer → 打开 fork 的 Actions 并校验 `fork=true`、`parent=ColdP/AuraPlayer`。

手动等价操作：

```bash
git remote set-url origin https://github.com/<你的账号>/auraplayer-cosui.git
git push -u origin main
```

> fork 仓库默认关闭 Actions，首次 push 后到 `Settings → Actions → Enable` 打开，否则定时同步不会跑。

## 6. 已知限制（如实说明）

1. **代码已在本地编译通过，但未经真机运行验证**：Debug / Release 均由 JDK 21.0.13 + SDK 37.2 + NDK 29 实际构建成功（`BUILD SUCCESSFUL`）；UI 观感、播放、锁屏、流体云等运行时行为仍需在 ColorOS 真机上按 [cosui-docs/CHECKLIST.md](cosui-docs/CHECKLIST.md) 第 2 节逐项验证。
2. **流体云媒体胶囊**由系统 `com.oplus.mediacontroller` 按白名单渲染，普通包名不会出现胶囊；要真正出现官方卡片，需要走 OPPO 泛在服务授权 + SeedlingSupportSDK。
3. **锁屏岛歌词**是 ColorOS 16 的合作能力（目前公开的都是酷狗、网易云等），三方无法直接接入；本分支提供的是通用「锁屏歌词通知」。
4. **应用内更新**仍指向上游 `ColdP/auraplayer-updateinfo`，本分支未接管（路线图 R4）。
5. 设置项暂未接入上游的设置搜索索引（`SettingsSearch.kt`），只能从列表点进去（路线图 R5）。

## 7. 许可

上游为 **AGPL-3.0-or-later**，本分支沿用同一许可，修改内容与日期见 [NOTICE-cosui.md](NOTICE-cosui.md)。
COUI-Kit 为 MPL-2.0；ColorOS、OPPO、OnePlus、realme 是 OPPO 的商标，本分支与 OPPO 无隶属或背书关系。

## v0.3.0 关键变更

- 界面风格 `ColorOS 17` 现在真正生效（`normalizeUiStyle` 之前把 `cosui` 回退成 `hyper`）。
- 锁屏岛歌词走 ColorOS 原生通道：本应用把 `MediaMetadata["lyricInfo"]` 写进自己的 MediaSession，
  系统锁屏歌词页 / 锁屏岛 / AOD 直接渲染，不再使用通知或悬浮窗。
- `ColorOS 玻璃` 回归官方玻璃管线；`ColorOS 悬浮导航栏` 可在导航栏材质参数页调节。
- 崩溃自愈：切风格异常退出会自动回退，并在「复制诊断信息」里给出栈。
