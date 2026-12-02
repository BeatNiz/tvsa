param([Parameter(Mandatory=$true)][string]$Serial,[string]$Adb=(Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'))
$ErrorActionPreference='Stop'
# Always target an explicit device. Never infer a target from the first connected device.
& $Adb -s $Serial get-state
if($LASTEXITCODE -ne 0){throw 'Device is not authorized or connected'}
& $Adb -s $Serial shell pm grant com.batvss.app android.permission.WRITE_SECURE_SETTINGS
if($LASTEXITCODE -ne 0){throw 'Authorization failed. Install TVSA 0.8.2 or later first.'}
$result=& $Adb -s $Serial shell dumpsys package com.batvss.app
if(($result -join "`n") -notmatch 'android.permission.WRITE_SECURE_SETTINGS: granted=true'){throw 'Permission could not be verified'}
Write-Host 'Authorization verified. In TVSA Settings enable Apply compatibility at assistant startup (ADB). No reboot or other device changes were made.'
