package com.batvss.app;

import android.content.Context;

final class SleepSearch {
 enum Result {
  SEARCHING("Searching Device Care"),
  TURNED_OFF("Found and turned off"),
  ALREADY_OFF("Already off"),
  NOT_FOUND("Option not found"),
  UNCONFIRMED("Found, but off state not confirmed"),
  STOPPED("Search interrupted"),
  UNAVAILABLE("Search unavailable");

  final String label;
  Result(String label){this.label=label;}
 }

 static void save(Context context, Result result){
  State.prefs(context).edit().putString("automaticSleepResult",result.name())
   .putBoolean("automaticSleepNotice",result!=Result.SEARCHING).apply();
  if(result!=Result.SEARCHING)LogStore.write(context,"Automatic app sleep: "+result.label);
 }

 static Result result(Context context){
  String saved=State.prefs(context).getString("automaticSleepResult","");
  if(saved.isEmpty())return null;
  try{
   Result result=Result.valueOf(saved);
   if(result==Result.SEARCHING&&!ManualSupport.sleepSearchActive()){
    save(context,Result.STOPPED);
    return Result.STOPPED;
   }
   return result;
  }catch(IllegalArgumentException e){
   return null;
  }
 }

 static String detail(Result result){
  return switch(result){
   case TURNED_OFF -> "TVSA checked the switch after the change. Put unused apps to sleep is off.";
   case ALREADY_OFF -> "TVSA found the switch already off.";
   case NOT_FOUND -> "TVSA did not find the switch on the pages it checked. Review Background usage limits on this device.";
   case UNCONFIRMED -> "TVSA located the option but could not confirm that it is off. Check the switch in Device Care.";
   case STOPPED -> "The search ended before TVSA could verify the setting.";
   case UNAVAILABLE -> "TVSA could not start the search. Check that the assistant and accessibility service are active.";
   case SEARCHING -> "Keep Device Care or Android Settings open while TVSA searches.";
  };
 }

 private SleepSearch(){}
}
