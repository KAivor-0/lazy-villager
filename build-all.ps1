# Builds Lazy Villager for every Minecraft version in versions/ and copies the jars to dist/.
# Usage:  .\build-all.ps1          (build only)
#         .\build-all.ps1 -Test    (also run the game tests on both loaders)
param([switch]$Test)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
# Antivirus HTTPS scanning (e.g. Avast) breaks Java downloads without this
$env:JAVA_OPTS = '-Djavax.net.ssl.trustStoreType=Windows-ROOT'

$versions = Get-ChildItem versions -Filter *.properties | ForEach-Object { $_.BaseName }
New-Item -ItemType Directory -Force dist | Out-Null
$failed = @()
foreach ($mc in $versions) {
    Write-Host "=== Minecraft $mc ===" -ForegroundColor Cyan
    $tasks = @('build')
    if ($Test) { $tasks += ':fabric:runGameTest', ':neoforge:runGameTestServer' }
    & .\gradlew.bat @tasks "-Pmc=$mc" --console=plain
    if ($LASTEXITCODE -ne 0) { $failed += $mc; continue }
    Get-ChildItem "fabric/build/$mc/libs", "neoforge/build/$mc/libs" -Filter *.jar |
        Where-Object { $_.Name -notlike '*-sources.jar' } |
        Copy-Item -Destination dist -Force
}
Get-ChildItem dist -Filter *.jar | ForEach-Object { $_.Name }
if ($failed) { Write-Host "FAILED: $($failed -join ', ')" -ForegroundColor Red; exit 1 }
Write-Host "All versions built." -ForegroundColor Green
