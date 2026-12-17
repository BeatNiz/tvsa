package com.batvss.app;
final class ProtectionPolicy {
 static boolean phonePackage(String pkg,String defaultDialer){
  if(pkg==null||pkg.isEmpty())return false;
  return pkg.equals(defaultDialer)||pkg.equals("com.android.phone")||pkg.equals("com.android.dialer")||pkg.equals("com.google.android.dialer")||pkg.equals("com.samsung.android.dialer")||pkg.equals("com.samsung.android.app.telephonyui");
 }
 static long remaining(long now,long deadline,int savedBoot,int boot){
  return savedBoot>=0&&savedBoot==boot&&deadline>now?Math.min(deadline-now,15*60000L):0;
 }
 static boolean recentPhone(long now,long lastSeen){return lastSeen>=0&&now>=lastSeen&&now-lastSeen<30000;}
 static final long NETWORK_SETTLE_MS=10_000L;
 static boolean stableNetwork(boolean validated,long now,long since){return validated&&since>=0&&now>=since&&now-since>=NETWORK_SETTLE_MS;}
}
