# 与上游的差异（自动生成）

- 上游：`ColdP/AuraPlayer` main @ `f1eaae1`
- 本分支：`33f1e03`
- 生成时间：`2026-12-11T21:15:03Z`

## 统计

```
 .github/workflows/build-cosui.yml                  | 199 +++++++++++++++
 .github/workflows/sync-upstream.yml                | 142 +++++++++++
 .gitignore                                         |   3 +
 COSUI.md                                           | 116 +++++++++
 NOTICE-cosui.md                                    |  34 +++
 README.md                                          |   7 +
 app/src/main/AndroidManifest.xml                   |   7 +
 .../main/java/btm/m/auraplayer/AuraApplication.kt  |   2 +
 .../java/btm/m/auraplayer/cosui/CosuiDevice.kt     |  54 ++++
 .../java/btm/m/auraplayer/cosui/CosuiRuntime.kt    |  48 ++++
 .../java/btm/m/auraplayer/cosui/CosuiSettings.kt   |  52 ++++
 .../main/java/btm/m/auraplayer/cosui/CosuiSkin.kt  | 106 ++++++++
 .../btm/m/auraplayer/cosui/oppo/OppoFluidCloud.kt  | 230 +++++++++++++++++
 .../btm/m/auraplayer/cosui/oppo/OppoIntents.kt     |  88 +++++++
 .../cosui/oppo/OppoScreenLyricsController.kt       | 175 +++++++++++++
 .../btm/m/auraplayer/cosui/ui/CosuiSettingsPage.kt | 276 +++++++++++++++++++++
 .../btm/m/auraplayer/playback/PlaybackService.kt   |   2 +
 app/src/main/java/btm/m/auraplayer/ui/AuraRoot.kt  |   2 +
 .../btm/m/auraplayer/ui/MaterialExpressiveTheme.kt |   4 +-
 .../main/java/btm/m/auraplayer/ui/SettingsPages.kt |   4 +
 cosui-docs/ADAPTATION.md                           | 118 +++++++++
 cosui-docs/CHECKLIST.md                            |  53 ++++
 cosui-docs/SYNC.md                                 |  99 ++++++++
 cosui-docs/UPSTREAM_DIFF.md                        |  76 ++++++
 cosui-docs/VERSION_LEDGER.md                       |  21 ++
 tools/cosui/bootstrap.ps1                          |  61 +++++
 tools/cosui/bootstrap.sh                           |  25 ++
 tools/cosui/diff-vs-upstream.sh                    |  35 +++
 tools/cosui/gen-keystore.ps1                       |  57 +++++
 tools/cosui/push-to-github.sh                      |  66 +++++
 tools/cosui/sync-local.ps1                         |  46 ++++
 tools/cosui/sync-local.sh                          |  22 ++
 32 files changed, 2229 insertions(+), 1 deletion(-)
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
A	app/src/main/java/btm/m/auraplayer/cosui/ui/CosuiSettingsPage.kt
M	app/src/main/java/btm/m/auraplayer/playback/PlaybackService.kt
M	app/src/main/java/btm/m/auraplayer/ui/AuraRoot.kt
M	app/src/main/java/btm/m/auraplayer/ui/MaterialExpressiveTheme.kt
M	app/src/main/java/btm/m/auraplayer/ui/SettingsPages.kt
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
