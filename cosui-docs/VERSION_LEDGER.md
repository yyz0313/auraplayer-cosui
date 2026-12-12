# 版本台账

> 只保留最近 2 个版本；更早记录见 git 历史（`git log --oneline`）。

## v0.2.0 — 2026-12-12

- **内容**
  - `AppUiStyle` 新增 `COSUI`：`主题与颜色 → 界面风格` 出现 `ColorOS 17`
  - 材质新增 `ColorOS 纯色卡片`；导航栏新增 `ColorOS 悬浮导航栏`
  - 桌面小组件新增 `ColorOS 卡片` 样式
  - 外观页内置「ColorOS 适配」分组，删除独立 `CosuiSettingsPage` 与入口
  - COSUI 风格下「ColorOS 适配」分组改用 COUI-Kit 原生 `Group/Item/Divider/Switch`
  - 表面色对齐 COUI-Kit `CouiPresets`；品牌蓝改为 COUI 官方 `#0080FF`
  - 新增 Release 签名密钥并写入仓库 Secrets，CI 可产出已签名正式版
- **验证**：`:app:compileDebugKotlin`、`:app:assembleDebug` 通过；穷尽 `when` 全部补齐；签名 Secrets 已确认存在
- **风险**：UI 枚举扩散到 24 个上游文件，上游改这些文件时可能产生机械冲突；真机观感待用户验证

## v0.1.2 — 2026-12-12

- **内容**
  - 上传 GitHub：[yyz0313/auraplayer-cosui](https://github.com/yyz0313/auraplayer-cosui)，确认 `fork=true`、`parent=ColdP/AuraPlayer`
  - Actions 已启用；新增 `tools/cosui/push-to-github.sh`
- **验证**：远端 8 个提交、5 个工作流已注册；CI 首跑成功，`cosui-latest` Release 已更新
- **已知**：上游 `release.yml` 缺签名 Secrets 会失败，属预期

