param([int]$TimeoutSeconds = 60, [switch]$All, [string]$Package = 'dev.hackkeys')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$imeId = "$Package/dev.hackkeys.ime.HackIme"
$testRunner = "$Package.test/android.test.InstrumentationTestRunner"
$originalIme = (& adb shell settings get secure default_input_method).Trim()
if ($originalIme.StartsWith($imeId, [StringComparison]::OrdinalIgnoreCase)) {
    # An earlier run or a manual session left the test IME selected. Restoring it
    # would leave the phone on the test keyboard, so fall back to the system one.
    $available = @(& adb shell ime list -s) -split "`r?`n" | ForEach-Object { $_.Trim() } | Where-Object { $_ }
    $originalIme = @($available | Where-Object { $_ -match 'inputmethod\.latin' })[0]
    if (-not $originalIme) { $originalIme = @($available | Where-Object { $_ -ne $imeId })[0] }
    if (-not $originalIme) { throw 'No replacement IME available to restore after the test run.' }
}
$previous = Get-Content (Join-Path $root 'audit-instrumentation-device.txt')
$started = @($previous | Select-String '^INSTRUMENTATION_STATUS: test=(.+)$' | ForEach-Object { $_.Matches[0].Groups[1].Value } | Select-Object -Unique)
$tests = foreach ($file in Get-ChildItem (Join-Path $root 'app/src/androidTest/java/dev/hackkeys') -Filter '*Test.kt') {
    foreach ($match in (Select-String -Path $file.FullName -Pattern 'fun (test\w+)\(')) {
        $name = $match.Matches[0].Groups[1].Value
        if (($All -or $name -notin $started) -and $name -ne 'test12JoinedEmojiDeletion') {
            "dev.hackkeys.$($file.BaseName)#$name"
        }
    }
}
$dir = Join-Path $root 'build/device-resume'
New-Item -ItemType Directory -Force $dir | Out-Null
$summary = Join-Path $root 'audit-device-resume.txt'
"Remaining=$(@($tests).Count) TimeoutSeconds=$TimeoutSeconds Deferred=test12JoinedEmojiDeletion" | Set-Content $summary
try {
    & adb shell ime enable $imeId
    # The suite runs for minutes; a dozing or locked phone cannot show an IME,
    # which looks exactly like a keyboard bug. Keep the display awake.
    $originalStayOn = (& adb shell settings get global stay_on_while_plugged_in).Trim()
    & adb shell svc power stayon true | Out-Null
    & adb shell input keyevent KEYCODE_WAKEUP | Out-Null
    & adb shell wm dismiss-keyguard | Out-Null
    $index = 0
    foreach ($test in $tests) {
        $index++
        & adb shell input keyevent KEYCODE_WAKEUP | Out-Null
        & adb shell wm dismiss-keyguard | Out-Null
        & adb shell ime set $imeId | Out-Null
        $out = Join-Path $dir "$index.txt"
        $err = Join-Path $dir "$index.err.txt"
        "START $index/$(@($tests).Count) $test" | Add-Content $summary
        $process = Start-Process -FilePath 'adb' -ArgumentList @('shell','am','instrument','-w','-r','-e','class',$test,$testRunner) -PassThru -NoNewWindow -RedirectStandardOutput $out -RedirectStandardError $err
        if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
            & adb shell am force-stop $Package
            if (-not $process.WaitForExit(5000)) { $process.Kill() }
            "RESULT $index/$(@($tests).Count) TIMEOUT $test" | Add-Content $summary
        } else {
            $text = Get-Content $out -Raw
            $status = if ($text -match 'INSTRUMENTATION_STATUS_CODE: 0\s' -and $text -notmatch 'INSTRUMENTATION_STATUS_CODE: -[12]') { 'PASS' } else { 'FAIL' }
            "RESULT $index/$(@($tests).Count) $status $test" | Add-Content $summary
        }
    }
} finally {
    & adb shell ime set $originalIme
    if ($originalStayOn -ne '') { & adb shell settings put global stay_on_while_plugged_in $originalStayOn | Out-Null }
    'RUN FINISHED; original IME restored' | Add-Content $summary
}
Get-Content $summary
