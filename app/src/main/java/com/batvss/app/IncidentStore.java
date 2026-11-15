package com.batvss.app;
import android.content.Context;
final class IncidentStore {
 static synchronized boolean record(Context c,String kind){
  if(kind.equals(State.prefs(c).getString("openIncident","")))return false;
  State.prefs(c).edit().putString("openIncident",kind).putLong("incidentAt",System.currentTimeMillis()).apply();
  LogStore.write(c,"User-reported incident: "+kind);
  for(String line:ConnectionHealth.read(c).split("\n"))if(!line.isEmpty())LogStore.write(c,"Incident context: "+line);
  return true;
 }
 static synchronized void resolve(Context c){if(State.prefs(c).getString("openIncident","").isEmpty())return;State.prefs(c).edit().remove("openIncident").apply();LogStore.write(c,"User marked incident resolved");}
}
