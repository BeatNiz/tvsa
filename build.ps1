param([string]$JavaHome, [string]$AndroidSdk, [string]$SigningDirectory = (Join-Path $env:LOCALAPPDATA 'TVSA\Signing'), [string]$DeliveryDirectory)
$ErrorActionPreference = 'Stop'
if (!$JavaHome) { $JavaHome = $env:JAVA_HOME }
if (!$AndroidSdk) { $AndroidSdk = $env:ANDROID_HOME }
if (!$AndroidSdk) { $AndroidSdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
if (!$JavaHome -or !(Test-Path -LiteralPath (Join-Path $JavaHome 'bin\javac.exe'))) { throw 'Set -JavaHome to a JDK 17 installation.' }
$env:JAVA_HOME = $JavaHome
$env:ANDROID_HOME = $AndroidSdk
$signer = Join-Path $AndroidSdk 'build-tools\36.0.0\apksigner.bat'
$aligner = Join-Path $AndroidSdk 'build-tools\36.0.0\zipalign.exe'
$aapt = Join-Path $AndroidSdk 'build-tools\36.0.0\aapt.exe'
if (!$DeliveryDirectory) {
    $defaultDelivery = Join-Path $env:USERPROFILE "Documents\JDF APK's"
    if (Test-Path -LiteralPath $defaultDelivery -PathType Container) {
        $DeliveryDirectory = $defaultDelivery
    }
}
if ($DeliveryDirectory) {
    $DeliveryDirectory = (Resolve-Path -LiteralPath $DeliveryDirectory).ProviderPath
    if (!(Test-Path -LiteralPath $DeliveryDirectory -PathType Container)) {
        throw 'APK delivery destination must be a directory.'
    }
    $projectDist = Join-Path $PSScriptRoot 'dist'
    if ($DeliveryDirectory.TrimEnd([IO.Path]::DirectorySeparatorChar) -eq $projectDist) {
        throw 'Use a separate directory for the versioned APK copy.'
    }
}
foreach ($name in @('TVSA-release.p12','store-password.txt','legacy-development.keystore','TVSA-development-to-release.lineage')) {
    if (!(Test-Path -LiteralPath (Join-Path $SigningDirectory $name))) { throw "Missing signing file: $name. Restore the signing backup before building." }
}
# Some Android build tools cannot read the Unicode Omega in the source path.
# Use a fresh ASCII staging directory, keeping the authoritative sources here.
$physicalStage = Join-Path $PSScriptRoot 'build\release-stage'
$letter = @('R','S','T','U','V','W','X','Y','Z') | Where-Object { !(Test-Path ($_+':\')) } | Select-Object -First 1
if (!$letter) { throw 'No free drive letter for an ASCII project alias.' }
& subst ($letter+':') $PSScriptRoot
if ($LASTEXITCODE -ne 0) { throw 'Could not map project alias.' }
try {
$stage = $letter+':\build\release-stage'
# Reuse this project's staging directory and Gradle outputs.
if ($stage -match '[^\x00-\x7F]') { throw 'LOCALAPPDATA must be an ASCII path for Android build tools.' }
New-Item -ItemType Directory -Force -Path $stage,(Join-Path $stage 'app') | Out-Null
foreach ($name in @('gradle','gradlew','gradlew.bat','settings.gradle','build.gradle','gradle.properties')) {
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot $name) -Destination $stage -Recurse -Force
}
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'app\src') -Destination (Join-Path $stage 'app') -Recurse -Force
Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'app\build.gradle') -Destination (Join-Path $stage 'app')
[IO.File]::WriteAllText((Join-Path $stage 'local.properties'), 'sdk.dir=' + $AndroidSdk.Replace('\','/').Replace(':','\:') + "`n")
Push-Location $stage
try {
    & .\gradlew.bat --no-daemon assembleRelease lintRelease
    if ($LASTEXITCODE -ne 0) { throw "Build or lint failed. Inspect $stage" }
    $dist = Join-Path $PSScriptRoot 'dist'
    New-Item -ItemType Directory -Force -Path $dist | Out-Null
    $aligned = Join-Path $stage 'TVSA-aligned.apk'
    $signed = Join-Path $stage 'TVSA.apk'
    & $aligner -f -p 4 app/build/outputs/apk/release/app-release-unsigned.apk $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed.' }
    & $signer sign --out $signed --v4-signing-enabled false --rotation-min-sdk-version 28 --lineage (Join-Path $SigningDirectory 'TVSA-development-to-release.lineage') --ks (Join-Path $SigningDirectory 'legacy-development.keystore') --ks-key-alias androiddebugkey --ks-pass pass:android --next-signer --ks (Join-Path $SigningDirectory 'TVSA-release.p12') --ks-key-alias tvsa-release --ks-pass ('file:' + (Join-Path $SigningDirectory 'store-password.txt')) $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    & $signer verify --verbose --print-certs $signed
    if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed.' }
    & $aligner -c -p 4 $signed
    if ($LASTEXITCODE -ne 0) { throw 'Signed APK alignment verification failed.' }
    Copy-Item -LiteralPath $signed -Destination (Join-Path $dist 'TVSA.apk') -Force
    if ($DeliveryDirectory) {
        # Read the version from the signed artifact, through the ASCII staging directory.
        $metadata = & $aapt dump badging TVSA.apk
        if ($LASTEXITCODE -ne 0) { throw 'Could not read signed APK metadata.' }
        $packageLine = $metadata | Where-Object { $_ -like 'package:*' } | Select-Object -First 1
        if ($packageLine -notmatch "^package: name='com\.batvss\.app' versionCode='[0-9]+' versionName='([0-9]+\.[0-9]+\.[0-9]+(?:[-+][A-Za-z0-9.-]+)?)'") {
            throw 'Unexpected TVSA package name or version in signed APK.'
        }
        $deliveryName = "TVSA-$($Matches[1]).apk"
        $deliveryApk = Join-Path $DeliveryDirectory $deliveryName
        $pending = Join-Path $DeliveryDirectory ('.TVSA-' + [Guid]::NewGuid().ToString('N') + '.pending')
        $expectedHash = (Get-FileHash -LiteralPath $signed -Algorithm SHA256).Hash
        try {
            Copy-Item -LiteralPath $signed -Destination $pending
            if ((Get-FileHash -LiteralPath $pending -Algorithm SHA256).Hash -ne $expectedHash) {
                throw 'APK delivery copy failed SHA-256 verification.'
            }
            if ([IO.File]::Exists($deliveryApk)) {
                [IO.File]::Replace($pending, $deliveryApk, [NullString]::Value)
            } else {
                [IO.File]::Move($pending, $deliveryApk)
            }
            if ((Get-FileHash -LiteralPath $deliveryApk -Algorithm SHA256).Hash -ne $expectedHash) {
                throw 'Published APK failed SHA-256 verification.'
            }
        } finally {
            if (Test-Path -LiteralPath $pending -PathType Leaf) { Remove-Item -LiteralPath $pending }
        }
        $oldCopies = Get-ChildItem -LiteralPath $DeliveryDirectory -File | Where-Object {
            $_.Name -ne $deliveryName -and $_.Name -match '^TVSA(?:-[0-9]+\.[0-9]+\.[0-9]+(?:[-+][A-Za-z0-9.-]+)?)?\.apk$'
        }
        foreach ($oldCopy in $oldCopies) { Remove-Item -LiteralPath $oldCopy.FullName }
        Write-Host "Published $deliveryApk (SHA-256 verified)."
    }
    Remove-Item -LiteralPath $aligned,$signed,'app/build/outputs/apk/release/app-release-unsigned.apk'
} finally { Pop-Location }
Write-Host "Build workspace: $stage"
Write-Host 'Created dist/TVSA.apk (signed release; signature and alignment verified).'

} finally { & subst ($letter+':') /D }
