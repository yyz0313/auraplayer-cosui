# 版本台账

> 只保留最近 2 个版本；更早记录见 git 历史（`git log --oneline`）。

## v0.3.0 — 2026-12-12

- **修复**
  - `AuraSettings.normalizeUiStyle` 把 `cosui` 归一化回 `hyper`：ColorOS 17 风格此前从未真正生效，选择后落到 Hyper，表现为「没反应」
  - 清掉 `HomeOrderPage` / `RetroHomePage` 的重复 `when` 分支
- **锁屏岛歌词（重做）**
  - 删除通知式方案 `OppoScreenLyricsController`（属"加塞"，且非系统通道）
  - 新增 `LyricInfoPayload` + `CosuiLockScreenLyrics`：把 `MediaMetadata["lyricInfo"]` 写进本应用 MediaSession，由 ColorOS 原生锁屏岛 / 锁屏歌词页 / AOD 渲染
  - 载荷含逐行 `lyric`、逐字 `rawLyric`、`translationLyric`，随翻译源切换重发；同一首歌同一份载荷只写一次
- **材质**
  - `ColorOS 纯色卡片` → `ColorOS 玻璃`：删除三处 `usesCosuiMaterial()` 短路，回归官方 Liquid/Hyper 玻璃管线，只保留 COUI 取色
- **导航栏**
  - `NavigationStyle.COSUI` 纳入 `NavigationMaterialSettings.styles`，材质参数页可调
  - 默认参数按 COUI 观感：blur 240 / opacity 55 / refraction 40 / thickness 120 / highlight 150 / 色散开
- **可靠性**
  - `CosuiCrashGuard`：切风格前写 pending，稳定渲染后确认；若进程中途退出，下次启动自动回退并记录原因
  - 未捕获异常落盘 `filesDir/cosui-last-crash.txt`，「复制诊断信息」带上 `lastGuard` 与 `lastCrash`
- **验证**：`:app:compileDebugKotlin` 通过；真机由用户验证
- **风险**：`replaceMediaItem` 换元数据在部分音源上可能有一次极短重建；若真机出现卡顿需改为仅在新曲入队时写入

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
- **已知问题**：`normalizeUiStyle` 未收录 `cosui`，风格实际落到 Hyper（v0.3.0 已修）
