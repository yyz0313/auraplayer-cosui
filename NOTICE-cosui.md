# 修改声明（AGPL-3.0-or-later）

本仓库（`auraplayer-cosui`）是 **Aura Player** 的修改版本。

- 上游项目：<https://github.com/ColdP/AuraPlayer>
- 上游版权：Copyright (C) ColdP 及 Aura Player 贡献者
- 上游许可：GNU Affero General Public License v3.0 or later（见 `LICENSE`）
- 本修改版本同样以 **AGPL-3.0-or-later** 分发，完整对应源码即本仓库。

## 修改内容（2026-12-12）

| 类型 | 文件 | 说明 |
|---|---|---|
| 新增 | `app/src/main/java/btm/m/auraplayer/cosui/**` | ColorOS 适配层：运行入口、独立设置、COUI 皮肤、设备识别、流体云同步、锁屏歌词、系统设置入口、适配设置页 |
| 新增 | `.github/workflows/sync-upstream.yml` | 上游定时变基与冲突提醒 |
| 新增 | `.github/workflows/build-cosui.yml` | 自动构建与滚动发布 |
| 新增 | `COSUI.md`、`cosui-docs/**`、`tools/cosui/**`、`NOTICE-cosui.md` | 分支说明、同步/适配文档、脚本、本声明 |
| 修改 | `AuraApplication.kt` | `onCreate` 末尾调用 `CosuiRuntime.attach(this)` |
| 修改 | `PlaybackService.kt` | 会话创建/销毁时通知适配层 |
| 修改 | `MaterialExpressiveTheme.kt` | 在 COUI 主题内层加入 `ProvideCosuiSkin` |
| 修改 | `AuraRoot.kt` | 新增 `cosui_settings` 路由与标题 |
| 修改 | `SettingsPages.kt` | 设置列表新增「ColorOS 适配」入口 |
| 修改 | `AndroidManifest.xml` | 新增 `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` 权限与 OPPO 包可见性 |
| 修改 | `README.md` | 顶部加分支说明（正文保持上游内容） |

## 第三方与商标

- COUI-Kit（MPL-2.0）：<https://github.com/ItosEO/COUI-Kit>
- ColorOS、OPPO、OnePlus、realme 是 OPPO 的商标；本分支与 OPPO 无隶属、授权或背书关系。
- 流体云/泛在服务的接入资格、服务标识与审核归 OPPO 所有。

## 无担保

本程序按 AGPL-3.0 第 15、16 条以“现状”提供，不附带任何担保。修改版本由本仓库维护者独立维护，上游作者不对本分支的改动负责。
