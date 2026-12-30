<#
.SYNOPSIS
    打包本地三端源码（排除 node_modules/target/dist/.git/logs/deploy/.env），生成供 deploy.sh local 使用的 tar.gz。
.EXAMPLE
    .\scripts\package-local.ps1
#>
param(
    [string]$WorkspaceRoot = "F:\workplace\project\myself",
    [string]$OutputDir = "$PSScriptRoot\..\dist-packages"
)

$ErrorActionPreference = "Stop"

$BackendDir = Join-Path $WorkspaceRoot "backend\alex_miaosha"
$FrontDir   = Join-Path $WorkspaceRoot "frontend\alex_miaosha_front"
$MobileDir  = Join-Path $WorkspaceRoot "frontend\alex_miaosha_mobile"

foreach ($d in @($BackendDir, $FrontDir, $MobileDir)) {
    if (-not (Test-Path $d)) {
        throw "未找到源码目录: $d"
    }
}

New-Item -ItemType Directory -Force -Path $OutputDir | Out-Null
$Timestamp = Get-Date -Format "yyyyMMdd_HHmmss"
$StageDir  = Join-Path $env:TEMP "alex_miaosha_pkg_$Timestamp"
$TarPath   = Join-Path (Resolve-Path $OutputDir) "alex_miaosha_src_$Timestamp.tar.gz"

$ExcludeDirs = @("node_modules", "target", "dist", ".git", "logs", ".idea", "reports", "screenshots", ".rendered")

try {
    foreach ($pair in @(
        @{ Name = "backend"; Path = $BackendDir },
        @{ Name = "front";   Path = $FrontDir },
        @{ Name = "mobile";  Path = $MobileDir }
    )) {
        $dst = Join-Path $StageDir $pair.Name
        New-Item -ItemType Directory -Force -Path $dst | Out-Null
        Write-Host "[INFO] 同步 $($pair.Name) -> $dst"
        & robocopy $pair.Path $dst /E /XD @ExcludeDirs /XF ".env" "*.log" "*.tar.gz" /NFL /NDL /NJH /NJS /NC /NS | Out-Null
        if ($LASTEXITCODE -ge 8) {
            throw "robocopy 失败 ($($pair.Name)), exit code=$LASTEXITCODE"
        }
    }

    Write-Host "[INFO] 打包生成 $TarPath ..."
    Push-Location $StageDir
    try {
        & tar -czf $TarPath backend front mobile
        if ($LASTEXITCODE -ne 0) { throw "tar 打包失败" }
    } finally {
        Pop-Location
    }
    Write-Host "[OK] 本地源码包已生成: $TarPath"
} finally {
    if (Test-Path $StageDir) {
        Remove-Item -Recurse -Force $StageDir
    }
}
