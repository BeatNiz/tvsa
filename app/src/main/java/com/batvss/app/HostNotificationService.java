package com.batvss.app;
import android.service.notification.*;
import android.app.Notification;

public class HostNotificationService extends NotificationListenerService {
 private static volatile HostNotificationService instance;
 private static volatile long lastObserved=-1;
 @Override public void onListenerConnected(){instance=this; LogStore.write(this,"Notification listener connected");}
 @Override public void onListenerDisconnected(){instance=null;LogStore.write(this,"Notification listener disconnected");}
 @Override public void onDestroy(){if(instance==this)instance=null;super.onDestroy();}
 // null means unknown, never treat a disconnected listener as a stopped Host.
 static String sessionSignal(){
  HostNotificationService s=instance;if(s==null)return "Host session signal unknown";
  try{StatusBarNotification[] all=s.getActiveNotifications();if(all==null)return "Host session signal unknown";
   for(StatusBarNotification n:all)if(State.HOST.equals(n.getPackageName())&&"TV_SESSION_NOTIFICATION_CHANNEL".equals(n.getNotification().getChannelId())&&(n.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)==0)return "Host session notification present";
   return "Host session notification not observed";
  }catch(RuntimeException e){return "Host session signal unknown";}
 }
 static boolean connected(){return instance!=null;}
 static Boolean hostRunning(){
  HostNotificationService s=instance;if(s==null)return null;
  try{StatusBarNotification[] all=s.getActiveNotifications();if(all==null)return null;
   for(StatusBarNotification n:all)if(State.HOST.equals(n.getPackageName()) && (n.getNotification().flags&Notification.FLAG_GROUP_SUMMARY)==0 &&
    (((n.getNotification().flags&Notification.FLAG_FOREGROUND_SERVICE)!=0)||"TV_GENERAL_NOTIFICATION_CHANNEL".equals(n.getNotification().getChannelId())||"TV_SESSION_NOTIFICATION_CHANNEL".equals(n.getNotification().getChannelId()))){lastObserved=android.os.SystemClock.elapsedRealtime();return true;}
   // A brief notification replacement is not evidence that Host stopped.
   if(lastObserved>=0&&android.os.SystemClock.elapsedRealtime()-lastObserved<15000)return null;
   return false;
  }catch(RuntimeException e){return null;}
 }
}
