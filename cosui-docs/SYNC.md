# 自动同步与构建机制

## 1. 一句话版本

每 6 小时检查一次 `ColdP/AuraPlayer:main`；有新提交就把本仓库 `main` **变基**到上游，推送成功后**自动构建** Debug/Release APK，并更新 `cosui-latest` Release。

## 2. 工作流

| 文件 | 作用 | 触发 |
|---|---|---|
| `.github/workflows/sync-upstream.yml` | 拉上游 → 变基 → 推送；冲突则建 Issue | 定时（`17 */6 * * *`）、手动、`workflow_dispatch` |
| `.github/workflows/build-cosui.yml` | 构建 Debug（可选 Release）→ 上传产物 → 更新 `cosui-latest` | push 到 main、手动、被同步工作流复用调用 |
| `.github/workflows/android.yml` / `release.yml` | 上游自带工作流，保持原样 | 上游逻辑，未改动 |

### 为什么同步后要“显式调用”构建

GitHub 规定：用仓库自带的 `GITHUB_TOKEN` 推送，**不会**再触发 `push` 类工作流（防止递归）。所以同步工作流在变基成功后，用 `workflow_call` 直接调用 `build-cosui.yml`，而不是指望 push 事件。

如果以后配置了个人令牌 `COSUI_SYNC_TOKEN`（PAT），推送会额外触发一次 `push` 构建；两个任务在同一个 `concurrency: cosui-build` 组里，后启动的会取消先启动的，最终只会保留一次构建。

## 3. 同步判定逻辑

```bash
git fetch upstream main
git merge-base --is-ancestor upstream/main HEAD   # HEAD 是否已包含上游最新提交
```

- 成立 → 已同步，跳过（手选“强制构建”时仍会构建）；
- 不成立 → `git rebase upstream/main`；
- 变基成功 → `git push --force-with-lease origin HEAD:main`；
- 变基失败 → `git rebase --abort`，`main` 保持不动，创建 Issue 并列出冲突文件。

`--force-with-lease` 保证只在远端仍是本地认知的提交时才强推，避免覆盖别人刚推的内容。

## 4. 冲突了怎么办

自动同步**不会**替你选“用上游”或“用我的”，因为两种都可能悄悄丢代码。收到 `上游同步冲突：xxxxxxx` 的 Issue 后，本地处理：

```bash
git fetch upstream
git rebase upstream/main
# 按提示解决冲突（通常集中在 COSUI.md 里列出的 5 个 Kotlin 文件）
git add -A
git rebase --continue
git push --force-with-lease origin main
```

推送后 `build-cosui.yml` 会自动跑；也可以在 Actions 里手动运行「cosui · 构建」。

### 冲突高发点与处理原则

| 文件 | 冲突原因 | 处理原则 |
|---|---|---|
| `AuraApplication.kt` | 上游在 `onCreate` 末尾加初始化 | 保留上游新增，把 `CosuiRuntime.attach(this)` 放到最后一行 |
| `PlaybackService.kt` | 上游改 `MediaSession` 构建/销毁流程 | 保留上游逻辑，把 `onSessionAvailable(session)` 放在 session 构建完成后 |
| `MaterialExpressiveTheme.kt` | 上游改主题包裹层级 | `ProvideCosuiSkin` 必须放在 `ProvideAuraCouiTheme` **内层**（内层覆盖外层） |
| `AuraRoot.kt` | 路由/标题表变动 | 把 `cosui_settings` 两行按同样格式加回 |
| `SettingsPages.kt` | 设置列表重排 | 把「ColorOS 适配」入口加回最后一组 |

## 5. 首次配置清单

1. **创建工作流权限**：仓库 `Settings → Actions → General → Workflow permissions` 选 **Read and write**（同步要 push，发布要写 Release）。
2. **允许强推**：如果给 `main` 开了分支保护，需要允许 force push（或对 bot 放行），否则变基后推不上去。
3. **（可选）签名密钥**：`Settings → Secrets and variables → Actions` 添加
   - `SIGNING_KEY_BASE64`：keystore 的 base64（`tools/cosui/gen-keystore.ps1` 会生成）
   - `KEYSTORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD`
4. **（可选）`COSUI_SYNC_TOKEN`**：PAT，只有在你希望“同步提交也由你的账号身份产生”时才需要；不配也能跑。

## 6. 产物与版本

- Actions 产物：`AuraPlayer-cosui-<上游版本>-<UTC 日期>-<提交>-debug.apk`，保留 30 天；
- Release `cosui-latest`：每次构建覆盖更新，包含 APK、`build-info.txt`、`SHA256SUMS.txt`；
- `versionName` / `versionCode` **沿用上游**，不额外改写（避免每次上游发版都制造一处冲突）。因此同日多次构建的 APK 版本号相同，靠文件名区分；
- 想装新构建直接下载覆盖安装即可（同签名下允许同 versionCode 覆盖）。

## 7. 本地手动同步（不想等定时任务）

Windows：

```powershell
.\tools\cosui\sync-local.ps1
```

Linux/macOS：

```bash
./tools/cosui/sync-local.sh
```

脚本等价于：`git fetch upstream && git rebase upstream/main && git push --force-with-lease origin main`。

## 8. 怎么确认同步是健康的

```bash
git log --oneline -5                 # 最上面应是上游最新提交，其后是若干条 cosui 适配提交
git diff upstream/main --stat        # 只应出现 cosui-docs/、cosui/、以及 5 个补丁文件
```

如果 `git diff upstream/main --stat` 里出现大量不相关文件，说明某次冲突解决时把上游内容改掉了，应回退重做该次 rebase。
