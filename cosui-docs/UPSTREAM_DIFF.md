# 与上游的差异（自动生成）

- 上游：`ColdP/AuraPlayer` main @ `f1eaae1`
- 本分支：`401105e`
- 生成时间：`2026-12-12T04:10:26Z`

## 统计

```
 .github/workflows/build-cosui.yml                  | 199 ++++++++++++++++++
 .github/workflows/sync-upstream.yml                | 142 +++++++++++++
 .gitignore                                         |   3 +
 COSUI.md                                           | 116 +++++++++++
 NOTICE-cosui.md                                    |  34 +++
 README.md                                          |   7 +
 app/src/main/AndroidManifest.xml                   |   7 +
 .../main/java/btm/m/auraplayer/AuraApplication.kt  |   2 +
 .../java/btm/m/auraplayer/cosui/CosuiDevice.kt     |  54 +++++
 .../java/btm/m/auraplayer/cosui/CosuiRuntime.kt    |  48 +++++
 .../java/btm/m/auraplayer/cosui/CosuiSettings.kt   |  52 +++++
 .../main/java/btm/m/auraplayer/cosui/CosuiSkin.kt  | 108 ++++++++++
 .../btm/m/auraplayer/cosui/oppo/OppoFluidCloud.kt  | 230 +++++++++++++++++++++
 .../btm/m/auraplayer/cosui/oppo/OppoIntents.kt     |  88 ++++++++
 .../cosui/oppo/OppoScreenLyricsController.kt       | 175 ++++++++++++++++
 .../java/btm/m/auraplayer/data/AuraSettings.kt     |   3 +-
 .../btm/m/auraplayer/data/DesktopWidgetSettings.kt |   2 +
 .../btm/m/auraplayer/playback/PlaybackService.kt   |   2 +
 .../java/btm/m/auraplayer/ui/AppGlassMaterial.kt   |  31 +++
 .../btm/m/auraplayer/ui/AppearanceSettingsPage.kt  |   3 +
 .../java/btm/m/auraplayer/ui/AuraFastScroller.kt   |   2 +-
 .../main/java/btm/m/auraplayer/ui/Components.kt    |   6 +-
 .../btm/m/auraplayer/ui/CustomEffectsVisuals.kt    |   8 +-
 .../m/auraplayer/ui/DesktopWidgetSettingsPage.kt   |   2 +
 .../m/auraplayer/ui/EditableSliderPreference.kt    |   2 +-
 .../java/btm/m/auraplayer/ui/GlassDropdownMenu.kt  |   2 +-
 .../java/btm/m/auraplayer/ui/GlassWindowDialog.kt  |   2 +-
 .../main/java/btm/m/auraplayer/ui/HomeOrderPage.kt |   2 +
 .../btm/m/auraplayer/ui/HomeSidebarPosterSheet.kt  |   2 +-
 .../main/java/btm/m/auraplayer/ui/LibraryPages.kt  |   4 +-
 .../btm/m/auraplayer/ui/MaterialExpressiveTheme.kt |  26 ++-
 .../btm/m/auraplayer/ui/PerformanceMonitorPage.kt  |   1 +
 .../main/java/btm/m/auraplayer/ui/RetroHomePage.kt |   2 +
 .../main/java/btm/m/auraplayer/ui/SettingsPages.kt |   5 +-
 .../btm/m/auraplayer/ui/SoftGlassHeaderTabs.kt     |   2 +-
 .../btm/m/auraplayer/ui/UsbExclusiveVolumeHud.kt   |   1 +
 .../m/auraplayer/ui/navigation/GlassNavigation.kt  |   7 +-
 .../m/auraplayer/ui/navigation/NavigationStyle.kt  |   3 +-
 .../btm/m/auraplayer/widget/WidgetThemeEngine.kt   |  57 +++++
 cosui-docs/ADAPTATION.md                           | 118 +++++++++++
 cosui-docs/CHECKLIST.md                            |  54 +++++
 cosui-docs/SYNC.md                                 |  99 +++++++++
 cosui-docs/UPSTREAM_DIFF.md                        |  80 +++++++
 cosui-docs/VERSION_LEDGER.md                       |  22 ++
 tools/cosui/bootstrap.ps1                          |  61 ++++++
 tools/cosui/bootstrap.sh                           |  25 +++
 tools/cosui/diff-vs-upstream.sh                    |  35 ++++
 tools/cosui/gen-keystore.ps1                       |  57 +++++
 tools/cosui/push-to-github.sh                      |  66 ++++++
 tools/cosui/sync-local.ps1                         |  46 +++++
 tools/cosui/sync-local.sh                          |  22 ++
 51 files changed, 2103 insertions(+), 24 deletions(-)
```

## 文件清单

```
A	.github/workflows/build-cosui.yml
A	.github/workflows/sync-upstream.yml
M	.gitignore
A	COSUI.md
A	NOTICE-cosui.md
M	README.md
M	app/src/main/AndroidManifest.xml
M	app/src/main/java/btm/m/auraplayer/AuraApplication.kt
A	app/src/main/java/btm/m/auraplayer/cosui/CosuiDevice.kt
A	app/src/main/java/btm/m/auraplayer/cosui/CosuiRuntime.kt
A	app/src/main/java/btm/m/auraplayer/cosui/CosuiSettings.kt
A	app/src/main/java/btm/m/auraplayer/cosui/CosuiSkin.kt
A	app/src/main/java/btm/m/auraplayer/cosui/oppo/OppoFluidCloud.kt
A	app/src/main/java/btm/m/auraplayer/cosui/oppo/OppoIntents.kt
A	app/src/main/java/btm/m/auraplayer/cosui/oppo/OppoScreenLyricsController.kt
M	app/src/main/java/btm/m/auraplayer/data/AuraSettings.kt
M	app/src/main/java/btm/m/auraplayer/data/DesktopWidgetSettings.kt
M	app/src/main/java/btm/m/auraplayer/playback/PlaybackService.kt
M	app/src/main/java/btm/m/auraplayer/ui/AppGlassMaterial.kt
M	app/src/main/java/btm/m/auraplayer/ui/AppearanceSettingsPage.kt
M	app/src/main/java/btm/m/auraplayer/ui/AuraFastScroller.kt
M	app/src/main/java/btm/m/auraplayer/ui/Components.kt
M	app/src/main/java/btm/m/auraplayer/ui/CustomEffectsVisuals.kt
M	app/src/main/java/btm/m/auraplayer/ui/DesktopWidgetSettingsPage.kt
M	app/src/main/java/btm/m/auraplayer/ui/EditableSliderPreference.kt
M	app/src/main/java/btm/m/auraplayer/ui/GlassDropdownMenu.kt
M	app/src/main/java/btm/m/auraplayer/ui/GlassWindowDialog.kt
M	app/src/main/java/btm/m/auraplayer/ui/HomeOrderPage.kt
M	app/src/main/java/btm/m/auraplayer/ui/HomeSidebarPosterSheet.kt
M	app/src/main/java/btm/m/auraplayer/ui/LibraryPages.kt
M	app/src/main/java/btm/m/auraplayer/ui/MaterialExpressiveTheme.kt
M	app/src/main/java/btm/m/auraplayer/ui/PerformanceMonitorPage.kt
M	app/src/main/java/btm/m/auraplayer/ui/RetroHomePage.kt
M	app/src/main/java/btm/m/auraplayer/ui/SettingsPages.kt
M	app/src/main/java/btm/m/auraplayer/ui/SoftGlassHeaderTabs.kt
M	app/src/main/java/btm/m/auraplayer/ui/UsbExclusiveVolumeHud.kt
M	app/src/main/java/btm/m/auraplayer/ui/navigation/GlassNavigation.kt
M	app/src/main/java/btm/m/auraplayer/ui/navigation/NavigationStyle.kt
M	app/src/main/java/btm/m/auraplayer/widget/WidgetThemeEngine.kt
A	cosui-docs/ADAPTATION.md
A	cosui-docs/CHECKLIST.md
A	cosui-docs/SYNC.md
A	cosui-docs/UPSTREAM_DIFF.md
A	cosui-docs/VERSION_LEDGER.md
A	tools/cosui/bootstrap.ps1
A	tools/cosui/bootstrap.sh
A	tools/cosui/diff-vs-upstream.sh
A	tools/cosui/gen-keystore.ps1
A	tools/cosui/push-to-github.sh
A	tools/cosui/sync-local.ps1
A	tools/cosui/sync-local.sh
```
