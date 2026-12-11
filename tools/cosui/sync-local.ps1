#Requires -Version 5.1
<#
.SYNOPSIS
  本地手动同步上游（等价于 CI 的变基逻辑）。
.EXAMPLE
  .\sync-local.ps1
.EXAMPLE
  .\sync-local.ps1 -NoPush
#>
[CmdletBinding()]
param(
    [switch]$NoPush
)

$ErrorActionPreference = "Stop"

git fetch --no-tags upstream main
if ($LASTEXITCODE -ne 0) { throw "拉取上游失败，检查是否已配置 upstream 远端" }

git merge-base --is-ancestor upstream/main HEAD
if ($LASTEXITCODE -eq 0) {
    Write-Host "已包含上游最新提交，无需变基。"
    exit 0
}

Write-Host "变基到 upstream/main ..."
git rebase upstream/main
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "出现冲突，冲突文件：" -ForegroundColor Yellow
    git diff --name-only --diff-filter=U
    Write-Host ""
    Write-Host "按 cosui-docs/SYNC.md 的“冲突高发点”逐个解决后执行：" -ForegroundColor Yellow
    Write-Host "  git add -A"
    Write-Host "  git rebase --continue"
    exit 1
}

if ($NoPush) {
    Write-Host "变基完成（未推送）。"
    exit 0
}

git push --force-with-lease origin HEAD:main
if ($LASTEXITCODE -ne 0) { throw "推送失败：检查分支保护是否允许强推" }
Write-Host "已同步并推送。"
