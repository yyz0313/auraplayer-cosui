#Requires -Version 5.1
<#
.SYNOPSIS
  克隆 auraplayer-cosui 并配好 upstream 远端。
.EXAMPLE
  .\bootstrap.ps1 -RepoUrl https://github.com/你的名字/auraplayer-cosui.git
.EXAMPLE
  .\bootstrap.ps1 -RepoUrl https://github.com/你的名字/auraplayer-cosui.git -Build
#>
[CmdletBinding()]
param(
    [string]$RepoUrl = "",
    [string]$Directory = "D:\Projects\auraplayer-cosui",
    [switch]$Build
)

$ErrorActionPreference = "Stop"

if (-not $RepoUrl) {
    $RepoUrl = Read-Host "请输入仓库地址（https://github.com/<你>/auraplayer-cosui.git）"
}

if (-not (Get-Command git -ErrorAction SilentlyContinue)) {
    throw "未找到 git，请先安装 Git for Windows。"
}

if (-not (Test-Path -LiteralPath $Directory)) {
    $parent = Split-Path -Parent $Directory
    if ($parent -and -not (Test-Path -LiteralPath $parent)) {
        New-Item -ItemType Directory -Path $parent -Force | Out-Null
    }
    Write-Host "克隆 $RepoUrl -> $Directory"
    git clone $RepoUrl $Directory
    if ($LASTEXITCODE -ne 0) { throw "克隆失败" }
} else {
    Write-Host "目录已存在，尝试快进更新"
    git -C $Directory pull --ff-only
}

git -C $Directory remote get-url upstream 2>$null | Out-Null
if ($LASTEXITCODE -ne 0) {
    git -C $Directory remote add upstream https://github.com/ColdP/AuraPlayer.git
}
git -C $Directory fetch --no-tags upstream main

Write-Host ""
Write-Host "远端："
git -C $Directory remote -v
Write-Host ""
Write-Host "状态："
git -C $Directory status -sb

if ($Build) {
    Push-Location $Directory
    try {
        Write-Host "构建 Debug APK..."
        .\gradlew.bat :app:assembleDebug
    } finally {
        Pop-Location
    }
}
