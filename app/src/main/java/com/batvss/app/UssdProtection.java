package com.batvss.app;
import android.content.Context;
import android.os.SystemClock;
import android.provider.Settings;
import android.telecom.TelecomManager;
final class UssdProtection {
 private static volatile long lastPhone=-1;
 private static String dialer="";
 private static long dialerChecked=-1;
 static synchronized void observe(Context c,CharSequence pkg){
  if(!State.prefs(c).getBoolean("ussdAuto",true))return;
  long now=SystemClock.elapsedRealtime();
  if(dialerChecked<0||now-dialerChecked>60000){
   dialerChecked=now;
   try{dialer=c.getSystemService(TelecomManager.class).getDefaultDialerPackage();}catch(RuntimeException ignored){dialer="";}
  }
  if(ProtectionPolicy.phonePackage(pkg==null?null:pkg.toString(),dialer))lastPhone=now;
 }
 private static int boot(Context c){return Settings.Global.getInt(c.getContentResolver(),Settings.Global.BOOT_COUNT,-1);}
 static long manualRemaining(Context c){return ProtectionPolicy.remaining(SystemClock.elapsedRealtime(),State.prefs(c).getLong("ussdUntil",0),State.prefs(c).getInt("ussdBoot",-1),boot(c));}
 static void startManual(Context c,int minutes){
  int duration=Math.max(1,Math.min(15,minutes));
  State.prefs(c).edit().putLong("ussdUntil",SystemClock.elapsedRealtime()+duration*60000L).putInt("ussdBoot",boot(c)).apply();
  LogStore.write(c,"Manual USSD protection enabled for "+duration+" minutes");
 }
 static void endManual(Context c){State.prefs(c).edit().remove("ussdUntil").remove("ussdBoot").apply();LogStore.write(c,"Manual USSD protection ended");}
 static boolean automatic(Context c){return State.prefs(c).getBoolean("ussdAuto",true)&&ProtectionPolicy.recentPhone(SystemClock.elapsedRealtime(),lastPhone);}
 static boolean active(Context c){return manualRemaining(c)>0||automatic(c);}
 static String summary(Context c){
  long left=manualRemaining(c);
  if(left>0)return "Manual USSD protection: "+((left+59999)/60000)+" min remaining";
  if(automatic(c))return "Phone / possible USSD detected; protection active";
  return State.prefs(c).getBoolean("ussdAuto",true)?"Automatic USSD protection ready":"Automatic USSD protection off";
 }
}
