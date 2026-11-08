# Seeds Gradle 8.7 into the local Wrapper cache so ./gradlew never hits services.gradle.org.
# Usage (from anywhere):
#   powershell -ExecutionPolicy Bypass -File android/scripts/seed-gradle.ps1
# Optional:
#   powershell -File android/scripts/seed-gradle.ps1 -ZipPath "C:\path\gradle-8.7-bin.zip"

param(
    [string]$ZipPath = ""
)

$ErrorActionPreference = "Stop"

$androidRoot = Split-Path -Parent $PSScriptRoot
$defaultZip = Join-Path $androidRoot "gradle\distributions\gradle-8.7-bin.zip"
$downloadsZip = Join-Path $env:USERPROFILE "Downloads\gradle-8.7-bin.zip"

if (-not $ZipPath) {
    if (Test-Path $defaultZip) { $ZipPath = $defaultZip }
    elseif (Test-Path $downloadsZip) { $ZipPath = $downloadsZip }
    else {
        Write-Error "gradle-8.7-bin.zip پیدا نشد. آن را در Downloads یا android/gradle/distributions بگذارید."
    }
}

if (-not (Test-Path $ZipPath)) {
    Write-Error "Zip not found: $ZipPath"
}

# Hash folder for distributionUrl=https://services.gradle.org/distributions/gradle-8.7-bin.zip
$hashDirName = "bhs2wmbdwecv87pi65oeuq5iu"
$gradleHome = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { Join-Path $env:USERPROFILE ".gradle" }
$dest = Join-Path $gradleHome "wrapper\dists\gradle-8.7-bin\$hashDirName"

New-Item -ItemType Directory -Force -Path $dest | Out-Null
Copy-Item -Force $ZipPath (Join-Path $dest "gradle-8.7-bin.zip")
New-Item -ItemType File -Force -Path (Join-Path $dest "gradle-8.7-bin.zip.ok") | Out-Null

Write-Host "Seeded Gradle 8.7 into:"
Write-Host "  $dest"
Write-Host "Verify:"
Write-Host "  cd `"$androidRoot`""
Write-Host "  .\gradlew.bat --version --offline"
