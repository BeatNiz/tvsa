package com.batvss.app;
final class ResumePolicy {
 static boolean resume(boolean enabled,boolean bootOptIn,String action){
  return enabled&&("android.intent.action.MY_PACKAGE_REPLACED".equals(action)
   ||(bootOptIn&&"android.intent.action.BOOT_COMPLETED".equals(action)));
 }
}
