package com.batvss.app;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.text.DateFormat;
import java.util.Date;
final class LifecycleAudit {
 static void choice(Context c,boolean enabled,String source){
  State.prefs(c).edit().putBoolean("enabled",enabled).putString("lastAssistantChoice",source).putLong("lastAssistantChoiceAt",System.currentTimeMillis()).apply();
  LogStore.write(c,source);
 }
 static void event(Context c,String message){
  State.prefs(c).edit().putString("lastLifecycleEvent",message).putLong("lastLifecycleEventAt",System.currentTimeMillis()).apply();LogStore.write(c,message);
 }
 static void processStarted(Context c){
  if(Build.VERSION.SDK_INT<30)return;
  try{
   java.util.List<ApplicationExitInfo> exits=c.getSystemService(ActivityManager.class).getHistoricalProcessExitReasons(c.getPackageName(),0,8);
   ApplicationExitInfo latest=null;
   for(ApplicationExitInfo exit:exits)if(c.getPackageName().equals(exit.getProcessName())&&(latest==null||exit.getTimestamp()>latest.getTimestamp()))latest=exit;
   if(latest==null||latest.getTimestamp()<=State.prefs(c).getLong("lastExitAt",0))return;
   String reason;
   switch(latest.getReason()){
    case ApplicationExitInfo.REASON_CRASH:case ApplicationExitInfo.REASON_CRASH_NATIVE:reason="Crash";break;
    case ApplicationExitInfo.REASON_ANR:reason="App not responding";break;
    case ApplicationExitInfo.REASON_LOW_MEMORY:reason="Low memory";break;
    case ApplicationExitInfo.REASON_USER_REQUESTED:reason="User-requested/system stop (initiator not identified)";break;
    case ApplicationExitInfo.REASON_USER_STOPPED:reason="Android user stopped";break;
    case ApplicationExitInfo.REASON_PERMISSION_CHANGE:reason="Permission change";break;
    case ApplicationExitInfo.REASON_PACKAGE_UPDATED:reason="Package updated";break;
    case ApplicationExitInfo.REASON_PACKAGE_STATE_CHANGE:reason="Package state changed";break;
    default:reason="Android reason code "+latest.getReason();
   }
   State.prefs(c).edit().putLong("lastExitAt",latest.getTimestamp()).putString("lastExitReason",reason).apply();
   LogStore.write(c,"Previous process exit reported by Android: "+reason);
  }catch(RuntimeException ignored){}
 }
 private static String time(long t){return t==0?"Not recorded":DateFormat.getDateTimeInstance().format(new Date(t));}
 static String summary(Context c){android.content.SharedPreferences p=State.prefs(c);
  return "Requested assistant state: "+(State.enabled(c)?"Running":"Paused / not started")
   +"\nLast explicit choice: "+p.getString("lastAssistantChoice","Not recorded by this version")+" at "+time(p.getLong("lastAssistantChoiceAt",0))
   +"\nAccessibility setting: "+(State.accessibility(c)?"Enabled":"Missing")+"; service connection: "+(ShareAccessibilityService.connected()?"Connected":"Disconnected")
   +"\nLast lifecycle event: "+p.getString("lastLifecycleEvent","Not recorded")+" at "+time(p.getLong("lastLifecycleEventAt",0))
   +"\nPrevious process exit: "+p.getString("lastExitReason","Unavailable")+" at "+time(p.getLong("lastExitAt",0))
   +"\nExit records are supplied by Android and may be incomplete; they do not identify another app as the cause.";
 }
}
