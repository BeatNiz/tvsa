package com.batvss.app;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.view.accessibility.AccessibilityManager;

final class RemoteControlReadiness {
 enum State {
  ENABLED("A recognized TeamViewer accessibility service is enabled."),
  DISABLED("The recognized TeamViewer accessibility services are off."),
  UNKNOWN("No recognized TeamViewer accessibility service could be verified.");

  final String detail;
  State(String detail){this.detail=detail;}
 }

 static State read(Context context){
  AccessibilityManager manager=context.getSystemService(AccessibilityManager.class);
  if(manager==null)return State.UNKNOWN;
  try{
   for(AccessibilityServiceInfo service:manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)){
    if(recognized(service))return State.ENABLED;
   }
   for(AccessibilityServiceInfo service:manager.getInstalledAccessibilityServiceList()){
    if(recognized(service))return State.DISABLED;
   }
  }catch(RuntimeException ignored){
   // Some device configurations do not expose the service list.
  }
  return State.UNKNOWN;
 }

 private static boolean recognized(AccessibilityServiceInfo service){
  var info=service.getResolveInfo();
  return info!=null&&info.serviceInfo!=null&&TeamViewerAccessibilityButton.isTeamViewer(info.serviceInfo.packageName);
 }

 private RemoteControlReadiness(){}
}
