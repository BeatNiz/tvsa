package com.batvss.app;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import android.provider.Settings;
import java.util.concurrent.*;

public class MonitorService extends Service {
 private final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor();
 private final ScheduledExecutorService remoteWorker=Executors.newSingleThreadScheduledExecutor();
 private NetworkWatch network;
 private String protectionState="";
 private long startupUntil; private long nextLaunch, nextRemote,nextRebind;private int absentSamples; private int launchFailures, remoteFailures; private String lastState="",lastConfig="";
 private volatile boolean stopping;
 public static volatile boolean active;
 @Override public void onCreate(){super.onCreate();
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("monitor","TVSA monitoring",NotificationManager.IMPORTANCE_LOW));
  Notification n=notification("Starting assistant");
  if(Build.VERSION.SDK_INT>=34)startForeground(1,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(1,n);
  ScreenShareSettings.apply(this);
  active=true;nextLaunch=SystemClock.elapsedRealtime()+5000;startupUntil=SystemClock.elapsedRealtime()+60000;
  network=new NetworkWatch(this);network.start();
  worker.schedule(this::runTick,0,TimeUnit.SECONDS);
  remoteWorker.scheduleWithFixedDelay(this::remoteTick,60,15,TimeUnit.SECONDS);
 }
 private Notification notification(String text){
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,MonitorService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  return new Notification.Builder(this,"monitor").setSmallIcon(R.drawable.ic_status).setContentTitle("TVSA is running").setContentText(text).setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(null,"Stop",stop).build()).build();
 }
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(i!=null&&"STOP".equals(i.getAction())){State.prefs(this).edit().putBoolean("enabled",false).apply();ShareAccessibilityService.stopManual();LogStore.write(this,"Stopped by user");}
  if(!State.enabled(this)){stopSelf();return START_NOT_STICKY;}return START_STICKY;
 }
 private void report(String s){
  if(stopping||s.equals(lastState))return;lastState=s;State.status(this,s);LogStore.write(this,s);
  try{getSystemService(NotificationManager.class).notify(1,notification(s));}catch(RuntimeException ignored){}
 }
 static long backoff(int failures){return Math.min(900000L,60000L*(1L<<Math.min(failures,4)));}
 private void runTick(){
  try{tick();}finally{
   if(!stopping&&!worker.isShutdown()){
    try{worker.schedule(this::runTick,SystemClock.elapsedRealtime()<startupUntil?5:30,TimeUnit.SECONDS);}
    catch(RejectedExecutionException ignored){} // Service stopped while scheduling.
   }
  }
 }
 private void tick(){
  if(stopping)return;
  if(!State.enabled(this)){stopSelf();return;}
  try{
   long now=SystemClock.elapsedRealtime();
   String protection=UssdProtection.active(this)?"USSD protection active; automatic actions deferred":"USSD protection inactive";
   if(!protection.equals(protectionState)){protectionState=protection;LogStore.write(this,protection);}
   network.summary();
   Boolean host=HostNotificationService.hostRunning();
   if(!State.accessibility(this))report("Accessibility permission is missing");
   else if(host==null){
    absentSamples=0;report("Host state uncertain; waiting before recovery");
    if(!HostNotificationService.connected()&&State.listener(this)&&now>=nextRebind){nextRebind=now+300000;android.service.notification.NotificationListenerService.requestRebind(new ComponentName(this,HostNotificationService.class));LogStore.write(this,"Requested notification listener reconnection");}
   }
   else if(host){report(UssdProtection.active(this)?"USSD protection: automatic actions deferred; Host is running":ManualSupport.active()?"Manual support: automatic actions deferred; Host is running":"Host service detected; watching sharing requests");launchFailures=0;absentSamples=0;nextLaunch=now+30000;}
   else if(UssdProtection.active(this)){absentSamples=0;report("USSD protection: Host recovery deferred");}
   else if(ManualSupport.active()){absentSamples=0;report("Manual support: Host recovery deferred");}
   else if(CaptureTransition.protectedNow()){absentSamples=0;report("Sharing transition: Host recovery deferred");}
   else if(!network.ready()){absentSamples=0;report("Waiting for stable internet before Host recovery");}
   else if(++absentSamples<2)report("Verifying missing Host service signal");
   else if(State.prefs(this).getBoolean("diagnosticOnly",false))report("Diagnostic only: Host service missing; no recovery attempted");
   else if(!State.prefs(this).getBoolean("recoverHost",true))report("Host service missing; automatic recovery is off");
   else if(!State.hostInstalled(this))report("TeamViewer Host is not installed");
   else if(!Settings.canDrawOverlays(this))report("Allow display over other apps to reopen Host");
   else if(getSystemService(android.app.KeyguardManager.class).isKeyguardLocked())report("Unlock the device before Host recovery");
   else{
    report("Host service notification is missing");
    // Recheck immediately before launch: Host may have started since the tick began.
    if(now>=nextLaunch&&!CaptureTransition.protectedNow()&&!UssdProtection.active(this)&&!ManualSupport.active()&&network.ready()&&Boolean.FALSE.equals(HostNotificationService.hostRunning())){
     nextLaunch=now+backoff(launchFailures);launchFailures=Math.min(launchFailures+1,5);
     {
      Intent launch=getPackageManager().getLaunchIntentForPackage(State.HOST);
      if(launch!=null){launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(launch);LogStore.write(this,"Requested Host launch; Android may restrict background launches");}
     }
    }
   }

  }catch(RuntimeException e){report("Monitor needs attention: "+e.getClass().getSimpleName());}
 }
 private void remoteTick(){
  if(stopping||!State.enabled(this)||!network.ready())return;
  try{
   long now=SystemClock.elapsedRealtime();
   String config=State.prefs(this).getLong("configRevision",0)+":"+State.prefs(this).getBoolean("remote",true);
   if(!config.equals(lastConfig)){lastConfig=config;nextRemote=0;remoteFailures=0;}
   if(State.prefs(this).getBoolean("remote",true)&&now>=nextRemote){
    try{RemoteConfig.poll(this);if(remoteFailures>0)LogStore.write(this,"Remote configuration connection recovered");remoteFailures=0;nextRemote=now+60000;}
    catch(Exception e){nextRemote=now+backoff(remoteFailures);if(remoteFailures==0)LogStore.write(this,"Remote configuration unavailable: "+e.getClass().getSimpleName());remoteFailures=Math.min(remoteFailures+1,5);}
   }
  }catch(RuntimeException e){LogStore.write(this,"Remote polling unavailable: "+e.getClass().getSimpleName());}
 }
 @Override public void onDestroy(){stopping=true;active=false;worker.shutdownNow();remoteWorker.shutdownNow();if(network!=null)network.stop();super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
