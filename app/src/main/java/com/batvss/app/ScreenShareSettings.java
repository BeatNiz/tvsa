package com.batvss.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;

final class ScreenShareSettings {
 static boolean authorized(Context c){return c.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")==android.content.pm.PackageManager.PERMISSION_GRANTED;}
 static String apply(Context c){
  String result;
  CompatibilityPolicy.Decision decision=CompatibilityPolicy.decide(State.prefs(c).getBoolean("adbCompatibility",false),authorized(c),android.os.Build.VERSION.SDK_INT,value(c));
  if(decision==CompatibilityPolicy.Decision.OFF)return "Automatic compatibility is off";
  if(decision==CompatibilityPolicy.Decision.NO_PERMISSION)result="ADB authorization missing";
  else if(decision==CompatibilityPolicy.Decision.UNSUPPORTED)result="Android 14: this Android 15 setting is not automatically applied";
  else if(decision==CompatibilityPolicy.Decision.UNKNOWN)result="Setting not reported; no unknown setting was created";
  else if(decision==CompatibilityPolicy.Decision.ALREADY_ON)result="Setting already enabled; video compatibility unverified";
  else try{boolean written=Settings.Global.putInt(c.getContentResolver(),KEY,1);result=written&&value(c)==1?"Setting enabled and read back; video compatibility unverified":"Setting write was not confirmed";}
  catch(RuntimeException e){result="Setting write rejected: "+e.getClass().getSimpleName();}
  String previous=State.prefs(c).getString("adbCompatibilityResult","");
  State.prefs(c).edit().putString("adbCompatibilityResult",result).putLong("adbCompatibilityChecked",System.currentTimeMillis()).apply();
  if(!result.equals(previous))LogStore.write(c,"ADB compatibility: "+result);
  return result;
 }
 static final String KEY="disable_screen_share_protections_for_apps_and_notifications";
 // This is a non-SDK setting. OEMs may omit it or deny reads; neither means OFF.
 static int value(Context c){
  try{String value=Settings.Global.getString(c.getContentResolver(),KEY);return "1".equals(value)?1:"0".equals(value)?0:-1;}
  catch(RuntimeException e){return -1;}
 }
 static boolean developerEnabled(Context c){
  try{return Settings.Global.getInt(c.getContentResolver(),Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,0)==1;}
  catch(RuntimeException e){return false;}
 }
 static String summary(Context c){
  int state=value(c);
  return "ADB authorization: "+(authorized(c)?"Granted":"Missing")+"\nAutomatic compatibility: "+State.prefs(c).getBoolean("adbCompatibility",false)+"\nLast check: "+State.prefs(c).getString("adbCompatibilityResult","Not checked")+"\nDisable screen share protections: "+(state==1?"On":state==0?"Off":"Not reported by Android")
   +"\nDeveloper options: "+(developerEnabled(c)?"On":"Off or unavailable");
 }
 static Intent intent(){
  Bundle args=new Bundle();args.putString(":settings:fragment_args_key",KEY);
  return new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
   .putExtra(":settings:fragment_args_key",KEY).putExtra(":settings:show_fragment_args",args);
 }
 private ScreenShareSettings(){}
}
