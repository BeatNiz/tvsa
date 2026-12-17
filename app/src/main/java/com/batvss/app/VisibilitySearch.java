package com.batvss.app;

import android.content.Context;
import java.text.DateFormat;
import java.util.Date;

/** Last explicit user-initiated search only; no screen contents or automatic retries. */
final class VisibilitySearch {
 enum Outcome {
  SEARCHING("Searching Developer options"),
  ENABLED("Found and enabled"), ALREADY_ENABLED("Already enabled"),
  FOUND_UNCONFIRMED("Found - activation not confirmed"), NOT_FOUND("Option not found"),
  INTERRUPTED("Search interrupted"), UNAVAILABLE("Search unavailable");
  final String title;
  Outcome(String title){this.title=title;}
 }
 static void record(Context c,Outcome outcome,String detail){
  State.prefs(c).edit().putString("visibilityOutcome",outcome.name()).putString("visibilityDetail",detail)
   .putLong("visibilityChecked",System.currentTimeMillis()).putBoolean("visibilityNotice",outcome!=Outcome.SEARCHING).apply();
  if(outcome!=Outcome.SEARCHING)LogStore.write(c,"Visibility search: "+outcome.title);
 }
 static Outcome outcome(Context c){
  String saved=State.prefs(c).getString("visibilityOutcome","");
  if(saved.isEmpty())return null;
  Outcome result;
  try{result=Outcome.valueOf(saved);}catch(IllegalArgumentException e){return null;}
  if(result==Outcome.SEARCHING&&!ManualSupport.visibilitySearchActive()){
   result=Outcome.INTERRUPTED;
   record(c,result,"The search ended before a result was confirmed. Tap Find and enable to try again.");
  }
  return result;
 }
 static String detail(Context c){return State.prefs(c).getString("visibilityDetail","");}
 static String summary(Context c){
  Outcome result=outcome(c);
  if(result==null)return ScreenShareSettings.value(c)==1
   ?"Android reports this option is already enabled. Video still needs to be checked."
   :"Not checked yet. Find out whether this device offers the screen-sharing option.";
  long at=State.prefs(c).getLong("visibilityChecked",0);
  return result.title+"\n"+detail(c)+(at>0?"\nLast check: "+DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(new Date(at)):"");
 }
 static void acknowledge(Context c){State.prefs(c).edit().putBoolean("visibilityNotice",false).apply();}
 private VisibilitySearch(){}
}
