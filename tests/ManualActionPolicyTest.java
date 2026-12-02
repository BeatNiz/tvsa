package com.batvss.app;

public class ManualActionPolicyTest {
 private static int checks;
 private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("Check "+checks);}
 public static void main(String[] args){
  check(!ManualActionPolicy.live(-1,0,300000));
  check(ManualActionPolicy.live(0,0,300000));
  check(ManualActionPolicy.live(100,300099,300000));
  check(!ManualActionPolicy.live(100,300100,300000));
  check(!ManualActionPolicy.live(100,99,300000));
  check(!ManualActionPolicy.live(100,15100,ManualActionPolicy.CHOICE_MS));
  check(ManualActionPolicy.supported("com.android.permissioncontroller"));
  check(ManualActionPolicy.supported("com.google.android.permissioncontroller"));
  check(ManualActionPolicy.supported("com.android.settings"));
  check(!ManualActionPolicy.supported("com.android.settings.fake"));
  check(!ManualActionPolicy.supported("com.android.phone"));
  check(!ManualActionPolicy.supported(null));
  check(!ManualActionPolicy.supported("com.samsung.android.dialer"));
  check(ManualActionPolicy.button("android.widget.Button",null));
  check(ManualActionPolicy.button("android.widget.TextView","android:id/button1"));
  check(!ManualActionPolicy.button("android.widget.EditText","app:id/button1"));
  check(!ManualActionPolicy.button("android.widget.Switch",null));
  check(ManualActionPolicy.sameTarget(1,1,"a","a","one","one"));
  check(!ManualActionPolicy.sameTarget(1,2,"a","a","one","one"));
  check(!ManualActionPolicy.sameTarget(1,1,"a","b","one","one"));
  check(!ManualActionPolicy.sameTarget(1,1,"a","a","one","two"));
  System.out.println("PASS: "+checks+" manual-action scope, expiry and stale-dialog checks");
 }
}
