# 版本台账

> 只保留最近 2 个版本；更早记录见 git 历史（`git log --oneline`）。

## v0.1.1 — 2026-12-12

- **内容**
  - 修复首次真实编译暴露的问题：`mutableStateFlow` 工厂 → `MutableStateFlow(...)`；去掉 `OppoScreenLyricsController` 中多余的 `!!`
  - 本机搭好 JDK 21.0.13 + SDK 37.2 + NDK 29 + Build-Tools 37.0.0，`:app:assembleDebug` 真实通过（75 MB Debug APK）
  - 文档补充「已验证 / 未验证」边界：CHECKLIST 新增第 0 节，COSUI.md 更新已知限制
- **验证**：Debug 编译通过；APK 包名/版本/minSdk/targetSdk 与 `cosui` 类均已核对；真机运行与 CI 首跑待验证
- **风险**：无新增依赖、无新增 Gradle 模块，改动仍局限在 `cosui/` 包与 5 个上游文件的 15 行插入

## v0.1.0 — 2026-12-12

- **基线**：上游 `ColdP/AuraPlayer` `main` @ `f1eaae1`（versionName 1.0.2，tag `v1.0.2`）
- **内容**
  - 新建 `auraplayer-cosui` 分支骨架：上游 + 线性适配提交
  - CI：`sync-upstream.yml`（每 6 小时变基 + 冲突建 Issue）、`build-cosui.yml`（Debug/Release 构建 + `cosui-latest` 滚动发布）
  - 适配层入口 `CosuiRuntime`，独立设置 `aura.cosui`
  - COUI：`ProvideCosuiSkin` + ColorOS 17 令牌 + 皮肤开关 + 「套用 ColorOS 蓝」
  - 流体云：`FluidCloudPayload` + MediaSession extras + `FluidCloudBackend` 扩展点
  - 锁屏：`OppoScreenLyricsController`（通用锁屏歌词，默认关闭）
  - 系统：ColorOS 识别、自启动/电池/通知入口、诊断信息复制
  - 文档：COSUI.md、cosui-docs/SYNC.md、cosui-docs/ADAPTATION.md、cosui-docs/CHECKLIST.md
- **验证**：仅静态审查；未在本地编译（环境无 Android SDK/JDK 21），首次 CI 可能需修正
- **风险**：首次 CI 编译结果未知；流体云/锁屏岛受系统白名单限制
