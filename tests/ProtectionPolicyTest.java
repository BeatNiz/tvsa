package com.batvss.app;
public class ProtectionPolicyTest {
 static void check(boolean yes,String name){if(!yes)throw new AssertionError(name);}
 public static void main(String[] args){
  check(ProtectionPolicy.phonePackage("com.samsung.android.dialer", "custom.dialer"),"Samsung dialer");
  check(ProtectionPolicy.phonePackage("com.samsung.android.app.telephonyui", "custom.dialer"),"Samsung phone UI");
  check(ProtectionPolicy.phonePackage("custom.dialer", "custom.dialer"),"default dialer");
  check(!ProtectionPolicy.phonePackage("com.teamviewer.host.market", "custom.dialer"),"Host not phone");
  check(!ProtectionPolicy.phonePackage("com.android.systemui", "custom.dialer"),"System UI not blanket-blocked");
  check(!ProtectionPolicy.phonePackage("", ""),"empty names");
  check(!ProtectionPolicy.phonePackage(null, null),"missing package");
  check(ProtectionPolicy.remaining(1000,121000,4,4)==120000,"active timer");
  check(ProtectionPolicy.remaining(121000,121000,4,4)==0,"expiry boundary");
  check(ProtectionPolicy.remaining(122000,121000,4,4)==0,"expired timer");
  check(ProtectionPolicy.remaining(1000,121000,4,5)==0,"reboot invalidates timer");
  check(ProtectionPolicy.remaining(1000,121000,-1,-1)==0,"unknown boot");
  check(ProtectionPolicy.remaining(1000,99999999,4,4)==900000,"duration bounded");
  check(!ProtectionPolicy.recentPhone(1000,-1),"no observation");
  check(ProtectionPolicy.recentPhone(30999,1000),"phone grace");
  check(!ProtectionPolicy.recentPhone(31000,1000),"phone grace expires");
  check(!ProtectionPolicy.recentPhone(1,1000),"clock reset");
  check(!ProtectionPolicy.stableNetwork(false,50000,0),"offline no recovery");
  check(!ProtectionPolicy.stableNetwork(true,9999,0),"settling no recovery");
  check(ProtectionPolicy.stableNetwork(true,10000,0),"stable permits recovery");
  check(!ProtectionPolicy.stableNetwork(true,50000,-1),"unknown no recovery");
  System.out.println("PASS: 21 protection and network policy checks");
 }
}
