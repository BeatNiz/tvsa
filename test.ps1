param([string]$JavaHome=$env:JAVA_HOME)
$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
 New-Item -ItemType Directory -Force build/jvm-tests | Out-Null
 & (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 -d build/jvm-tests app/src/main/java/com/batvss/app/Selector.java app/src/main/java/com/batvss/app/LogStore.java tests/stubs/android/content/Context.java tests/SelectorTest.java tests/LogStoreTest.java app/src/main/java/com/batvss/app/PromptRetry.java tests/PromptRetryTest.java app/src/main/java/com/batvss/app/ProtectionPolicy.java tests/ProtectionPolicyTest.java app/src/main/java/com/batvss/app/NetworkWatch.java tests/NetworkWatchTest.java tests/stubs/android/os/SystemClock.java tests/stubs/android/net/Network.java tests/stubs/android/net/NetworkCapabilities.java tests/stubs/android/net/ConnectivityManager.java
 if($LASTEXITCODE -ne 0){throw 'Test compilation failed'}
 & (Join-Path $JavaHome 'bin/javac.exe') -encoding UTF-8 -d build/jvm-tests app/src/main/java/com/batvss/app/ManualActionPolicy.java tests/ManualActionPolicyTest.java app/src/main/java/com/batvss/app/CompatibilityPolicy.java tests/CompatibilityPolicyTest.java app/src/main/java/com/batvss/app/ShortcutKeys.java tests/ShortcutKeysTest.java app/src/main/java/com/batvss/app/ResumePolicy.java tests/ResumePolicyTest.java
 if($LASTEXITCODE -ne 0){throw 'Manual action test compilation failed'}
 foreach($test in @('SelectorTest','LogStoreTest','PromptRetryTest','ProtectionPolicyTest','NetworkWatchTest','ManualActionPolicyTest','CompatibilityPolicyTest','ShortcutKeysTest','ResumePolicyTest')) {
  & (Join-Path $JavaHome 'bin/java.exe') -cp build/jvm-tests "com.batvss.app.$test"
  if($LASTEXITCODE -ne 0){throw "$test failed"}
 }
} finally { Pop-Location }
