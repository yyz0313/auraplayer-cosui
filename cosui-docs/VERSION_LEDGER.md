# 版本台账

> 只保留最近 2 个版本；更早记录见 git 历史（`git log --oneline`）。

## v0.1.2 — 2026-12-12

- **内容**
  - 上传 GitHub：[yyz0313/auraplayer-cosui](https://github.com/yyz0313/auraplayer-cosui)，确认 `fork=true`、`parent=ColdP/AuraPlayer`
  - Actions 已启用：`cosui · 同步上游`、`cosui · 构建` 状态 active；推送 `main` 后自动触发首轮构建
  - 新增 `tools/cosui/push-to-github.sh`（创建/复用 fork → 推送 → 修 origin/upstream → 开 Actions → 校验）
- **验证**：远端 8 个提交、`.github/workflows` 五个工作流均已注册；`gh` 校验 fork 关系通过
- **CI 首跑**：`cosui · 构建` 成功（单测 → Debug APK → 上传 Actions 产物 → 更新 `cosui-latest`），产物 SHA256 已与 Release 校验一致
- **已知**：上游自带 `release.yml` 在 fork 上因缺少签名 Secrets 会失败，属预期；本分支的签名走 `build-cosui.yml` 的 Secrets

## v0.1.1 — 2026-12-12

- **内容**
  - 修复首次真实编译暴露的问题：`mutableStateFlow` 工厂 → `MutableStateFlow(...)`；去掉 `OppoScreenLyricsController` 中多余的 `!!`
  - 本机搭好 JDK 21.0.13 + SDK 37.2 + NDK 29 + Build-Tools 37.0.0，`:app:assembleDebug` 真实通过（75 MB Debug APK）
  - 文档补充「已验证 / 未验证」边界：CHECKLIST 新增第 0 节，COSUI.md 更新已知限制
- **验证**：Debug 编译通过；APK 包名/版本/minSdk/targetSdk 与 `cosui` 类均已核对；真机运行与 CI 首跑待验证
- **风险**：无新增依赖、无新增 Gradle 模块，改动仍局限在 `cosui/` 包与 5 个上游文件的 15 行插入
