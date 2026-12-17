package com.batvss.app;
import android.content.Context;
import android.net.*;
import android.os.SystemClock;
final class NetworkWatch extends ConnectivityManager.NetworkCallback {
 private final Context context;
 private final ConnectivityManager manager;
 private final Runnable onUsableNetwork;
 private Network current;
 private boolean validated,blocked,registered,closed;
 private long changed=-1,lastLog=-1;
 private int transitions;
 private String state="Network state unknown";
 NetworkWatch(Context c,Runnable onUsableNetwork){
  context=c;manager=c.getSystemService(ConnectivityManager.class);this.onUsableNetwork=onUsableNetwork;
 }
 void start(){try{manager.registerDefaultNetworkCallback(this);registered=true;}catch(RuntimeException e){LogStore.write(context,"Network monitoring unavailable: "+e.getClass().getSimpleName());}}
 synchronized void stop(){closed=true;if(registered){try{manager.unregisterNetworkCallback(this);}catch(RuntimeException ignored){}registered=false;}}
 private void change(String next,boolean valid){
  if(closed)return;
  if(!next.equals(state)||validated!=valid){
   state=next;validated=valid;changed=SystemClock.elapsedRealtime();transitions++;
   if(validated&&!blocked)onUsableNetwork.run();
  }
  publish();
 }
 private void publish(){long now=SystemClock.elapsedRealtime();if(transitions>0&&(lastLog<0||now-lastLog>=30000)){LogStore.write(context,"Network: "+state+(blocked?"; blocked by Android":"")+" ("+transitions+" state changes)");transitions=0;lastLog=now;}}
 @Override public synchronized void onAvailable(Network n){if(closed)return;current=n;blocked=false;changed=SystemClock.elapsedRealtime();change("Network changing; waiting for validation",false);}
 @Override public synchronized void onCapabilitiesChanged(Network n,NetworkCapabilities caps){
  if(closed||!n.equals(current))return;
  String transport=caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)?"VPN":caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)?"Wi-Fi":caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)?"Mobile data":caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)?"Ethernet":"Other network";
  boolean valid=caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  change(transport+(valid?"; internet validated":"; internet not validated"),valid);
 }
 @Override public synchronized void onLost(Network n){if(closed||!n.equals(current))return;current=null;blocked=false;change("No default network",false);}
 @Override public synchronized void onBlockedStatusChanged(Network n,boolean isBlocked){
  if(closed||!n.equals(current)||blocked==isBlocked)return;
  blocked=isBlocked;changed=SystemClock.elapsedRealtime();transitions++;
  if(validated&&!blocked)onUsableNetwork.run();
  publish();
 }
 synchronized boolean ready(){return !closed&&!blocked&&ProtectionPolicy.stableNetwork(validated,SystemClock.elapsedRealtime(),changed);}
 synchronized String summary(){publish();return state+(blocked?"; blocked by Android":validated&&!ready()?"; settling":"");}
}
