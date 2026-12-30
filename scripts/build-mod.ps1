param(
    [string]$ModsDir = "",
    [switch]$SkipTests
)

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$jdk = Join-Path $root 'tools\jdk-21'
$java = Join-Path $jdk 'bin\java.exe'

if (-not (Test-Path -LiteralPath $java)) {
    Write-Host "[FAIL] Local JDK 21 not found: $java" -ForegroundColor Red
    Write-Host "       Run 'git lfs install' and 'git lfs pull' in the repository root." -ForegroundColor Yellow
    exit 1
}

$env:JAVA_HOME = $jdk
$env:Path = "$jdk\bin;$env:Path"

$gradleArgs = @('--console=plain', 'build')
if ($SkipTests) {
    $gradleArgs += @('-x', 'test')
}

Push-Location $root
try {
    & (Join-Path $root 'gradlew.bat') @gradleArgs
    if ($LASTEXITCODE -ne 0) {
        Write-Host "[FAIL] Gradle build failed (exit code $LASTEXITCODE)." -ForegroundColor Red
        exit $LASTEXITCODE
    }
} finally {
    Pop-Location
}

$propsPath = Join-Path $root 'gradle.properties'
$props = Get-Content -LiteralPath $propsPath -Raw
$modId = if ($props -match '(?m)^\s*mod_id\s*=\s*(\S+)\s*$') { $Matches[1] } else { throw "mod_id not found in $propsPath" }
$modVersion = if ($props -match '(?m)^\s*mod_version\s*=\s*(\S+)\s*$') { $Matches[1] } else { throw "mod_version not found in $propsPath" }

$jarName = "$modId-$modVersion.jar"
$jarPath = Join-Path $root "build\libs\$jarName"
if (-not (Test-Path -LiteralPath $jarPath)) {
    Write-Host "[FAIL] Built jar not found: $jarPath" -ForegroundColor Red
    exit 1
}

$hash = (Get-FileHash -LiteralPath $jarPath -Algorithm SHA256).Hash
$size = (Get-Item -LiteralPath $jarPath).Length
Write-Host ""
Write-Host "[ OK ] Built: $jarPath" -ForegroundColor Green
Write-Host "       Size: $size bytes | SHA-256: $hash"

if (-not $ModsDir) {
    Write-Host ""
    Write-Host "Copy this single file into the Minecraft 'mods' folder (Create 6.0.10 and Curios 9.5.1 required)."
    Write-Host "Or re-run with -ModsDir '<path to mods folder>' to install it automatically."
    exit 0
}

if (-not (Test-Path -LiteralPath $ModsDir -PathType Container)) {
    Write-Host "[FAIL] Mods folder not found: $ModsDir" -ForegroundColor Red
    exit 1
}

$resolvedModsDir = (Resolve-Path -LiteralPath $ModsDir).Path
Get-ChildItem -LiteralPath $resolvedModsDir -Filter "$modId-*.jar" -File | ForEach-Object {
    Remove-Item -LiteralPath $_.FullName -Force
    Write-Host "Removed old jar: $($_.Name)"
}

$target = Join-Path $resolvedModsDir $jarName
Copy-Item -LiteralPath $jarPath -Destination $target -Force
Write-Host ""
Write-Host "[ OK ] Installed: $target" -ForegroundColor Green
Write-Host "       Restart Minecraft to load the addon."
