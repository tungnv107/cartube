param([ValidateSet('Automotive','Phone')][string]$Target = 'Automotive')
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$env:JAVA_HOME = (Get-ChildItem (Join-Path $projectRoot '.tools/jdk') -Directory | Select-Object -First 1).FullName
$env:ANDROID_HOME = Join-Path $projectRoot '.tools/android-sdk'
$env:GRADLE_USER_HOME = Join-Path $projectRoot '.tools/gradle-cache'
$env:ANDROID_USER_HOME = Join-Path $projectRoot '.tools/android-user'
$env:ANDROID_SERIAL = if ($Target -eq 'Phone') {'emulator-5556'} else {'emulator-5554'}
$env:PATH = (Join-Path $env:JAVA_HOME 'bin') + ';' + $env:PATH
$adb = Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe'
$isEmulator = (& $adb -s $env:ANDROID_SERIAL shell getprop ro.kernel.qemu).Trim()
if ($isEmulator -ne '1') { throw 'Tests require the official project emulator, not a physical vehicle/device.' }
if ((& $adb -s $env:ANDROID_SERIAL shell getprop sys.boot_completed).Trim() -ne '1') {throw 'Emulator has not finished booting.'}
Push-Location (Join-Path $projectRoot 'apps/android')
try {
    [string[]]$testTasks = if ($Target -eq 'Phone') {@(':app-mobile:connectedDebugAndroidTest')} else {@(':core-data:connectedDebugAndroidTest', ':app-automotive-video:connectedDebugAndroidTest')}
    $logName = if ($Target -eq 'Phone') {'evidence/mobile-instrumentation.log'} else {'evidence/android-instrumentation.log'}
    & .\gradlew.bat @testTasks --console=plain --daemon --no-parallel --max-workers=2 2>&1 | Tee-Object (Join-Path $projectRoot $logName)
    if ($LASTEXITCODE -ne 0) {throw "Instrumentation failed ($LASTEXITCODE)"}
} finally {Pop-Location}
