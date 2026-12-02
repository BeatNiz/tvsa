package com.batvss.app;
import android.accessibilityservice.AccessibilityService;
import android.os.*;
import android.view.accessibility.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.*;
import java.util.*;

public class ShareAccessibilityService extends AccessibilityService {
 private static ShareAccessibilityService instance;
 private ManualSupport manual;
 static boolean startManual(boolean findSetting){return instance!=null&&instance.manual!=null&&instance.manual.start(findSetting);}
 static void stopManual(){if(instance!=null&&instance.manual!=null)instance.manual.stop();}
 private final Handler handler=new Handler(Looper.getMainLooper());
 private long lastHost,lastError;private final PromptRetry retries=new PromptRetry();private boolean pending,reportedStuck;private int observedWindow=-1;
 private final Runnable scanLoop=new Runnable(){public void run(){if(State.enabled(ShareAccessibilityService.this))scan();handler.postDelayed(this,2000);}};
 @Override protected void onServiceConnected(){instance=this;if(manual!=null)manual.stop();manual=new ManualSupport(this);handler.removeCallbacks(scanLoop);handler.post(scanLoop);LogStore.write(this,"Accessibility assistant connected");if(State.enabled(this)&&State.prefs(this).getBoolean("resume",true)&&!MonitorService.active)State.start(this);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){
  if(State.enabled(this)&&e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)UssdProtection.observe(this,e.getPackageName());
  if(e.getEventType()==AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && State.HOST.contentEquals(e.getPackageName()==null?"":e.getPackageName()))lastHost=SystemClock.elapsedRealtime();
 }
 @Override public void onInterrupt(){if(manual!=null)manual.stop();}
 @Override public void onDestroy(){if(manual!=null)manual.stop();if(instance==this)instance=null;handler.removeCallbacksAndMessages(null);super.onDestroy();}
 private Element snapshot(Document d,AccessibilityNodeInfo node,Map<String,AccessibilityNodeInfo> nodes,int depth){
  if(node==null)return null;if(depth>40||nodes.size()>=400){node.recycle();return null;}
  Element el=d.createElement("node");String key=Integer.toString(nodes.size());nodes.put(key,node);el.setAttribute("key",key);
  String id=node.getViewIdResourceName();el.setAttributeNS(Selector.NS,"android:id",id==null?"":"@"+id);
  CharSequence text=node.getText();el.setAttributeNS(Selector.NS,"android:text",text==null?"":text.subSequence(0,Math.min(text.length(),2048)).toString());
  CharSequence cls=node.getClassName();el.setAttributeNS(Selector.NS,"android:class",cls==null?"":cls.toString());
  el.setAttributeNS(Selector.NS,"android:clickable",Boolean.toString(node.isClickable()));
  for(int i=0;i<node.getChildCount()&&i<400&&nodes.size()<400;i++){Element child=snapshot(d,node.getChild(i),nodes,depth+1);if(child!=null)el.appendChild(child);}
  return el;
 }
 private void closed(){
  if(pending){State.prefs(this).edit().putLong("dialogClosed",System.currentTimeMillis()).putString("captureState","Dialog left foreground; remote video is not verified").apply();LogStore.write(this,"Capture dialog left foreground after confirmation; video delivery unverified");}
  pending=false;reportedStuck=false;observedWindow=-1;retries.reset();
 }
 private void scan(){
  CaptureTransition.check(this);
  if(ManualSupport.active())return;
  long now=SystemClock.elapsedRealtime();
  Map<String,AccessibilityNodeInfo> nodes=new HashMap<>();AccessibilityNodeInfo root=null;
  try{
   root=getRootInActiveWindow();
   if(root==null)return;
   UssdProtection.observe(this,root.getPackageName());
   if(UssdProtection.active(this))return;
   if(!"com.android.systemui".contentEquals(root.getPackageName()==null?"":root.getPackageName())){closed();return;}
   DocumentBuilderFactory f=DocumentBuilderFactory.newInstance();f.setNamespaceAware(true);
   Document doc=f.newDocumentBuilder().newDocument();
   Element xml=snapshot(doc,root,nodes,0);if(xml==null)return;doc.appendChild(xml);
   String label="Host";try{label=getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(State.HOST,0)).toString();}catch(Exception ignored){}
   String remote=State.prefs(this).getBoolean("remote",true)?State.prefs(this).getString("xpath",""):"";
   Element target=Selector.select(doc,remote,label,lastHost>0&&now-lastHost<20000);
   if(target==null){return;}
   if(State.prefs(this).getBoolean("diagnosticOnly",false)){
    if(observedWindow!=root.getWindowId()){observedWindow=root.getWindowId();LogStore.write(this,"Diagnostic only: recognized sharing dialog; no action taken");State.prefs(this).edit().putString("captureState","Diagnostic only: sharing dialog observed, confirmation disabled").apply();}return;
   }
   observedWindow=-1;AccessibilityNodeInfo button=nodes.get(target.getAttribute("key"));
   if(button!=null&&button.isEnabled()&&button.isVisibleToUser()&&button.isClickable()&&State.enabled(this)&&!UssdProtection.active(this)){
    if(!retries.take(root.getWindowId(),now)){
     if(retries.exhausted()&&!reportedStuck){reportedStuck=true;State.prefs(this).edit().putString("captureState","Confirmation dialog remains visible; review it on the device").apply();LogStore.write(this,"Confirmation retries exhausted; no further clicks on this dialog");}return;
    }
    if(button.performAction(AccessibilityNodeInfo.ACTION_CLICK)){
     CaptureTransition.accepted(this);
     pending=true;State.prefs(this).edit().putLong("lastAccepted",System.currentTimeMillis()).putString("captureState","Confirmation sent; waiting for dialog to close").apply();
     LogStore.write(this,"Sent confirmation to a recognized TeamViewer screen-sharing dialog");
    }
   }
  }catch(Exception e){if(now-lastError>60000){lastError=now;LogStore.write(this,"Dialog inspection unavailable: "+e.getClass().getSimpleName());}}
  finally{boolean tracked=nodes.containsValue(root);for(AccessibilityNodeInfo n:nodes.values())n.recycle();if(root!=null&&!tracked)root.recycle();}
 }
}
