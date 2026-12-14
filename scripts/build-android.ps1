param([switch]$SkipLint)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$jdk = Get-ChildItem (Join-Path $projectRoot '.tools/jdk') -Directory -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
if (-not $env:JAVA_HOME) { throw 'JDK 17 required. Set JAVA_HOME.' }
if (Test-Path (Join-Path $projectRoot '.tools/android-sdk')) { $env:ANDROID_HOME = Join-Path $projectRoot '.tools/android-sdk' }
$env:GRADLE_USER_HOME = Join-Path $projectRoot '.tools/gradle-cache'
$env:ANDROID_USER_HOME = Join-Path $projectRoot '.tools/android-user'
$env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH
Push-Location (Join-Path $projectRoot 'apps/android')
try {
    $tasks = @(':core-model:test', ':core-safety:test', ':android-auto-adapter:test', ':app-mobile:assembleDebug', ':app-automotive-video:assembleDebug', ':core-data:assembleDebugAndroidTest', ':app-mobile:assembleDebugAndroidTest', ':app-automotive-video:assembleDebugAndroidTest')
    if (-not $SkipLint) { $tasks += @(':app-mobile:lintDebug', ':app-automotive-video:lintDebug') }
    & .\gradlew.bat @tasks --console=plain --no-daemon --no-parallel --max-workers=2 2>&1 | Tee-Object (Join-Path $projectRoot 'evidence/android-build.log')
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit $LASTEXITCODE" }
} finally { Pop-Location }
