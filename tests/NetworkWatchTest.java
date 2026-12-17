package com.batvss.app;
import android.content.Context;
import android.net.*;
import android.os.SystemClock;
import java.io.File;
import java.nio.file.Files;
public class NetworkWatchTest {
 static void check(boolean yes,String name){if(!yes)throw new AssertionError(name);}
 public static void main(String[] args)throws Exception{
  File dir=Files.createTempDirectory("tvsa-network-test").toFile();
  ConnectivityManager manager=new ConnectivityManager();
  Context context=new Context(){public File getFilesDir(){return dir;} public <T>T getSystemService(Class<T> c){return c.cast(manager);}};
  int[] wakeups={0};
  NetworkWatch watch=new NetworkWatch(context,()->wakeups[0]++);Network wifi=new Network(1),mobile=new Network(2);
  try{
   SystemClock.now=0;watch.start();check(manager.registered,"registered");check(!watch.ready(),"unknown blocked");
   watch.onAvailable(wifi);check(!watch.ready(),"available alone not enough");
   watch.onCapabilitiesChanged(wifi,new NetworkCapabilities(1,true));SystemClock.now=9999;check(!watch.ready(),"settle");
   SystemClock.now=10000;check(watch.ready(),"validated and stable");
   watch.onCapabilitiesChanged(wifi,new NetworkCapabilities(1,true));check(watch.ready(),"duplicate capabilities retain stability");
   check(wakeups[0]==1,"only the first Wi-Fi validation wakes recovery");
   watch.onBlockedStatusChanged(wifi,true);check(!watch.ready(),"validated network blocked by Android");
   watch.onBlockedStatusChanged(wifi,false);check(!watch.ready(),"unblock restarts settle interval");
   check(wakeups[0]==2,"unblock wakes recovery once");
   watch.onAvailable(mobile);check(!watch.ready(),"handover resets");
   watch.onLost(wifi);watch.onCapabilitiesChanged(wifi,new NetworkCapabilities(1,true));check(!watch.ready(),"stale callbacks ignored");
   watch.onCapabilitiesChanged(mobile,new NetworkCapabilities(0,true));SystemClock.now=20000;check(watch.ready(),"mobile ready");
   watch.onBlockedStatusChanged(wifi,true);check(watch.ready(),"stale blocked callback ignored");
   watch.onCapabilitiesChanged(mobile,new NetworkCapabilities(0,false));check(!watch.ready(),"validation lost");
   SystemClock.now=25000;watch.onCapabilitiesChanged(mobile,new NetworkCapabilities(0,true));check(!watch.ready(),"revalidation settles");
   SystemClock.now=35000;check(watch.ready(),"revalidated");watch.onLost(mobile);check(!watch.ready(),"offline blocked");
   watch.stop();check(!manager.registered,"callback released");watch.onAvailable(wifi);watch.onCapabilitiesChanged(wifi,new NetworkCapabilities(1,true));SystemClock.now=45000;check(!watch.ready(),"closed callbacks ignored");
   manager.fail=true;NetworkWatch failed=new NetworkWatch(context,()->{throw new AssertionError("registration failed");});failed.start();check(!failed.ready(),"registration failure blocked");failed.stop();
   System.out.println("PASS: 21 network lifecycle and recovery checks");
  }finally{watch.stop();for(File f:dir.listFiles())f.delete();dir.delete();}
 }
}
