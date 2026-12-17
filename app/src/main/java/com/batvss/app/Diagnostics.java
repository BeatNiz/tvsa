package com.batvss.app;
import android.content.Context;
import android.os.Build;
import java.text.DateFormat;
import java.util.Date;
final class Diagnostics {
 private static String time(long value){return value==0?"Never":DateFormat.getDateTimeInstance().format(new Date(value));}
 static String read(Context c){
  android.content.SharedPreferences p=State.prefs(c);Boolean host=HostNotificationService.hostRunning();
  long bytes=new java.io.File(c.getFilesDir(),"events.log").length()+new java.io.File(c.getFilesDir(),"events.previous.log").length();
  return "TVSA 0.8.15 • Android "+Build.VERSION.RELEASE+"\n"+Build.MANUFACTURER+" "+Build.MODEL+
   "\n"+LifecycleAudit.summary(c)+"\nKeyboard shortcuts: "+p.getBoolean("keyboardShortcuts",false)+" / "+p.getString("shortcutStatus","Not connected")+"\nKeys: Copy F"+(p.getInt("copyKey",138)-130)+" / Paste F"+(p.getInt("pasteKey",139)-130)+"\nLast shortcut: "+p.getString("shortcutLast","Not received")+" at "+time(p.getLong("shortcutLastAt",0))+"\nTransition: "+State.prefs(c).getString("transitionState","Not observed")+"\nManual support: "+(ManualSupport.active()?"Active":"Off")+"\n"+ScreenShareSettings.summary(c)+"\nVisibility search: "+VisibilitySearch.summary(c)+
   "\nAssistant: "+(State.enabled(c)?"Enabled":"Stopped")+"\nMonitor service: "+(MonitorService.active?"Running":"Not running")+
   "\nHost service signal: "+(host==null?"Unknown":host?"Present":"Missing")+
   "\nAccessibility: "+(State.accessibility(c)?"Enabled":"Missing")+"\nNotification access: "+(State.listener(c)?"Enabled":"Missing")+
   "\nBattery exemption: "+(State.battery(c)?"Enabled":"Missing")+
   "\nResume after restart: "+p.getBoolean("resume",true)+"\nHost recovery: "+p.getBoolean("recoverHost",true)+
   "\nRemote polling: "+RemoteConfig.enabled(c)+"\nSelector: "+(!RemoteConfig.enabled(c)||p.getString("xpath","").isEmpty()?"Built-in":"Last valid remote")+
   "\nLast remote check: "+time(p.getLong("remoteChecked",0))+"\nLast selector update: "+time(p.getLong("remoteUpdated",0))+
   "\nLast confirmation: "+time(p.getLong("lastAccepted",0))+"\nLogs: "+bytes+" / 262144 bytes\n\n"+ConnectionHealth.read(c);
 }
}
