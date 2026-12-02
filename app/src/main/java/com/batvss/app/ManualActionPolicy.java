package com.batvss.app;

/** Rules shared by the temporary helper and its regression tests. */
final class ManualActionPolicy {
 static final long SESSION_MS=5*60_000L, CHOICE_MS=15_000L;
 static boolean live(long started,long now,long duration){return started>=0&&now>=started&&now-started<duration;}
 static boolean supported(String pkg){
  return "com.android.settings".equals(pkg)||"com.android.systemui".equals(pkg)
   ||"com.android.permissioncontroller".equals(pkg)||"com.google.android.permissioncontroller".equals(pkg)
   ||"com.android.packageinstaller".equals(pkg)||"com.google.android.packageinstaller".equals(pkg)
   ||"com.teamviewer.host.market".equals(pkg)||"com.android.vending".equals(pkg)||"com.batvss.app".equals(pkg);
 }
 static boolean button(String cls,String id){
  return "android.widget.Button".equals(cls)||"android.widget.CompoundButton".equals(cls)
   ||"android:id/button1".equals(id)||"android:id/button2".equals(id)||"android:id/button3".equals(id);
 }
 static boolean sameTarget(int oldWindow,int window,String oldPackage,String pkg,String oldFingerprint,String fingerprint){
  return oldWindow==window&&oldPackage.equals(pkg)&&oldFingerprint.equals(fingerprint);
 }
 private ManualActionPolicy(){}
}
