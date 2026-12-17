package com.batvss.app;
public class ResumePolicyTest {
 public static void main(String[] args){
  String boot="android.intent.action.BOOT_COMPLETED",update="android.intent.action.MY_PACKAGE_REPLACED";
  for(boolean enabled:new boolean[]{false,true})for(boolean resume:new boolean[]{false,true}){
   check(ResumePolicy.resume(enabled,resume,boot)==(enabled&&resume));
   check(ResumePolicy.resume(enabled,resume,update)==enabled);
   check(!ResumePolicy.resume(enabled,resume,null));check(!ResumePolicy.resume(enabled,resume,"other"));
  }
  System.out.println("PASS: 16 resume cases; explicit pause preserved across boot/update");
 }
 private static void check(boolean value){if(!value)throw new AssertionError();}
}
