# TVSA

TVSA 0.8.0. Native Android prototype, independent of Automate. All app-owned text is English; Android and TeamViewer settings use the device language. Package: `com.batvss.app`. Android 8+; tested scope is recorded in `VALIDATION.md`.

## First use

1. Install `dist/TVSA.apk`, the signed release build for direct installation.
2. Open TVSA and run Guided setup. Enable accessibility, notification access, display over other apps, notifications and unrestricted battery use. Android may require **Allow restricted settings** in TVSA App info after sideloading before accessibility can be enabled.
3. Install/configure TeamViewer Host and keep its service notifications enabled. Check OEM Auto-start / Sleeping apps settings manually for both apps.
4. Stop the old Automate flow before enabling TVSA to avoid two assistants acting on the same dialog.
5. Tap Start assistant and review the disclosure. Stop is available in the app and ongoing notification. Resume after device restart is enabled by default, but only a running assistant is resumed.

TVSA inspects accessibility nodes only to recognize capture prompts. It requires the active package `com.android.systemui`, capture identifiers and a Host/TeamViewer identity (or a recent Host window). It does not record screens or handle TeamViewer credentials. This prototype does not automatically select full-screen versus single-app capture; complete that selection manually if the device requires it.

## Configuration and supervision

- The existing ntfy topic is prefilled; HTTPS GET only. Polling every ~60 seconds while awake; network failures back off up to 15 minutes. No screen data or logs are uploaded. Disable remote configuration to use the built-in selector.
- A message may contain the existing Automate-style XPath string. The Android namespace and ID format are supported for this selector, not the full Automate expression language. Invalid/ambiguous selectors do not trigger clicks. Last valid configuration survives restart. Remote rules cannot bypass the capture and Host guards.
- Treat the ntfy topic as shared configuration, not an authentication mechanism. This prototype does not support authenticated/private ntfy servers yet. Do not publish secrets to the topic.
- Host availability is inferred from its foreground-service notification, not a direct process query or a network health test. A disconnected notification listener is **unknown**, not absent. Hidden/disabled Host notifications can cause false recovery attempts; retries back off.
- Recovery asks Android to open Host; Android can deny background activity launches. Display-over-other-apps permission helps on supported devices but is not a universal guarantee.
- A visible foreground service monitors state. Doze, OEM restrictions, force-stop and first-unlock requirements still apply. No wake lock, exact alarm or permanent PC/ADB connection is required; timings may be delayed while asleep.
- Logs rotate BEFORE a write would exceed 128 KiB. At most two files (256 KiB total). Only state changes/errors/accepted requests are recorded; no repeated polling entries, topic contents, credentials or screen text. View, export and clear are available.

## Build

Open in Android Studio, or run `build.ps1 -JavaHome <JDK17> -AndroidSdk <SDK>`. Gradle wrapper 8.14.4, Android Gradle Plugin 8.13.2, compile SDK 36, target SDK 35. Runtime has no third-party dependencies. `local.properties` is machine-specific. `build.ps1` builds and lints Release, aligns the APK, signs it and verifies signatures. Output: `dist/TVSA.apk`. Signing files are kept outside the project in `%LOCALAPPDATA%/TVSA/Signing`; override with `-SigningDirectory`. Restore this directory from the protected backup before building on another PC. Passwords are read from a file, not written into the project or build logs. The signing lineage migrates the development installation on Android 9+ to the release key; Android 8/8.1 uses the original signer for compatibility. Never regenerate these keys for a routine update. Direct Gradle release builds are unsigned; use the script for distribution.

## Branding

The user-supplied Jupiter PNG is the global logo and adaptive launcher foreground. Android supplies the device-specific mask over a navy background. See branding/DESIGN.md.

## Sources

- https://developer.android.com/guide/topics/ui/accessibility/views/service
- https://developer.android.com/develop/background-work/services/fgs/service-types
- https://developer.android.com/guide/components/activities/background-starts
- https://developer.android.com/reference/android/service/notification/NotificationListenerService

The original `.flo` is included under `reference/` as a behavioral reference; BATVSS neither imports nor executes it.

## Appearance

Open the top-right Settings gear, then Theme. System (default) follows Android light/dark changes; Light and Dark override only this app. Selection is persisted and changes the app UI, dialogs, controls and system bars without stopping monitoring.


## Settings and diagnostics (0.4.0)

Settings groups appearance, guided permissions, boot resume, optional Host recovery, remote selectors and bounded event logs. The dashboard retains current status and essential controls. Dialogs use the Android framework AlertDialog and file exports use the system document picker.

Diagnostics can be viewed or exported with logs. It includes permission/service state, device model/Android version, last successful remote check, selector update, confirmation and current log size. Topic contents and screen data are excluded. Missing Host service is distinct from unknown listener state; recovery can be disabled independently.

Changing topic, disabling remote configuration or selecting the local selector invalidates any in-flight older response. The monitor resets its remote retry delay after a configuration change. Persistent missing-permission states no longer alternate with a generic missing-Host message every poll, reducing duplicate log entries.

The app already includes boot resume, progressive retry limits, guarded selectors, last-valid configuration persistence and 256 KiB log rotation, without Automate's block limit. Device-specific compatibility still requires testing; these features cannot override Android force-stop or OEM restrictions.


## Dashboard (0.5.0)
A static atmospheric backdrop and subtle planetary bands frame the dashboard. A single status card groups the current state, last accepted request and Start/Pause control. Device readiness and two quick actions follow. Detailed configuration remains in Settings. Wide screens cap the reading width at 600dp; content scrolls on smaller screens. App-owned copy remains English.


## Reliability and connection help (0.6.0)

- A recognized confirmation dialog receives at most three click attempts, at least eight seconds apart. Further attempts stop until another dialog/window or an observed non-SystemUI foreground resets the gate.
- A click is recorded as a confirmation request, not proof of a successful session. The assistant separately reports when the dialog leaves the foreground. Neither signal proves remote video delivery.
- Accessibility snapshots cap depth, node count, child traversal and text length. Acquired nodes are released even on early returns and exceptions.
- Host recovery requires two consecutive missing-service samples and defers while the device is locked. Unknown listener state never triggers Host launch. Retry counters saturate; successful detection resets recovery timing.
- When notification access is granted but the listener is disconnected, the monitor requests an Android rebind at most once per five minutes. Failure to update the monitoring notification cannot terminate the periodic worker.
- Connection help reports validated network availability, screen/lock state, Host battery exemption and confirmation state. It offers Host and Android settings shortcuts and manual troubleshooting for black/white/frozen video.
- TVSA cannot inspect the remote viewer, repair TeamViewer encoding/server/client failures, override protected-screen restrictions, or force-stop Host. Android home-screen testing and remote reconnection are guided user actions. No automatic Host restart based solely on elapsed time since confirmation.

References: https://www.teamviewer.com/en/global/support/knowledge-base/teamviewer-classic/mobile/android/android-host/ and https://developer.android.com/reference/android/service/notification/NotificationListenerService#requestRebind(android.content.ComponentName).


## Diagnostic-only support mode (0.6.1)
Settings > Support mode > Diagnostic only disables confirmation clicks and automatic Host recovery while leaving observation enabled. The assistant must be running. A recognized dialog is logged once per foreground/window episode. Connection reports are user-reported symptoms, never inferred remote video failures; the same open symptom is deduplicated persistently until resolved. Report connection issue records local context without triggering repair. Reports remain in bounded local logs and can be exported. Existing remote sessions are unaffected by enabling observation mode.


## Header and motion (0.6.2)
Native condensed wordmark, decorative Jupiter vector, labeled Settings/Back controls and play/pause/help icons. Page entry uses a 240 ms fade/slide; action changes use a 160 ms fade. Both check Android animator enablement and there are no looping animations. Existing native ripple feedback remains. The background resets its paint state on every draw so repeated redraws preserve its gradient.


## TVSA branding (0.7.0)
Visible app, notification, service and export names are TVSA (TeamViewer Support App). The user-supplied B-TVSP_transparencia_real.png is displayed unchanged in the compact header, replacing the JDF text/logo row and the previous title/planet masthead. Its embedded B-TVSP lettering is intentionally preserved as supplied. The package ID and preferences remain unchanged for seamless upgrades. The existing launcher icon is retained; this change replaces the in-app wordmark.


0.7.1 replaces the header wordmark with corrected B-TVSA lettering and restores the original Jupiter icon on its left. Corrected transparent master: branding/B-TVSA-wordmark.png. Android app label remains TVSA.


## USSD protection and connection resilience (0.8.0)

Automatic protection is enabled by default. While the assistant runs, accessibility observes only the foreground app identity for this feature: the current default dialer and known Android, Google and Samsung phone packages. It protects normal dialer use too; it does not prove that a USSD session is active. A recognized phone window refreshes a 30-second grace period. OEM USSD windows outside these packages may not be recognized.

Home > USSD protection and Settings > USSD protection offer 2, 5 or 15 minutes of manual protection. The deadline uses monotonic time plus Android boot count, survives process recreation during that boot, expires automatically and becomes invalid after reboot. End manual protection cancels only the manual timer; automatic detection remains independent. Turn off automatic protection separately if required.

During protection, automatic Host launches and sharing confirmations are deferred. Existing TeamViewer sessions are not stopped, and TVSA never cancels/repeats a USSD request. A pending capture prompt may be accepted once protection expires if it still matches the guarded selector. The user can still open Host explicitly. USSD text, dialed codes and responses are not stored. Network logs contain only coarse transport/validation state, not SSIDs, IPs, phone numbers or payloads.

Other reliability improvements:
- Observe the default network via Android callbacks; require validated Internet stable for 10 seconds before automatic Host recovery. Unknown/offline/changing network defers launches without consuming retry attempts. Existing Host is never restarted because the network changed. Unvalidated but usable networks require manual Host launch; validation is not proof of TeamViewer connectivity.
- Ignore stale callbacks from a previous default network and unregister the callback on service shutdown. Aggregate network-state logs at most once per 30 seconds; retain the existing 256 KiB log limit.
- Run ntfy polling on a separate serial executor so its timeouts cannot delay Host/protection monitoring. Polling remains bounded with progressive failure backoff.
- Keep service-presence guards, notification grace, boot resume, battery guidance, diagnostic-only mode and bounded confirmation retries.

Support review: stable Wi-Fi vs mobile-data comparison, unrestricted battery/OEM startup review for both apps, Host account assignment and Eco Mode review, and local diagnosis remain useful. TVSA does not change Host Eco Mode automatically, toggle radios, force-stop Host, acquire permanent wake locks or generate background traffic to keep a session alive. It cannot guarantee cellular availability, restore expired carrier USSD sessions, inspect viewer image quality or control the remote client's reconnection timeout. A real test on the affected Samsung A-series device over mobile data is still needed.

References:
- https://developer.android.com/develop/connectivity/network-ops/reading-network-state
- https://developer.android.com/reference/android/net/ConnectivityManager.NetworkCallback
- https://www.teamviewer.com/en-us/global/support/knowledge-base/teamviewer-classic/mobile/android/android-host/
