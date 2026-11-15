package com.batvss.app;
import android.content.*;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.os.PowerManager;

final class State {
 static final String HOST="com.teamviewer.host.market";
 static final String DEFAULT_TOPIC="n27WshbfOz0V1qCM_tw_session";
 static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("batvss",0);}
 static boolean enabled(Context c){return prefs(c).getBoolean("enabled",false);}
 static boolean accessibility(Context c){
  AccessibilityManager m=(AccessibilityManager)c.getSystemService(Context.ACCESSIBILITY_SERVICE);
  for(AccessibilityServiceInfo i:m.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK))
   if(i.getResolveInfo().serviceInfo.packageName.equals(c.getPackageName())) return true;
  return false;
 }
 static boolean listener(Context c){
  String s=Settings.Secure.getString(c.getContentResolver(),"enabled_notification_listeners");
  if(s==null)return false;
  for(String v:s.split(":")){ComponentName n=ComponentName.unflattenFromString(v); if(n!=null&&n.getPackageName().equals(c.getPackageName()))return true;}
  return false;
 }
 static boolean battery(Context c){return ((PowerManager)c.getSystemService(Context.POWER_SERVICE)).isIgnoringBatteryOptimizations(c.getPackageName());}
 static boolean hostInstalled(Context c){try{c.getPackageManager().getPackageInfo(HOST,0); return true;}catch(Exception e){return false;}}
 static void status(Context c,String s){prefs(c).edit().putString("status",s).apply();}
 static void start(Context c){try{c.startForegroundService(new Intent(c,MonitorService.class));}catch(RuntimeException e){LogStore.write(c,"Service start blocked: "+e.getClass().getSimpleName());status(c,"Android blocked startup. Open TVSA and tap Start.");}}
}
