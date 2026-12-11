#Requires -Version 5.1
<#
.SYNOPSIS
  生成用于 GitHub Actions 的 release 签名 keystore，并输出 base64。
.DESCRIPTION
  生成后请把 .jks 和 .base64.txt 都放到安全位置（不要提交到仓库）。
  然后在仓库 Settings -> Secrets and variables -> Actions 添加：
    SIGNING_KEY_BASE64   = .base64.txt 的内容（单行）
    KEYSTORE_PASSWORD    = 生成时输入的 store 密码
    KEY_ALIAS            = Alias
    KEY_PASSWORD         = 生成时输入的 key 密码
.EXAMPLE
  .\gen-keystore.ps1
#>
[CmdletBinding()]
param(
    [string]$Path = "D:\keystores\auraplayer-cosui.jks",
    [string]$Alias = "auraplayer-cosui",
    [string]$DName = "CN=AuraPlayer COSUI, OU=Personal, O=AuraPlayer Fork, L=Shanghai, ST=Shanghai, C=CN"
)

$ErrorActionPreference = "Stop"

if (-not (Get-Command keytool -ErrorAction SilentlyContinue)) {
    throw "未找到 keytool，请安装 JDK 21 并把 bin 目录加入 PATH。"
}

$parent = Split-Path -Parent $Path
if ($parent -and -not (Test-Path -LiteralPath $parent)) {
    New-Item -ItemType Directory -Path $parent -Force | Out-Null
}
if (Test-Path -LiteralPath $Path) {
    throw "目标已存在：$Path（为避免覆盖旧签名，请先手动移走）"
}

Write-Host "生成 keystore：$Path"
& keytool -genkeypair -v `
    -keystore $Path `
    -alias $Alias `
    -keyalg RSA `
    -keysize 4096 `
    -validity 10000 `
    -storetype PKCS12 `
    -dname $DName
if ($LASTEXITCODE -ne 0) { throw "keytool 执行失败" }

$base64Path = "$Path.base64.txt"
[Convert]::ToBase64String([IO.File]::ReadAllBytes($Path)) | Set-Content -LiteralPath $base64Path -NoNewline

Write-Host ""
Write-Host "完成：" -ForegroundColor Green
Write-Host "  keystore : $Path"
Write-Host "  base64   : $base64Path"
Write-Host ""
Write-Host "下一步：把 base64 文件内容填到 GitHub Secret SIGNING_KEY_BASE64；" -ForegroundColor Yellow
Write-Host "store/key 密码填到 KEYSTORE_PASSWORD / KEY_PASSWORD，别名填 KEY_ALIAS。" -ForegroundColor Yellow
Write-Host "这两个文件都不要提交到 git。" -ForegroundColor Yellow
