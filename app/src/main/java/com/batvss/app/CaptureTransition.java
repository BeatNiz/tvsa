package com.batvss.app;
import android.content.Context;
import android.os.SystemClock;
final class CaptureTransition {
 private static volatile long started=-1;
 private static boolean reported;
 static boolean protectedNow(){long now=SystemClock.elapsedRealtime();return CompatibilityPolicy.transitionProtected(started,now);}
 static void accepted(Context c){if(protectedNow())return;started=SystemClock.elapsedRealtime();reported=false;State.prefs(c).edit().putString("transitionState","Confirmation sent; remote image not observable").apply();}
 static void check(Context c){
  if(started<0||reported||SystemClock.elapsedRealtime()-started<45000)return;
  reported=true;
  String signal=HostNotificationService.sessionSignal();
  String result="45 seconds after confirmation: "+signal+"; remote image unverified";
  State.prefs(c).edit().putString("transitionState",result).apply();LogStore.write(c,result);
 }
 private CaptureTransition(){}
}
