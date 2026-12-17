package com.batvss.app;

import android.content.ComponentName;
import android.content.Context;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Changes only the software accessibility shortcut target list after an explicit request. */
final class TeamViewerAccessibilityButton {
 static final String PROTECT_PREF = "preventTeamViewerAccessibilityShortcut";
 private static final String TARGETS = "accessibility_button_targets";

 private long nextCheck;
 private String lastChange = "";

 private static boolean canRemove(Context context) {
  return Build.VERSION.SDK_INT >= 34 && ScreenShareSettings.authorized(context);
 }

 static String status(Context context) {
  if (Build.VERSION.SDK_INT < 34) return "Use Android Accessibility settings on this version.";
  try {
   if (!ScreenShareSettings.authorized(context)) {
    return "Automatic protection requires the one-time TVSA ADB authorization.";
   }
   String targets = Settings.Secure.getString(context.getContentResolver(), TARGETS);
   if (targets == null) return "Android does not report the button assignments here.";
   return targets.equals(withoutTeamViewer(targets))
     ? "No recognized TeamViewer assignment in the Android button list."
     : "TeamViewer is assigned to the Android accessibility button.";
  } catch (RuntimeException e) {
   return "The button assignments could not be read. Review them in Android Settings.";
  }
 }

 void check(Context context) {
  var prefs = State.prefs(context);
  if (!prefs.getBoolean(PROTECT_PREF, false) || prefs.getBoolean("diagnosticOnly", false)
      || UssdProtection.active(context) || !canRemove(context)) return;
  long now = SystemClock.elapsedRealtime();
  if (now < nextCheck) return;
  try {
   var resolver = context.getContentResolver();
   String targets = Settings.Secure.getString(resolver, TARGETS);
   if (targets == null) return;
   String updated = withoutTeamViewer(targets);
   if (targets.equals(updated)) return;
   if (!State.enabled(context) || !prefs.getBoolean(PROTECT_PREF, false)) return;
   // A setting may be restored by the manufacturer. Limit writes if it keeps returning.
   nextCheck = now + 60_000L;
   boolean confirmed = Settings.Secure.putString(resolver, TARGETS, updated)
       && Objects.equals(updated, Settings.Secure.getString(resolver, TARGETS));
   report(context, confirmed ? "Removed TeamViewer assignment from the accessibility button list"
       : "Could not verify removal of the TeamViewer accessibility button assignment");
  } catch (RuntimeException e) {
   nextCheck = now + 60_000L;
   report(context, "Android did not allow changing the accessibility button list");
  }
 }

 private void report(Context context, String message) {
  if (message.equals(lastChange)) return;
  lastChange = message;
  State.prefs(context).edit().putString("accessibilityButtonResult", message).apply();
  LogStore.write(context, message);
 }

 static String withoutTeamViewer(String targets) {
  List<String> remaining = new ArrayList<>();
  for (String target : targets.split(":", -1)) {
   ComponentName component = ComponentName.unflattenFromString(target);
   if (component == null || !isTeamViewer(component.getPackageName())) {
    remaining.add(target);
   }
  }
  return String.join(":", remaining);
 }

 static boolean isTeamViewer(String packageName) {
  return switch (packageName) {
   case State.HOST, "com.teamviewer.quicksupport.market",
     "com.teamviewer.quicksupport.addon.universal", "com.teamviewer.quicksupport.addon.samsung" -> true;
   default -> false;
  };
 }

}
