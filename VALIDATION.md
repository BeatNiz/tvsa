# BATVSS 0.2.0 — Jupiter edition validation

Date: 2026-11-12. Samsung SM-A165M, Android 16. Times below are device local time (America/Mexico_City).

## Design

JDF Solutions public website, logo and CSS were inspected. The interface now uses peach/orange/ink, serif headings, rounded buttons and status/permission cards. JDF's logo and site link appear in the header. The global adaptive icon is an original banded Jupiter with a B/sharing badge; the notification icon is also planetary. SVG and PNG masters are in branding. App text is English; Android settings and date formatting follow device locale.

## Permissions and settings applied

- BATVSS accessibility service: enabled interactively.
- Notification listener: enabled interactively.
- Display over other apps: enabled interactively.
- Notification permission: allowed.
- Battery exemption: granted; Samsung Battery shows Unrestricted. Android device-idle whitelist includes BATVSS.
- BATVSS unused-app management: off/disabled in Settings.
- Host notifications: allowed; battery Unrestricted and idle whitelist verified. Host unused-app permission removal switched off.
- Resume after device restart: enabled (default true).
- The Automate flow AutoTVScreenShare-G-Mod was explicitly stopped before testing and verified still stopped after the reboot. It was not deleted.

## Real screen sharing — passed

18:49:20: BATVSS logged "Confirmed a recognized TeamViewer screen-sharing request". Android media_projection showed TeamViewer Host as active TYPE_SCREEN_CAPTURE / full display. No manual click was sent to the screen-sharing button.

## Physical restart — passed

The Samsung was rebooted. No commands to launch BATVSS or Host were issued during the boot verification, and their interfaces were not manually opened.

- 18:50:27: accessibility service connected.
- 18:50:31: notification listener connected.
- 18:50:42: BATVSS receiver logged BOOT_COMPLETED and started MonitorService in the foreground.
- 18:50:44: Host service notification initially missing.
- 18:51:15: Host foreground-service notification detected; NetworkServiceHost active, PID 9785.
- 18:51:28: BATVSS accepted another TeamViewer screen-sharing request after restart. Android confirmed active projection again.

Host started before BATVSS needed to issue a launch request. This proves both apps were running again without manual launch, and that BATVSS accepted a post-reboot capture request. It does NOT prove a forced-stop recovery of Host by BATVSS. That test remains separate. The apps were opened only after these observations to inspect final UI/state.

## Build and automated checks

- build.ps1: assembleDebug + lintDebug successful, zero lint errors. Development APK with Android debug signature.
- 17 selector checks passed, including languages/IDs, unrelated dialogs and ambiguous/invalid remote XPath.
- 4,000 Unicode log writes passed per-write 128 KiB file and 256 KiB combined limits, rotation, newest-event retention and clear.
- Final UI and icon inspected on the Samsung. Encoding artifacts found during styling were corrected before the successful sharing/reboot tests.

## Remaining scope

Long-duration/Doze testing, forced Host recovery, authenticated ntfy support, remote update reception, additional OEMs and Android versions, and production signing/distribution review remain pending. Existing ntfy read-only configuration is retained. Timing and background launch behavior remain subject to Android/OEM restrictions. Force-stop of BATVSS prevents autonomous restart until the user opens it again.

The final state is BATVSS running, Host running, Automate flow stopped. Debug APK and authoritative sources are in this BATVSS directory. Global icons are in branding and Android resources. Build staging remains under LOCALAPPDATA/BATVSSBuild for Unicode path compatibility.

APK SHA-256:
26C7976A80976C40C82DAAB814FB8D34BABDC996B01DC7BC836E8E4FDCAC1FAE

## 0.2.1 naming update
Visible app name changed to B-ATVSS throughout app labels, UI and notifications. Expanded subtitle removed. Package identity and stored settings preserved. Build/lint passed; installed update on Samsung and verified launcher label. Earlier functional tests apply to 0.2.0; this update changes names only.

## 0.3.0 appearance update

Added persisted System / Light / Dark selection. Build and lint passed. On Samsung: explicit Light rendered light while Android was dark; explicit Dark remained dark after switching Android to light; System changed from light to dark with Android. Reopening the activity preserved System. Original Android night mode (yes) was restored. Monitoring remained enabled and foreground. App left in System mode. No new reboot or screen-sharing test was needed for this UI-only change.


## 0.3.1 — User-supplied global icon (2026-11-12)
- Original PNG preserved byte-for-byte in app_logo.png; shared by header and adaptive launcher icon.
- Proportional 18% foreground insets and navy background verified visually in Samsung app settings; full planet and checkmark remain visible within the Android mask.
- assembleDebug and lintDebug passed. APK update installed successfully on RF8YA044AZB.
- Monitor foreground service, accessibility service and notification listener remained available after update. No new capture/reboot test required for this resource-only change.


## 0.4.0 — Settings and diagnostics (2026-11-12)
- assembleDebug and lintDebug passed; 17 selector checks and 4000 Unicode log writes passed.
- Samsung: Settings gear navigation, native appearance dialog, Light/System selection with Settings retained, Android Back to dashboard, clear-log cancellation and system document export verified.
- Exported diagnostics file contained 4858 bytes including service/permission state and event logs. No topic or screen contents included.
- Existing enabled state and permissions retained after APK replacement. Monitoring and Host service signal observed active.
- Remote configuration now uses a revision guard to discard stale in-flight responses after settings changes. Retry delay resets when configuration changes. These race paths were code-reviewed, not exercised against a controlled delayed server.
- No new reboot or capture acceptance test in this UI/diagnostics iteration; earlier device validations remain historical evidence.


## 0.4.1 — Branded startup
- Dedicated native launch theme: navy window and complete Jupiter logo, with a 180 ms exit fade on Android 12+. Legacy Android uses a gradient/logo window drawable. No artificial startup delay.
- Build and lint passed. Installed on Samsung; video frame verified the full logo and navy background during launch. Monitoring, accessibility and notification services remained active. Legacy rendering was compiled but not device-tested.
- Startup branding is navy in all appearance modes; the main interface retains its saved Light/Dark/System choice.


## 0.4.2 — Subtle container styling
- Buttons use rounded rectangular gradient surfaces, thin warm borders, native ripple feedback and light elevation. Wrap-content height preserves larger text.
- Status and permission/diagnostic panels have subtle depth; status includes a slim accent. Topic input has a persistent label, rounded container and focused border.
- Build/lint passed. Installed and visually checked in Light and System/dark on Samsung; input focus checked without changing the saved topic. Restored System appearance. No automation behavior changes.


## 0.5.0 — Dashboard layout
- Native drawn backdrop, compact status/action card, readiness summary and paired quick actions.
- Samsung: checked Light and System/dark, Settings navigation, Pause stopping MonitorService, and Start bringing it back. Restored running state. Native dialogs and existing setup are retained.
- Status headline and explanation use the same current permission snapshot to avoid contradictory messages from older monitor text.
- No new capture/reboot test; these background behaviors were not changed.
- Final assembleDebug/lintDebug passed. APK installed; foreground monitor, accessibility service and notification listener confirmed active. System appearance restored.


## 0.6.0 — Reliability review
- Build/lint passed; 17 selector checks, 4000 bounded Unicode log writes, and retry-gate checks passed (cooldown, three-attempt ceiling, new-window reset, explicit reset).
- Installed on Samsung RF8YA044AZB preserving settings. Fresh remote connection test requested; outcome pending.
- Notification rebind and missing-Host recovery refinements are compiled/code-reviewed; their failure paths have not yet been induced on the device. No claim that remote black/white video is automatically detected or repaired.

- 0.6.0 real connection: confirmation sent 19:44:39, dialog left foreground 19:44:41; ADB showed a new Host MediaProjection with waitingForConsent=false. User confirmed immediate connection with normal image. ADB observation is test evidence, not an app capability.


## 0.6.1 — Observe-only mode
- Build/lint passed. Installed on Samsung. Diagnostic-only toggle verified.
- Fresh remote request: exactly one observation logged at 19:48:34; no automatic click. At 19:49:29 the same dialog was still visible and the event count remained one.
- Test completed by manually accepting the dialog through ADB tap. This was NOT an automatic acceptance. Android then showed Host projection active without pending consent.
- Automatic assistance restored at 19:49:30. Existing session remained active.
- Manual symptom-report deduplication was code-reviewed, not tested by injecting a false real-world incident. Notification-rebind and locked/missing-Host recovery paths still require fault-injection/device coverage.


## 0.6.2 — Header and motion
- Final build/lint passed. Installed on Samsung; header and control labels inspected in Light and System/dark, Settings/Back and theme navigation exercised. System preference restored. Monitor remains foreground with both supporting services connected.
- Motion-disable branch reviewed in code; system animator setting was not changed during this check. Automation logic unchanged.


## TVSA 0.7.0 — Branding and spacing
- Build/lint passed. Visible names renamed to TVSA across manifest, services, notifications, UI and exports; package and preferences retained.
- Exact supplied B-TVSP wordmark used unchanged in a compact header. JDF label, Jupiter edition title and decorative planet removed from the header.
- Installed on Samsung and visually verified. Foreground monitor and supporting services remain connected.


## TVSA 0.7.1 — Corrected wordmark
- Built-in image_gen changed the supplied B-TVSP wordmark to B-TVSA. Output inspected; RGBA alpha range 0–255. Original preserved.
- Restored the original Jupiter icon to the left of the corrected wordmark in the native header. Global Android app name remains TVSA as previously requested.
- Build/lint passed, installed on Samsung, header screenshot verified and foreground/accessibility/notification services confirmed active.


## 0.7.2 — Header proportions
Larger Jupiter logo (72 × 80dp), smaller wordmark area and balanced margins. Build/lint passed; installed and visually verified on Samsung. Automation behavior unchanged.

## 0.7.3 — Circular settings control
Replaced the header Settings label/button with a 48dp circular icon button. Accessibility label and tooltip retained; settings uses the same circular control for Back. Build/lint passed; installed and visually verified on Samsung. Automation behavior unchanged.

## 0.7.4 — Unified header logo
Removed the extra planet-to-wordmark margin and aligned the scaled wordmark to the left of its available area, vertically centered. Spare header width stays toward Settings, preserving the artwork aspect ratio. Build/lint passed; installed and visually verified on Samsung.

## 0.7.5 — Signed release distribution
Release build/lint passed. zipalign and apksigner verified the final TVSA.apk (v2/v3, RSA 3072). Release certificate SHA-256: 3c2e73d22a378ea1b6d82cabd6dd82412a9615d15ffe31d7d3fa0624476b6cf2. Signing key, password, original key and rotation lineage backed up in G:\puntodoc\Jupiter\TVSA-signing; all six files matched SHA-256 checks. Samsung update installed successfully over 0.7.4 without uninstalling; package reports versionCode 18, v3 signature history and no DEBUGGABLE flag. Foreground monitor, accessibility and notification services remain active. build.ps1 now produces signed release TVSA.apk by default. New installation on a second device has not been tested.

### Signed 0.7.5 reboot check
Physical Samsung reboot via adb. No app was manually opened and no unlock command was sent. BOOT completed; TVSA accessibility/listener reconnected and foreground MonitorService started at 20:50:58. Host BootReceiver started its process at 20:51:31; TVSA uid 10221 requested HostActivity at 20:51:32, followed by foreground NetworkServiceHost. Both services confirmed active. No AndroidRuntime crash observed. Fresh remote connection requested; result pending.

User reported the pre-reboot TeamViewer session stayed at reconnecting and then closed despite Host restarting. Automatic recovery of the existing remote session did not succeed. A fresh connection is still pending; service startup must not be equated with session recovery.

Fresh post-reboot connection: user confirmed automatic acceptance and normal remote image with signed 0.7.5. TVSA and Host started without manual app launches. Previous session reconnection failed, but a new connection works.

## 0.7.6 — Faster startup monitoring
Accessibility reconnection attempts to resume an enabled assistant when resume is on and the monitor is inactive. Monitor checks immediately then every 5 seconds for its first minute, returning to 30-second checks afterward. Initial launch gate reduced to 5 seconds; two missing observations, unknown-state guard, permissions, lock guard and progressive retry limits retained. Remote polling waits until after the first minute so network timeouts do not delay startup checks; stored selectors remain available. Existing JVM tests, release build/lint, alignment and signature verification passed. Signed with the existing release certificate; copied to APK's/TVSA.apk and copy hash verified. Not yet installed or reboot-tested on the Samsung; no measured startup improvement or reconnection guarantee claimed.

### 2026-11-13 — Granted permission skipping
Verified installed 0.7.6 on Samsung: Review setup immediately displayed step 6/7 (Manufacturer startup settings), skipping already granted accessibility, notification access, overlay, battery exemption and notification permission. Closed the wizard without changing permissions. Code also rechecks grants after returning from Settings and after the notification permission result. Manufacturer startup settings and the combined Host settings review remain manual; they are not fully observable as a single permission.

## 0.7.7 — Avoid bringing an active Host forward
Host session notification channel explicitly recognized, alongside foreground-service and general service notifications. A recently observed service disappearing for less than 15 seconds is treated as unknown; recovery remains blocked for unknown state. Host state is rechecked immediately before launch. Existing JVM tests, release build/lint and signature verification passed. Installed on Samsung. Host foreground service running while launcher stayed focused across a 35-second observation; no HostActivity START entry during that interval. Notification-gap fault injection not performed. APK copied to APK's/TVSA.apk.

## 0.8.0 — USSD protection and network-aware recovery (2026-11-15)
Implemented conservative phone-package detection (default dialer plus Android/Google/Samsung packages), 30-second automatic grace and boot-scoped monotonic manual timers for 2/5/15 minutes. Both Host recovery and confirmation actions check protection, including a final pre-action check. USSD codes/results are not logged or submitted. Network callbacks track default-network validation, ignore stale networks and require 10-second stability before recovery; network logs are aggregated and bounded. ntfy moved to a separate serial worker. Existing selector/retry/log tests passed, plus 21 protection policy checks and 16 network lifecycle checks (handover, stale callback, validation loss, offline, shutdown and registration failure). Final release build/lint, alignment and v2/v3 signatures passed with existing production certificate. Version 0.8.0/code21, non-debuggable. APK SHA-256: 397F7951E9D7AF47C0FE381EB7CB8AE798802FB49D08FF1F62D427A49E3C4BB2. Project dist, outputs and APK's copies matched. No ADB device attached; actual UI, manual timer persistence under Android process recreation, USSD on Samsung A-series mobile data, physical network handover, and post-reboot behavior remain device-validation tasks. No claim of uninterrupted TeamViewer or carrier USSD service.

### 2026-11-15 — Samsung USSD device validation
Installed signed 0.8.0/code21 on SM-A165M without clearing settings. Manual 2-minute protection displayed correctly and expired automatically back to Watching for requests. Automatic detection activated after opening Samsung dialer, stayed active with a real com.android.phone USSD response visible, and returned to ready after leaving phone UI and the grace period. Two user-authorized *133# balance-only queries were sent (one with manual protection, one automatic only); responses arrived, no menu choice or purchase was submitted, and dialogs were cancelled manually. TeamViewer MediaProjection retained the same start token and virtual display with no pending consent throughout; user confirmed normal image/control for the manual Wi-Fi test. No TVSA-triggered HostActivity start found in the test interval. Existing session was preserved; a missing-Host recovery fault and a new sharing request while protected were not induced. User confirmed no active mobile-data package, so Wi-Fi remained enabled and cellular reconnection testing was not performed. Settings switch visually verified enabled; code defaults ussdAuto to true for fresh installs and preserves saved preference on upgrades. Diagnostic-only mode is off.

## 0.8.1 — Optional manual support (2026-11-15)

- Existing JVM suites passed, plus 21 checks for manual-session/choice expiry, clock reversal, package scope, button eligibility and changed-window/package/fingerprint rejection. Release build, lint, zipalign and v2/v3 signing passed with the existing production key. Version code 22; no DEBUGGABLE flag.
- Installed the signed release on Samsung SM-A165M, Android 16. Native compatibility dialog correctly read Developer options and the screen-share setting as ON, and Find and enable skipped it without changing it.
- For the OFF-to-ON check, the exact option was temporarily disabled through the visible Samsung Developer-options UI. TVSA then found its Spanish title from the Settings app's own resources, identified its switch and enabled it. UI and an independent ADB read both confirmed value 1 afterward, restoring the original state. No shell settings-write command or privileged grant was used. Samsung's inaccessible child-node gaps and nested scrolling containers were handled during this test. Other OEM Settings layouts and missing-resource cases remain untested.
- The final helper build read a TVSA native dialog and executed its selected Close action once; the original dialog visibly disappeared. A second test read that dialog, replaced it with a different dialog, and selected the old Close choice within seconds: TVSA rejected it and left the new dialog open. An earlier expired-choice attempt was also rejected. Turning the screen off closed the helper; it did not reappear on wake/unlock.
- TVSA foreground monitor, accessibility service, notification listener and Host foreground service were present afterward. Automatic USSD protection remains on, diagnostic-only mode off and the temporary manual helper closed. No reboot or active TeamViewer session was exercised in this test.
- Still pending: the user's actual remote-touch failure, protected Play Protect/permission dialogs, remote clicking of the helper, other brands/Android versions, and a full five-minute device expiry test (boundary covered by JVM tests). Successful local accessibility actions do not prove that Android will expose or accept every protected control.
- Final distribution SHA-256: `64479ECBA48D2E670402B851FA813EA3B9267A53A557A66BB4F9D577B6169449`. Project dist, workspace outputs and APK's/TVSA.apk copies match. Final build also uses an older-platform-compatible blank-label check and reports manual deferral in the monitoring notification. Reinstalled successfully without clearing data; original screen-share setting remains enabled.

## 0.8.2 — 2026-12-01
Existing JVM suites and 48 compatibility-policy combinations plus transition timing boundaries passed. Samsung reboot validation was deferred by the user; ADB showed a TB336FU tablet and Fire TV, neither was modified. The Congo device is not locally attached; black-transition cause and mitigation efficacy remain unverified. ADB authorization script is prepared but has not been executed against a device. A targeted lint suppression documents the intentionally ADB-granted development permission. No claim of verified permission persistence or restored remote video.
Release build/lint, alignment and v2/v3 signing passed. Final dist/TVSA.apk SHA256: F69F9F34E71012B2FCDEA9EBB7781E30DC943797B1F15AE0E9B312D90DD07166. PowerShell provisioning syntax validated. Previous APK's destination is absent, so delivery stays in project dist. Staging deletion was blocked by automatic review; reusable intermediates remain under ignored build/release-stage. No chat outputs copy was made.

## Samsung keyboard/display diagnostic build (2026-12-01)
- Added a foreground-only native keyboard/display test, reachable from Settings. It records only key categories (C/V/CTRL/META/OTHER), modifier flags, and input-route/action metadata; never typed text or clipboard contents. Screen history is bounded to 24 entries; Android logcat receives metadata only while this activity is resumed. No global accessibility key filter is enabled.
- Signed diagnostic rebuild of 0.8.2 installed successfully on Samsung SM-A165M, Android 16 (RF8YA044AZB). TVSA was absent before installation. Host 15.83.295 and Universal Add-on 15.78.157 were present.
- Release build, lint, signature/alignment verification and all JVM test suites passed. This rebuild supersedes the previously recorded APK hash; not a new numbered production release.
- Initial state: TVSA paused, no active MediaProjection, Android screen-share protection override already On. TVSA accessibility/notification/battery permissions not yet granted. No protection setting changed.
- Remote CTRL/CMD and live-image tests await operator input. No conclusion about TeamViewer modifier handling, black-screen recovery, or reboot persistence yet.

## Samsung comparison result (2026-12-02)
- Operator confirmed via TeamViewer: display panel changes to orange; Ctrl+C inserts literal c and Ctrl+V inserts literal v. TVSA assistant remained paused.
- Android reported an active full-display MediaProjection owned by com.teamviewer.host.market. This plus the observed panel update establishes working video for this test, not absence of intermittent black-screen failures.
- Before ADB baseline, diagnostic log contained only `Display panel changed`; no Activity key events or wrapped IME commitText/sendKeyEvent were observed for the reported remote shortcuts. Exact TeamViewer insertion route remains unknown (not proof of any particular accessibility API).
- With the same native EditText focused and selected, ADB `input keycombination -t 100 KEYCODE_CTRL_LEFT KEYCODE_C` produced C DOWN with ctrl=true and `Edit action: Copy handled=true`. Equivalent Ctrl+V produced V DOWN with ctrl=true and `Edit action: Paste handled=true`. Field length remained 11, no text/clipboard content recorded.
- Conclusion scoped to this device/field: Android handles complete CTRL chords; failure occurs on the tested TeamViewer input path with TVSA automation paused. No evidence here that CTRL needs remapping inside Android. CMD/macOS and other devices remain untested.

## TVSA 0.8.3 - explicit Copy/Paste (2026-12-02)
- Added Copy and Paste to temporary manual support. Uses findFocus(FOCUS_INPUT), requires a visible/enabled/focused editable non-password field advertising the requested action; Copy also requires a nonempty selection. Revalidates node identity, focus and unchanged selection after removing the overlay before sending one action. No ClipboardManager reads, ACTION_SET_TEXT fallback, character interception or content logging.
- Fixed Samsung accessibility-overlay creation: a display-specific accessibility window context on API 31+ supplies a valid token. Earlier cached service WindowManager failed with null token. UIAutomator dump also interrupts accessibility helpers on this device, so subsequent live-helper checks used screenshots instead.
- Build/lint, v2/v3 signing and zip alignment passed. Existing JVM suites passed. Installed signed 0.8.3 (24) on Samsung SM-A165M / Android 16.
- Enabled TVSA accessibility, notification listener, overlay, notifications and battery exemption via explicit-device ADB. Stopped Automate to isolate the assistant; TeamViewer add-on retained. TVSA assistant is running. ADB screen-compatibility opt-in remains off; existing system protection override was not changed.
- Live-device checks: Copy with no focused editable selection rejected; selected native test sample copied successfully (Edit action: Copy handled=true), deleted with DEL, then restored through the panel's Paste action (Edit action: Paste handled=true). Visually verified exact test sample restored. No helper actions logged content.
- TeamViewer Host MediaProjection was active during testing. Operator verification of clicking the new helper remotely is pending. No claim of universal editor support, restored CTRL/CMD chords, reboot validation, or black-screen repair.
- Final dist/TVSA.apk SHA-256: 9E0E16F6E2181521CACB4FF0278D5F7D7ED3B2560714447E13A66D953D55C801

## TVSA 0.8.4 - experimental no-panel shortcuts (2026-12-02)
- Added opt-in accessibility key filtering, default off. F8/F9 Copy/Paste defaults, distinct F1-F12 configurable. An enabled competing accessibility key-filter service prevents requesting the filter. This is a capability/request check, not proof of remote delivery.
- Handles configured unmodified key DOWN once per device/key press, consumes matching UP and repeats. Other keys pass through. Paused assistant, lock/screen-off, Diagnostic only, USSD protection and active manual helper disable action execution. No TVSA overlay/toast/notification is generated by shortcuts; last action status/time is available in Diagnostics without text or clipboard data.
- Reuses non-password focused editable/action-advertisement checks and refreshes/rechecks focused node before the action. Keyboard diagnostic identifies F1-F12; fixed test-screen system-bar insets.
- All JVM tests passed, including press/repeat/release/device isolation and 196 key assignment combinations. Signed release build/lint/alignment/signature passed; installed 0.8.4 (25) on Samsung SM-A165M and opted in for the test. Android reports TVSA requestFilterKeyEvents=true and TeamViewer add-on false.
- ADB F8/F9 reached the Activity but did not trigger global accessibility Copy/Paste. This baseline does NOT validate global shortcut execution or TeamViewer delivery. Operator asked to press F8/F9 through TeamViewer; result pending. Keep feature labeled experimental until verified on the actual input path.
- No reboot or black-screen recovery claim. No PC bridge implemented.
- Current dist/TVSA.apk SHA-256: D2AAD269B9D13BFC29803A0BA457C78C16264B4ACE376A6903F6749B12CBAC0E

### TeamViewer F8/F9 result (2026-12-02)
- Operator confirmed F8/F9 do not work through TeamViewer. After the ADB baseline, the test log showed a display-panel click but no additional F8/F9 Activity events or Copy/Paste callbacks corresponding to the remote attempt. TVSA key filtering was requested; TeamViewer add-on key filtering was not. This does not locate the failure within the closed TeamViewer client/Host/add-on path.
- Disabled the experimental keyboard shortcut setting on the Samsung after the failed test. The direct Android accessibility-filter approach is not validated for this TeamViewer transport. Existing manual panel Copy/Paste still works, but is unsuitable for the operator's clean-screenshot workflow.
- A desktop companion and separate authenticated command channel would be a distinct implementation; not delivered or tested.

Release rebuild 2026-12-02: assembleRelease/lintRelease, zip alignment and v2/v3 signatures verified. dist/TVSA.apk SHA-256: D2AAD269B9D13BFC29803A0BA457C78C16264B4ACE376A6903F6749B12CBAC0E. JVM suites passed earlier against the same implementation; only documentation changed afterward.

## TVSA 0.8.5 - pause protection (2026-12-03)
- User clarified that affected devices show Assistant paused / Start assistant. Source audit found only explicit app/notification stop paths writing enabled=false; absent/new preferences also default false. No evidence identifies the actual historical trigger. Android killing the process does not itself write this preference.
- Added native pause confirmation. Notification opens the same confirmation; legacy STOP intents no longer immediately pause. Last explicit Start/Pause source/time stored in preferences and bounded event log.
- Added requested-state, actual accessibility connection and lifecycle diagnostics. Application startup reads the latest available main-process ApplicationExitInfo record (Android 11+), deduplicated by timestamp; raw descriptions, traces and another-app attribution are excluded.
- Fixed MY_PACKAGE_REPLACED recovery to depend on saved enabled state, independently of boot opt-in. BOOT_COMPLETED still requires opt-in; both preserve an explicit pause. Visible-app resume retries a missing monitor only when enabled remains true.
- Added 16 resume policy cases (enabled/paused, boot preference, update/boot/unknown/null actions); all JVM suites passed. Physical-device pause/update/reboot behavior has not been tested for 0.8.5. No device installed, force-stopped or rebooted in this task.
- Release build/lint, zip alignment and v2/v3 signing verified. dist/TVSA.apk SHA-256: C59B1628287C0491BE949DDE6B8EDD8FB249354F137341B14EB0F9DCEA3C7FED.
0.8.6: Coordinación local con JupiterDroid mediante reserva exclusiva de 30 segundos y consulta de estado real. Sólo acepta llamadas de mx.jupiterdroid; respeta soporte manual y protección USSD. Reserva aplaza scan y recuperación de Host. 11 pruebas de exclusión/caducidad/liberación y suites previas correctas. Instalado en Test G; paquete ajeno rechazado. Prueba con ambos asistentes activos pendiente por configuración incompleta; TVSA se dejó pausada y con Accesibilidad desactivada como antes.


## TVSA 0.8.7 - Home screen visibility guide (2026-12-09)
- Added a Home card, native prerequisite/disclosure dialogs, persistent search outcomes/timestamp and a one-time result dialog on return. Existing light/dark/system styles reused; app-owned text remains English.
- Search completion panel offers Back to TVSA instead of Copy/Paste. Returning for the result dismisses the panel. Cancel/service loss is interrupted; found-but-unconfirmed differs from not-found. Not-found refers to checked pages, not guaranteed OEM absence.
- Existing exact Settings-title matching recognizes both English labels, alongside translated Settings resource lookup. Activation remains one-shot and user-initiated; success requires Android readback or an already-checked switch. No new permissions or bypass mechanisms.
- Existing JVM suites passed. assembleRelease/lintRelease, v2/v3 signature and alignment checks passed. aapt verified com.batvss.app versionName 0.8.7 / versionCode 28.
- New layout, device-specific search and native result return not tested on hardware in this task. No Samsung installation, setting change or reboot. No universal black-screen fix claimed.
- Final dist/TVSA.apk SHA-256: CE172546026DF13691FB04CE39CC0593123334E9352020A8DB1E773ACF647006.


## TVSA 0.8.8 - compact pinned Home overview (2026-12-09)
- Reordered Home to Assistant status, Device readiness, Black or hidden screen. Reduced header/spacing, integrated readiness actions, and replaced the highlighted visibility card with a compact neutral row.
- HomeDashboard measures the overview at natural height and keeps secondary tools independently scrollable. When the viewport is too short (landscape, split-screen or large fonts), the overview also scrolls instead of clipping controls. Buttons retain at least 48dp height.
- Full assistant detail/last confirmation and full dated visibility result remain available in native dialogs; readiness and search behavior unchanged.
- assembleRelease/lintRelease, v2/v3 signing and alignment checks passed. aapt confirms 0.8.8 (29). No new behavioral tests added for this presentation change.
- No ADB devices or configured emulator AVDs available. Real rendering, scrolling, theme/font-size and touch-target usability have not been verified on-device for this layout. No installation or restart performed.
- Final dist/TVSA.apk SHA-256: 6C2228B68E040D1BC40424B6A91B6B8D0A390E07B1C8CFDD0D813C2156D750A5.
- Build staging APK copies remain; their deletion was blocked by automatic approval review in the preceding task. Final delivery is dist/TVSA.apk.
