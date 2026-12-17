package com.batvss.app;

import android.app.KeyguardManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Explicit, short-lived assistance. No coordinate injection, hidden settings writes or retries. */
final class ManualSupport {
 private final ShareAccessibilityService service;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final WindowManager windows;
 private final android.content.Context overlayContext;
 private LinearLayout panel;
 private AccessibilityNodeInfo pendingEdit;
 private boolean bottom,searching,searchSession,settingFound,enteredSettings,settingSent;
 private static volatile boolean searchRunning;
 private static volatile boolean sleepRunning;
 private boolean sleepSession;
 private long sleepClickAt;
 private final Set<Integer> sleepPagesOpened=new HashSet<>();
 static boolean sleepSearchActive(){return sleepRunning&&active();}
 static boolean visibilitySearchActive(){return searchActive()&&!sleepRunning;}
 private static final Set<String> SLEEP_TITLES=Set.of(
  "put unused apps to sleep","suspender aplicaciones sin uso","poner en suspensión aplicaciones sin uso");
 private static final List<Set<String>> SLEEP_PAGES=List.of(
  Set.of("background usage limits","límites de uso en segundo plano"),
  Set.of("battery","batería"),
  Set.of("battery and device care","device care","cuidado del dispositivo","cuidado batería y dispositivo",
   "cuidado de la batería y el dispositivo","cuidado del dispositivo y batería","mantenimiento y batería"));

 static boolean searchActive(){return searchRunning&&active();}
 private int scrolls,generation,unchangedPages;
 private String lastSearchFingerprint="";
 private long started=-1,searchStarted;
 private final Set<String> settingTitles=new HashSet<>();
 private static volatile long activeSince=-1;
 static boolean active(){return ManualActionPolicy.live(activeSince,SystemClock.elapsedRealtime(),ManualActionPolicy.SESSION_MS);}
 ManualSupport(ShareAccessibilityService service){
  this.service=service;
  overlayContext=android.os.Build.VERSION.SDK_INT>=31
   ?service.createWindowContext(service.getSystemService(android.hardware.display.DisplayManager.class).getDisplay(android.view.Display.DEFAULT_DISPLAY),WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,null)
   :service;
  windows=(WindowManager)overlayContext.getSystemService(android.content.Context.WINDOW_SERVICE);
 }
 private boolean allowed(){
  return State.enabled(service)&&!State.prefs(service).getBoolean("diagnosticOnly",false)
   &&!UssdProtection.active(service)&&service.getSystemService(PowerManager.class).isInteractive()
   &&!service.getSystemService(KeyguardManager.class).isKeyguardLocked();
 }
 boolean start(boolean findSetting){return start(findSetting,false);}
 boolean startSleepSearch(){return start(true,true);}
 private boolean start(boolean findSetting,boolean sleep){
  stop();if(!allowed()){toast("Start TVSA and leave Diagnostic only / USSD protection before using manual support.");return false;}
  started=SystemClock.elapsedRealtime();activeSince=started;searching=findSetting;searchSession=findSetting;searchRunning=findSetting;settingFound=false;searchStarted=started;
  sleepSession=sleep;sleepRunning=sleep;sleepPagesOpened.clear();sleepClickAt=0;
  if(sleep)SleepSearch.save(service,SleepSearch.Result.SEARCHING);
  if(findSetting&&!sleep)VisibilitySearch.record(service,VisibilitySearch.Outcome.SEARCHING,"Keep Developer options open. The search may take up to one minute.");
  enteredSettings=false;settingSent=false;scrolls=0;unchangedPages=0;lastSearchFingerprint="";settingTitles.clear();
  settingTitles.add(normalize("Disable screen share protections"));
  settingTitles.add(normalize("Turn off screen share protections"));
  // Prefer the Settings app's own translated resource, rather than guessing a translated label.
  try{Resources r=service.getPackageManager().getResourcesForApplication("com.android.settings");
   int id=r.getIdentifier(ScreenShareSettings.KEY,"string","com.android.settings");if(id!=0)settingTitles.add(normalize(r.getString(id)));
  }catch(Exception ignored){}
  show(sleep?"Finding Put unused apps to sleep…":findSetting?"Finding the screen-share setting…":"Focus a text field for Copy / Paste, or open a dialog and Read buttons.",Collections.emptyList());
  if(!active())return false;
  LogStore.write(service,sleep?"User started automatic app sleep search":findSetting?"User started screen-share setting search":"User started temporary manual button helper");
  handler.postDelayed(tick,1000);return true;
 }
 void dismissSearchResult(){if(searchSession&&!searching)stop();}
 void stop(){
  if(searching&&sleepSession)SleepSearch.save(service,settingFound?SleepSearch.Result.UNCONFIRMED:SleepSearch.Result.STOPPED);
  if(searching&&!sleepSession)VisibilitySearch.record(service,settingFound?VisibilitySearch.Outcome.FOUND_UNCONFIRMED:VisibilitySearch.Outcome.INTERRUPTED,
   settingFound?"The option was found, but the search stopped before activation could be confirmed. Check its switch manually.":"The search stopped before completion. No availability result was confirmed.");
  searchRunning=false;sleepRunning=false;
  generation++;handler.removeCallbacksAndMessages(null);clearPendingEdit();hide();started=-1;activeSince=-1;searching=false;
 }
 private final Runnable tick=new Runnable(){public void run(){
  if(!ManualActionPolicy.live(started,SystemClock.elapsedRealtime(),ManualActionPolicy.SESSION_MS)||!allowed()){stop();return;}
  if(searching)afterHide(sleepSession?ManualSupport.this::searchSleepSetting:ManualSupport.this::searchSetting);
  if(active())handler.postDelayed(this,1000);
 }};
 private int dp(int value){return Math.round(value*service.getResources().getDisplayMetrics().density);}
 private void toast(String text){Toast.makeText(service,text,Toast.LENGTH_LONG).show();}
 private void hide(){if(panel!=null){try{windows.removeViewImmediate(panel);}catch(RuntimeException ignored){}panel=null;}}
 private void show(String message,List<Target> targets){
  hide();if(!active())return;
  android.content.Context themed=JdfUi.configured(overlayContext);
  JdfUi ui=JdfUi.mode(themed)>=JdfUi.LIGHT?new JdfUi(themed):null;
  panel=new LinearLayout(themed);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(12),dp(8),dp(12),dp(8));
  GradientDrawable background=new GradientDrawable();background.setColor(Color.rgb(24,39,52));background.setCornerRadius(dp(18));background.setStroke(dp(1),Color.rgb(105,163,184));panel.setBackground(background);
  TextView title=new TextView(themed);title.setText(sleepSession?"TVSA · Automatic app sleep":searchSession?"TVSA · Screen visibility":"TVSA · Manual support");title.setTextColor(Color.rgb(255,203,154));title.setTextSize(15);panel.addView(title);
  TextView status=new TextView(themed);status.setText(message);status.setTextColor(Color.WHITE);status.setTextSize(12);status.setPadding(0,dp(6),0,dp(6));panel.addView(status);
  if(ui!=null){
   panel.setBackground(ui.shape(R.color.paper,R.color.input_border,12));
   ui.title(title,20);ui.body(status);
  }
  if(!targets.isEmpty()){
   LinearLayout choices=new LinearLayout(themed);choices.setOrientation(LinearLayout.VERTICAL);
   for(Target target:targets)addButton(choices,target.label,()->perform(target));
   ScrollView scroll=new ScrollView(themed);scroll.addView(choices);
   panel.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(200),targets.size()*dp(52))));
  }
  if(!searchSession){
   LinearLayout editActions=new LinearLayout(themed);
   addButton(editActions,"Copy",()->edit(AccessibilityNodeInfo.ACTION_COPY));
   addButton(editActions,"Paste",()->edit(AccessibilityNodeInfo.ACTION_PASTE));
   panel.addView(editActions);
  }
  LinearLayout actions=new LinearLayout(themed);
  if(!searchSession)addButton(actions,"Read buttons",this::readButtons);
  if(searchSession&&!searching)addButton(actions,"Back to TVSA",()->{
   stop();try{service.startActivity(new android.content.Intent(service,MainActivity.class)
    .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK|android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP));}
   catch(RuntimeException e){toast("Open TVSA to review the result.");}
  });
  addButton(actions,"Move",()->{bottom=!bottom;show(message,targets);});
  addButton(actions,"Close",this::stop);panel.addView(actions);
  int width=Math.min(dp(340),service.getResources().getDisplayMetrics().widthPixels-dp(24));
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(width,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
   WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.CENTER_HORIZONTAL|(bottom?Gravity.BOTTOM:Gravity.TOP);lp.y=dp(12);
  try{windows.addView(panel,lp);}catch(RuntimeException e){stop();toast("Android did not allow the manual helper window.");}
 }
 private void addButton(LinearLayout row,String title,Runnable action){
  Button button=new Button(row.getContext());button.setText(title);button.setAllCaps(false);button.setTextSize(12);button.setMinHeight(dp(48));
  if(JdfUi.mode(row.getContext())>=JdfUi.LIGHT){
   JdfUi ui=new JdfUi(row.getContext());
   ui.button(button,false,false);
   button.setBackground(new android.graphics.drawable.InsetDrawable(ui.ripple(0,R.color.ink,R.color.ink),dp(2),dp(4),dp(2),dp(4)));
   button.setPadding(dp(8),dp(8),dp(8),dp(8));
  }
  if(row.getOrientation()==LinearLayout.HORIZONTAL)row.addView(button,new LinearLayout.LayoutParams(0,-2,1));else row.addView(button,new LinearLayout.LayoutParams(-1,dp(52)));
  button.setOnClickListener(v->action.run());
 }
 private void afterHide(Runnable action){
  int token=++generation;hide();handler.postDelayed(()->{
   if(token!=generation||!active())return;
   if(!allowed()){stop();return;}
   action.run();
  },250);
 }
 private void clearPendingEdit(){if(pendingEdit!=null){pendingEdit.recycle();pendingEdit=null;}}
 static boolean editable(AccessibilityNodeInfo node,int action){
  if(node==null||!node.isFocused()||!node.isEditable()||!node.isEnabled()||!node.isVisibleToUser()||node.isPassword())return false;
  boolean advertised=false;
  for(AccessibilityNodeInfo.AccessibilityAction item:node.getActionList())if(item.getId()==action)advertised=true;
  return advertised&&(action!=AccessibilityNodeInfo.ACTION_COPY
   ||(node.getTextSelectionStart()>=0&&node.getTextSelectionEnd()>node.getTextSelectionStart()));
 }
 private void edit(int action){
  if(!active()||!allowed()){stop();return;}
  clearPendingEdit();
  try{pendingEdit=service.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);}catch(RuntimeException ignored){}
  if(!editable(pendingEdit,action)){
   clearPendingEdit();show(action==AccessibilityNodeInfo.ACTION_COPY
    ?"Select text in an editable field first. Password and unsupported fields are excluded."
    :"Focus an editable field first. Password and unsupported fields are excluded.",Collections.emptyList());return;
  }
  final int selectionStart=pendingEdit.getTextSelectionStart(),selectionEnd=pendingEdit.getTextSelectionEnd();
  afterHide(()->{
   AccessibilityNodeInfo current=null;String result="Focus or selection changed. Select the field and try again.";
   try{
    current=service.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
    if(pendingEdit!=null&&pendingEdit.refresh()&&current!=null&&pendingEdit.equals(current)
      &&editable(current,action)&&current.getTextSelectionStart()==selectionStart&&current.getTextSelectionEnd()==selectionEnd){
     boolean sent=current.performAction(action);
     result=sent?"Action accepted. Check the field to confirm the result.":"This app rejected the action. Use its text-selection menu.";
     LogStore.write(service,"Manual helper: "+(action==AccessibilityNodeInfo.ACTION_COPY?"copy":"paste")+(sent?" accepted; result unverified":" rejected"));
    }
   }catch(RuntimeException e){result="Text action unavailable. Use the app's text-selection menu.";}
   finally{if(current!=null)current.recycle();clearPendingEdit();}
   show(result,Collections.emptyList());
  });
 }
 private void readButtons(){afterHide(()->{
  try(Snapshot snapshot=new Snapshot(service.getRootInActiveWindow())){
   if(!snapshot.complete||!ManualActionPolicy.supported(snapshot.pkg)){
    show("No supported dialog is exposed. Use the device directly if Android hides its controls.",Collections.emptyList());return;
   }
   List<Target> choices=new ArrayList<>();
   for(int i=0;i<snapshot.nodes.size()&&choices.size()<8;i++){
    AccessibilityNodeInfo node=snapshot.nodes.get(i);
    if(eligible(node))choices.add(new Target(snapshot,i));
   }
   String app=snapshot.pkg;
   try{app=service.getPackageManager().getApplicationLabel(service.getPackageManager().getApplicationInfo(app,0)).toString();}catch(Exception ignored){}
   show(choices.isEmpty()?"No accessible buttons. A physical tap may be required.":app+" · Choose the exact button. Choices expire in 15 seconds.",choices);
  }catch(Exception e){show("Could not read this dialog. Try again or use a physical tap.",Collections.emptyList());}
 });}
 private static String label(AccessibilityNodeInfo node){
  CharSequence s=node.getText();if(s==null||s.length()==0)s=node.getContentDescription();return s==null?"":s.toString();
 }
 private static boolean eligible(AccessibilityNodeInfo node){
  String text=label(node);
  return !node.isPassword()&&!node.isEditable()&&node.isEnabled()&&node.isVisibleToUser()&&node.isClickable()
   &&!text.trim().isEmpty()&&text.length()<=100&&ManualActionPolicy.button(String.valueOf(node.getClassName()),node.getViewIdResourceName());
 }
 private void perform(Target target){afterHide(()->{
  String result="Dialog changed or choice expired. Read the buttons again.";
  try(Snapshot snapshot=new Snapshot(service.getRootInActiveWindow())){
   if(snapshot.complete&&ManualActionPolicy.live(target.created,SystemClock.elapsedRealtime(),ManualActionPolicy.CHOICE_MS)
     &&ManualActionPolicy.sameTarget(target.window,snapshot.window,target.pkg,snapshot.pkg,target.fingerprint,snapshot.fingerprint)
     &&target.index<snapshot.nodes.size()){
    AccessibilityNodeInfo node=snapshot.nodes.get(target.index);
    if(eligible(node)&&target.label.equals(label(node))){
     boolean sent=node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
     result=sent?"Action sent once. Check the original dialog to confirm the result.":"Android rejected the action. Use a physical tap on the device.";
     LogStore.write(service,sent?"Manual helper: requested button action; outcome unverified":"Manual helper: button action rejected");
    }
   }
  }catch(Exception e){result="Action unavailable. Use the device directly.";}
  show(result,Collections.emptyList());
 });}
 private void finishSearch(VisibilitySearch.Outcome outcome,String message){
  searching=false;searchRunning=false;VisibilitySearch.record(service,outcome,message);
  show(outcome.title+"\n"+message,Collections.emptyList());
 }
 private void searchSetting(){
  if(settingSent){finishSearch(ScreenShareSettings.value(service)==1?VisibilitySearch.Outcome.ENABLED:VisibilitySearch.Outcome.FOUND_UNCONFIRMED,ScreenShareSettings.value(service)==1?"Android confirmed the setting is on. Reconnect TeamViewer and check the picture; this does not fix every black screen.":"Switch action sent once. Check its state in Android Settings; no retry will be sent.");return;}
  if(SystemClock.elapsedRealtime()-searchStarted>60_000){finishSearch(VisibilitySearch.Outcome.INTERRUPTED,"Search timed out. Availability could not be confirmed. Review Developer options manually.");return;}
  try(Snapshot snapshot=new Snapshot(service.getRootInActiveWindow())){
   if(!"com.android.settings".equals(snapshot.pkg)){
    if(enteredSettings)finishSearch(VisibilitySearch.Outcome.INTERRUPTED,"You left Android Settings before the search finished. Try again and keep Developer options open.");
    else show("Waiting for Developer options…",Collections.emptyList());return;
   }
   enteredSettings=true;if(!snapshot.complete){finishSearch(VisibilitySearch.Outcome.UNAVAILABLE,"Android did not expose a complete page. Review Developer options manually.");return;}
   for(int i=0;i<snapshot.nodes.size();i++){
    AccessibilityNodeInfo title=snapshot.nodes.get(i);
    if(!title.isVisibleToUser()||!settingTitles.contains(normalize(label(title))))continue;
    settingFound=true;
    // Walk only a few ancestors of this exact title. Never pick a switch elsewhere on the page.
    String path=snapshot.paths.get(i);
    for(int level=0;level<3&&path.contains("/");level++){
     path=path.substring(0,path.lastIndexOf('/'));AccessibilityNodeInfo toggle=null,row=null;int count=0;
     for(int j=0;j<snapshot.nodes.size();j++){
      if(snapshot.paths.get(j).equals(path))row=snapshot.nodes.get(j);
      if(snapshot.paths.get(j).startsWith(path+"/")){
       AccessibilityNodeInfo n=snapshot.nodes.get(j);
       if(n.isCheckable()&&n.isVisibleToUser()){toggle=n;count++;}
      }
     }
     if(count!=1||toggle==null)continue;
     if(toggle.isChecked()){finishSearch(VisibilitySearch.Outcome.ALREADY_ENABLED,"Found the option with its switch already on. No change was made.");return;}
     AccessibilityNodeInfo action=toggle.isClickable()?toggle:row;
     if(action==null||!action.isEnabled()||!action.isClickable()){finishSearch(VisibilitySearch.Outcome.FOUND_UNCONFIRMED,"The option is present but Android does not allow changing it here. Review it manually.");return;}
     // This scan already runs after removing the panel. Act on the exact freshly
     // identified preference, without a second asynchronous gap or stale list index.
     if(!title.refresh()||!settingTitles.contains(normalize(label(title)))||!toggle.refresh()
       ||!action.refresh()||!action.isEnabled()||!action.isVisibleToUser()){
      finishSearch(VisibilitySearch.Outcome.FOUND_UNCONFIRMED,"The option was found, but the page changed before activation. Review its switch manually.");return;
     }
     if(toggle.isChecked()){finishSearch(VisibilitySearch.Outcome.ALREADY_ENABLED,"Found the option with its switch already on. No change was made.");return;}
     settingSent=true;boolean sent=action.performAction(AccessibilityNodeInfo.ACTION_CLICK);
     LogStore.write(service,sent?"Requested screen-share protection setting change once":"Screen-share setting action rejected");
     if(sent)show("Checking the screen-share setting…",Collections.emptyList());
     else finishSearch(VisibilitySearch.Outcome.FOUND_UNCONFIRMED,"Android rejected the setting change. Review its switch manually.");
     return;
    }
    finishSearch(VisibilitySearch.Outcome.FOUND_UNCONFIRMED,"Found the setting, but could not identify its switch safely. Change it manually.");return;
   }
   if(scrolls++>=45){finishSearch(VisibilitySearch.Outcome.NOT_FOUND,"Not found within the search limit. It may be unavailable, named differently or outside the pages checked. Review Developer options manually.");return;}
   unchangedPages=snapshot.fingerprint.equals(lastSearchFingerprint)?unchangedPages+1:0;lastSearchFingerprint=snapshot.fingerprint;
   if(unchangedPages>=3){finishSearch(VisibilitySearch.Outcome.NOT_FOUND,"Not found on the pages checked; Settings stopped scrolling. This does not prove the option is absent. Review Developer options manually.");return;}
   // Samsung wraps its preference list in a scrollable collapsing-header container.
   // Scroll the inner list first; the outer container may acknowledge without moving it.
   for(int i=snapshot.nodes.size()-1;i>=0;i--){
    AccessibilityNodeInfo node=snapshot.nodes.get(i);
    if(node.isScrollable()&&node.isVisibleToUser()&&node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)){
     show("Finding the screen-share setting… Page "+scrolls,Collections.emptyList());return;
    }
   }
   finishSearch(VisibilitySearch.Outcome.NOT_FOUND,"Not found on the accessible pages. It may be unavailable or named differently. Review Developer options manually.");
  }catch(Exception e){finishSearch(VisibilitySearch.Outcome.UNAVAILABLE,"Settings search unavailable. Review Developer options manually.");}
 }
 private void finishSleep(SleepSearch.Result result){
  searching=false;searchRunning=false;sleepRunning=false;
  SleepSearch.save(service,result);
  show(result.label+"\n"+SleepSearch.detail(result),Collections.emptyList());
 }
 private void searchSleepSetting(){
  long now=SystemClock.elapsedRealtime();
  if(settingSent&&now-sleepClickAt>=5_000L){finishSleep(SleepSearch.Result.UNCONFIRMED);return;}
  if(now-searchStarted>=60_000L){
   finishSleep(settingFound?SleepSearch.Result.UNCONFIRMED:enteredSettings?SleepSearch.Result.NOT_FOUND:SleepSearch.Result.STOPPED);return;
  }
  try(Snapshot snapshot=new Snapshot(service.getRootInActiveWindow())){
   if(snapshot.pkg.isEmpty()){
    show("Waiting for the Settings screen…",Collections.emptyList());return;
   }
   if(!Set.of("com.android.settings","com.samsung.android.lool").contains(snapshot.pkg)){
    if(enteredSettings)finishSleep(settingFound?SleepSearch.Result.UNCONFIRMED:SleepSearch.Result.STOPPED);
    else show("Waiting for Android Settings…",Collections.emptyList());
    return;
   }
   enteredSettings=true;
   if(!snapshot.complete){finishSleep(settingFound?SleepSearch.Result.UNCONFIRMED:SleepSearch.Result.UNAVAILABLE);return;}
   for(int i=0;i<snapshot.nodes.size();i++){
    AccessibilityNodeInfo title=snapshot.nodes.get(i);
    if(!title.isVisibleToUser()||!SLEEP_TITLES.contains(normalize(label(title))))continue;
    settingFound=true;
    SleepControl control=findSleepControl(snapshot,i);
    AccessibilityNodeInfo toggle=control==null?null:control.switchNode();
    if(toggle==null||!title.refresh()||!title.isVisibleToUser()||!SLEEP_TITLES.contains(normalize(label(title)))
      ||!toggle.refresh()||!toggle.isVisibleToUser()||!toggle.isCheckable()){
     finishSleep(SleepSearch.Result.UNCONFIRMED);return;
    }
    if(!toggle.isChecked()){
     finishSleep(settingSent?SleepSearch.Result.TURNED_OFF:SleepSearch.Result.ALREADY_OFF);return;
    }
    if(!settingSent){
     settingSent=true;sleepClickAt=now;
     AccessibilityNodeInfo action=toggle.isClickable()?toggle:control.row();
     if(!toggle.isEnabled()||action==null||!action.refresh()||!action.isVisibleToUser()
       ||!action.isEnabled()||!action.isClickable()||!toggle.isChecked()
       ||!action.performAction(AccessibilityNodeInfo.ACTION_CLICK)){
      finishSleep(SleepSearch.Result.UNCONFIRMED);return;
     }
    }
    show("Checking whether the switch is off…",Collections.emptyList());return;
   }
   if(settingSent){
    show("Checking whether the switch is off…",Collections.emptyList());return;
   }
   if(openSleepPage(snapshot)){
    lastSearchFingerprint="";unchangedPages=0;
    show("Opening Samsung battery settings…",Collections.emptyList());return;
   }
   unchangedPages=snapshot.fingerprint.equals(lastSearchFingerprint)?unchangedPages+1:0;
   lastSearchFingerprint=snapshot.fingerprint;
   if(scrolls++<36&&unchangedPages<3){
    for(int i=snapshot.nodes.size()-1;i>=0;i--){
     AccessibilityNodeInfo node=snapshot.nodes.get(i);
     if(node.isScrollable()&&node.isVisibleToUser()&&node.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)){
      show("Finding Put unused apps to sleep…",Collections.emptyList());return;
     }
    }
   }
   // Wait for Settings to load before treating a static page as a miss.
   if(unchangedPages>=3||scrolls>=36)finishSleep(SleepSearch.Result.NOT_FOUND);
   else show("Finding Put unused apps to sleep…",Collections.emptyList());
  }catch(Exception e){
   finishSleep(settingFound?SleepSearch.Result.UNCONFIRMED:SleepSearch.Result.UNAVAILABLE);
  }
 }
 private record SleepControl(AccessibilityNodeInfo switchNode,AccessibilityNodeInfo row){}
 private SleepControl findSleepControl(Snapshot snapshot,int titleIndex){
  AccessibilityNodeInfo title=snapshot.nodes.get(titleIndex);
  if(isVisibleSwitch(title))return new SleepControl(title,null);
  String path=snapshot.paths.get(titleIndex);
  for(int level=0;level<3&&path.contains("/");level++){
   path=path.substring(0,path.lastIndexOf('/'));
   AccessibilityNodeInfo toggle=null;
   for(int i=0;i<snapshot.nodes.size();i++){
    AccessibilityNodeInfo node=snapshot.nodes.get(i);
    if(!snapshot.paths.get(i).startsWith(path+"/")||!node.isVisibleToUser()||!node.isCheckable())continue;
    if(toggle!=null||!isVisibleSwitch(node))return null;
    toggle=node;
   }
   if(toggle!=null){
    int rowIndex=snapshot.paths.indexOf(path);
    AccessibilityNodeInfo row=rowIndex>=0?snapshot.nodes.get(rowIndex):null;
    if(row!=null&&(row.isScrollable()||row.isEditable()||row.isCheckable()))row=null;
    return new SleepControl(toggle,row);
   }
  }
  return null;
 }
 private static boolean isVisibleSwitch(AccessibilityNodeInfo node){
  return node.isVisibleToUser()&&node.isCheckable()&&("android.widget.Switch".contentEquals(String.valueOf(node.getClassName()))
    ||String.valueOf(node.getClassName()).endsWith(".SwitchCompat"));
 }
 private boolean openSleepPage(Snapshot snapshot){
  for(int page=0;page<SLEEP_PAGES.size();page++){
   if(sleepPagesOpened.contains(page))continue;
   Set<String> labels=SLEEP_PAGES.get(page);
   for(int i=0;i<snapshot.nodes.size();i++){
    AccessibilityNodeInfo title=snapshot.nodes.get(i);
    if(!title.isVisibleToUser()||!labels.contains(normalize(label(title))))continue;
    AccessibilityNodeInfo action=sleepPageAction(snapshot,i);
    if(action!=null&&title.refresh()&&title.isVisibleToUser()&&labels.contains(normalize(label(title)))
      &&action.refresh()&&action.isVisibleToUser()&&action.isEnabled()&&action.isClickable()&&!action.isCheckable()
      &&action.performAction(AccessibilityNodeInfo.ACTION_CLICK)){
     sleepPagesOpened.add(page);return true;
    }
   }
  }
  return false;
 }
 private AccessibilityNodeInfo sleepPageAction(Snapshot snapshot,int titleIndex){
  AccessibilityNodeInfo title=snapshot.nodes.get(titleIndex);
  if(title.isCheckable()||title.isEditable()||title.isPassword())return null;
  if(title.isClickable())return title;
  String path=snapshot.paths.get(titleIndex);
  for(int level=0;level<2&&path.contains("/");level++){
   path=path.substring(0,path.lastIndexOf('/'));
   int index=snapshot.paths.indexOf(path);
   if(index<0)return null;
   AccessibilityNodeInfo parent=snapshot.nodes.get(index);
   if(parent.isScrollable()||parent.isCheckable())return null;
   if(parent.isClickable())return parent;
  }
  return null;
 }
 private static String normalize(String text){return text.trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 private static final class Target {
  final String pkg,fingerprint,label;final int window,index;final long created=SystemClock.elapsedRealtime();
  Target(Snapshot snapshot,int index){this.index=index;pkg=snapshot.pkg;window=snapshot.window;fingerprint=snapshot.fingerprint;label=ManualSupport.label(snapshot.nodes.get(index));}
 }
 private static final class Snapshot implements AutoCloseable {
  final List<AccessibilityNodeInfo> nodes=new ArrayList<>();final List<String> paths=new ArrayList<>();
  String pkg="",fingerprint="";int window=-1;boolean complete=true;
  Snapshot(AccessibilityNodeInfo root)throws Exception{
   if(root==null){complete=false;return;}
   try{
    pkg=String.valueOf(root.getPackageName());window=root.getWindowId();
    MessageDigest digest=MessageDigest.getInstance("SHA-256");visit(root,"0",0,digest);
    fingerprint=Arrays.toString(digest.digest());
   }catch(Exception e){if(!nodes.contains(root))root.recycle();close();throw e;}
  }
  private void visit(AccessibilityNodeInfo node,String path,int depth,MessageDigest digest){
   // Android can expose a child count containing inaccessible/off-screen children.
   // Preserve that gap in the fingerprint; never infer or act on the missing node.
   if(node==null){digest.update((path+"|unavailable\0").getBytes(StandardCharsets.UTF_8));return;}
   if(nodes.size()>=500||depth>32){complete=false;node.recycle();return;}
   nodes.add(node);paths.add(path);Rect bounds=new Rect();node.getBoundsInScreen(bounds);
   String content=node.isPassword()||node.isEditable()?"":label(node);
   if(content.length()>2048){complete=false;content="";}
   String state=path+"|"+node.getViewIdResourceName()+"|"+node.getClassName()+"|"+content+"|"+bounds+"|"+node.isEnabled()+"|"+node.isChecked()+"|"+node.isVisibleToUser();
   digest.update(state.getBytes(StandardCharsets.UTF_8));digest.update((byte)0);
   int count=node.getChildCount();if(count>500)complete=false;
   for(int i=0;i<Math.min(count,500)&&complete;i++)visit(node.getChild(i),path+"/"+i,depth+1,digest);
  }
  public void close(){for(AccessibilityNodeInfo node:nodes)node.recycle();nodes.clear();}
 }
}
