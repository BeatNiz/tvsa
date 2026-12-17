package com.batvss.app;
import android.content.Context;
import android.net.*;
import android.os.PowerManager;
import android.app.KeyguardManager;
final class ConnectionHealth {
 static String read(Context c){
  ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);NetworkCapabilities caps=cm.getNetworkCapabilities(cm.getActiveNetwork());
  PowerManager pm=c.getSystemService(PowerManager.class);
  String network=caps==null?"No active network":caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)?"Internet validated by Android":"Internet not validated (check Wi-Fi / captive portal)";
  boolean hostBattery=pm.isIgnoringBatteryOptimizations(State.HOST);
  return "Mode: "+(State.prefs(c).getBoolean("diagnosticOnly",false)?"Diagnostic only (no clicks or Host recovery)":"Automatic assistance")+"\nOpen incident: "+State.prefs(c).getString("openIncident","None")+"\nNetwork: "+network+"\nRemote control: "+RemoteControlReadiness.read(c).detail+"\nUSSD: "+UssdProtection.summary(c)+"\nRecovery network guard: waits for validated internet and 10 seconds of stability\nScreen: "+(pm.isInteractive()?"Awake":"Off")+"\nDevice lock: "+(c.getSystemService(KeyguardManager.class).isKeyguardLocked()?"Locked":"Unlocked")+"\nHost battery exemption: "+hostBattery+"\nCapture: "+State.prefs(c).getString("captureState","No confirmation observed in this version")+
   "\n\nTVSA cannot see the remote viewer or prove that video is delivered. A sent confirmation is not a successful session.";
 }
}
