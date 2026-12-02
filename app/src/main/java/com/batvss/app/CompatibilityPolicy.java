package com.batvss.app;
final class CompatibilityPolicy {
 enum Decision { OFF, NO_PERMISSION, UNSUPPORTED, UNKNOWN, ALREADY_ON, WRITE }
 static Decision decide(boolean enabled,boolean permission,int sdk,int value){
  if(!enabled)return Decision.OFF;if(!permission)return Decision.NO_PERMISSION;
  if(sdk<35)return Decision.UNSUPPORTED;if(value!=0&&value!=1)return Decision.UNKNOWN;
  return value==1?Decision.ALREADY_ON:Decision.WRITE;
 }
 static boolean transitionProtected(long start,long now){return start>=0&&now>=start&&now-start<90000;}
}
