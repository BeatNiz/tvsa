package com.batvss.app;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.DateFormat;
import java.util.Date;

public class MainActivity extends Activity {
 private TextView protectionText,visibilityText,sleepStatus;
 private Button visibilityButton;
 private boolean resumed;
 private TextView statusTitle,lastEvent;private Button controlButton;
 private boolean settingsPage; private TextView diagnosticsText;
 private boolean dark; private int themeMode;
 private int ink,muted,card,border,brandInk,statusBg,statusBorder,primaryBg,primaryInk;
 private JdfUi ui;
 private LinearLayout settingsRoot;
 private boolean stackActions;
 @Override protected void attachBaseContext(Context base){super.attachBaseContext(JdfUi.configured(base));}
 private AlertDialog.Builder dialogBuilder(){return ui==null?new AlertDialog.Builder(this):ui.new Dialog();}
 private void configureAppearance(){
  themeMode=JdfUi.mode(this);
  if(themeMode>=JdfUi.LIGHT){
   ui=new JdfUi(this);
   dark=themeMode==JdfUi.DARK;
   setTheme(R.style.JdfTheme);
   ink=getColor(R.color.ink);muted=getColor(R.color.muted);card=getColor(R.color.paper);
   border=getColor(R.color.hairline);primaryInk=getColor(R.color.on_primary);
   android.content.res.Configuration config=getResources().getConfiguration();
   stackActions=config.screenWidthDp<320 || config.fontScale>1.15f;
   return;
  }
  boolean systemDark=(getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
  dark=themeMode==2 || (themeMode==0 && systemDark);
  setTheme(dark?R.style.AppThemeDark:R.style.AppTheme);
  ink=Color.parseColor(dark?"#F6F1EA":"#17191C");
  muted=Color.parseColor(dark?"#BEB3A8":"#65616A");
  card=Color.parseColor(dark?"#222429":"#FFFFFF");
  border=Color.parseColor(dark?"#3A3C42":"#ECE6E0");
  brandInk=Color.parseColor(dark?"#FFCB9A":"#5D2A1A");
  statusBg=Color.parseColor(dark?"#33271F":"#FDEEE3");
  statusBorder=Color.parseColor(dark?"#60412B":"#EDCCB4");
  primaryBg=Color.parseColor(dark?"#FFB46B":"#17191C");
  primaryInk=Color.parseColor(dark?"#21160E":"#FFFFFF");
 }
 private void selectTheme(int mode){
  if(mode==themeMode)return;
  State.prefs(this).edit().putInt("appearance",mode).apply();
  recreate();
 }
 private void addJdfHeader(){
  page.setClipToPadding(false);
  LinearLayout bar=new LinearLayout(this);
  bar.setGravity(Gravity.CENTER_VERTICAL);bar.setBackgroundColor(card);
  bar.setPadding(dp(16),dp(4),dp(12),dp(4));bar.setMinimumHeight(dp(60));
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.jdf_logo);
  logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  bar.addView(logo,dp(32),dp(32));
  TextView product=new TextView(this);product.setText(R.string.product_name);ui.title(product,20);
  product.setPadding(dp(8),0,0,0);bar.addView(product,new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(ui.icon(dark?R.drawable.ic_sun:R.drawable.ic_moon,
    getString(dark?R.string.switch_to_light:R.string.switch_to_dark),
    v->selectTheme(dark?JdfUi.LIGHT:JdfUi.DARK)),dp(48),dp(48));
  bar.addView(ui.icon(settingsPage?R.drawable.ic_back:R.drawable.ic_settings,settingsPage?"Back":"Settings",
    v->{settingsPage=!settingsPage;build();updateStatus();}),dp(48),dp(48));
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
  params.setMargins(-dp(16),0,-dp(16),0);page.addView(bar,params);
  View line=new View(this);line.setBackgroundColor(border);
  params=new LinearLayout.LayoutParams(-1,1);params.setMargins(-dp(16),0,-dp(16),0);page.addView(line,params);
  if(settingsPage){
   TextView title=text("Settings",28,ink);ui.title(title,28);title.setPadding(0,dp(16),0,0);
  }
 }
 private void chooseAppearance(){
  dialogBuilder().setTitle("Appearance")
   .setSingleChoiceItems(getResources().getStringArray(R.array.appearance_choices),themeMode,(dialog,which)->{
    dialog.dismiss();
    selectTheme(which);
   }).setNegativeButton("Cancel",null).show();
 }
 private LinearLayout page;private TextView stateText,permissionText;private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable refresh=new Runnable(){public void run(){updateStatus();handler.postDelayed(this,2000);}};
 private int setupStep=-1;
 private AlertDialog setupDialog;
 private static final int FIRST_MANUAL_STEP=5;
 private static final int EXPORT=90,NOTIFICATIONS=91;
 private static final String[] STEPS={"Accessibility","Notification access","Display over other apps","Battery optimization","Notifications","Manufacturer startup settings","TeamViewer Host settings"};
 private static final String[] HELP={
  "Enable TVSA screen-sharing assistant under installed accessibility services. TVSA inspects permission dialogs and confirms recognized TeamViewer requests while running. It does not record or upload screen contents.",
  "Allow TVSA Host monitor. Android grants broad notification access; TVSA only checks Host service notifications and does not store message contents.",
  "Allow TVSA to display over other apps. This permission helps Android allow Host recovery from the background. The separate manual support panel appears only when you start it and closes automatically.",
  "Allow unrestricted battery use for TVSA. Also disable unused-app permission removal in App info. Manufacturer restrictions may still delay monitoring.",
  "Allow TVSA notifications so the running state and Stop action remain visible.",
  "If your device has Auto-start, Sleeping apps or Deep sleeping apps, allow TVSA and TeamViewer Host. These controls differ by manufacturer. TVSA cannot verify all of them.",
  "For TeamViewer Host: enable notifications, allow unrestricted battery use and disable unused-app permission removal. Complete Host account assignment in TeamViewer itself. TVSA never handles your TeamViewer credentials."};
 @Override public void onCreate(Bundle b){configureAppearance();super.onCreate(b);if(Build.VERSION.SDK_INT>=31)getSplashScreen().setOnExitAnimationListener(splash->{
  splash.animate().alpha(0f).setDuration(180).withEndAction(splash::remove).start();
 });if(b!=null)settingsPage=b.getBoolean("settingsPage",false);build();if("REVIEW_PAUSE".equals(getIntent().getAction())){getIntent().setAction(null);handler.post(this::stopAssistant);}if(b!=null)setupStep=b.getInt("step",-1);}
 @Override public void onSaveInstanceState(Bundle out){out.putBoolean("settingsPage",settingsPage);out.putInt("step",setupStep);super.onSaveInstanceState(out);}
 @Override protected void onResume(){super.onResume();resumed=true;if(State.enabled(this)&&!MonitorService.active){LifecycleAudit.event(this,"Recovering requested monitor after user opened TVSA");State.start(this);}handler.post(refresh);if(setupStep>=0)showStep();}
 @Override protected void onPause(){resumed=false;handler.removeCallbacks(refresh);super.onPause();}
 @Override protected void onDestroy(){
  if(setupDialog!=null)setupDialog.dismiss();
  super.onDestroy();
 }
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(6),0,dp(6));if(ui!=null){ui.body(t);if(size<13){t.setTextSize(13);t.setTextColor(muted);}t.setPadding(0,dp(4),0,dp(4));}page.addView(t);return t;}
 private void heading(String s){
  if(ui!=null){
   page=homeCard(settingsRoot,12);
   TextView label=text(s,13,muted);ui.label(label);label.setPadding(0,0,0,dp(8));
   return;
  }
  TextView t=text(s,23,ink);t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));t.setTextSize(18);t.setPadding(0,dp(22),0,dp(8));}
 private GradientDrawable surface(int color,int stroke,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(stroke!=0)g.setStroke(dp(1),stroke);return g;}
 private int blend(int a,int b,float amount){return Color.rgb((int)(Color.red(a)*(1-amount)+Color.red(b)*amount),(int)(Color.green(a)*(1-amount)+Color.green(b)*amount),(int)(Color.blue(a)*(1-amount)+Color.blue(b)*amount));}
 private GradientDrawable polished(int color,int stroke,int radius){
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{blend(color,Color.WHITE,dark?.045f:.015f),color});
  g.setCornerRadius(dp(radius));g.setStroke(dp(1),stroke);return g;
 }
 private void panel(TextView view,boolean accent){
  if(ui!=null){view.setPadding(0,dp(4),0,dp(8));return;}
  GradientDrawable base=polished(accent?statusBg:card,accent?statusBorder:border,18);
  if(accent){
   GradientDrawable stripe=surface(brandInk,0,2);
   android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{base,stripe});
   layers.setLayerWidth(1,dp(3));layers.setLayerGravity(1,Gravity.LEFT|Gravity.FILL_VERTICAL);layers.setLayerInset(1,dp(10),dp(20),0,dp(20));view.setBackground(layers);
  }else view.setBackground(base);
  view.setPadding(dp(accent?24:18),dp(18),dp(18),dp(18));view.setElevation(dp(1));
 }
 private Button button(String title,Runnable action){Button b=new Button(this);b.setText(title);b.setAllCaps(false);boolean primary=title.equals("Start assistant");
  if(ui!=null){
   ui.button(b,primary,"Clear event log".equals(title));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(4);
   page.addView(b,p);b.setOnClickListener(v->action.run());
   if(title.equals("Connection help"))icon(b,R.drawable.ic_help,ink);
   return b;
  }
  b.setTextColor(primary?primaryInk:ink);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));b.setLetterSpacing(.015f);b.setElevation(dp(primary?2:1));
  int fill=primary?primaryBg:card;int edge=primary?blend(primaryBg,brandInk,.35f):blend(border,brandInk,.12f);
  android.graphics.drawable.RippleDrawable ripple=new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(primary?0x22000000:(dark?0x24FFCB9A:0x185D2A1A)),polished(fill,edge,16),surface(Color.WHITE,0,16));
  b.setBackground(ripple);b.setPadding(dp(20),dp(14),dp(20),dp(14));b.setMinHeight(dp(54));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(12);page.addView(b,p);b.setOnClickListener(v->action.run());if(title.equals("Connection help"))icon(b,R.drawable.ic_help,ink);return b;
 }
 private void icon(Button button,int resource,int color){
  android.graphics.drawable.Drawable d=getDrawable(resource).mutate();d.setTint(color);d.setBounds(0,0,dp(18),dp(18));button.setCompoundDrawablesRelative(d,null,null,null);button.setCompoundDrawablePadding(dp(8));
 }
 private void enter(View view){
  if(!android.animation.ValueAnimator.areAnimatorsEnabled())return;
  if(ui!=null){
   view.setAlpha(0f);view.animate().alpha(1).setDuration(180).setInterpolator(new android.view.animation.PathInterpolator(.23f,1,.32f,1)).start();
   return;
  }
  view.setAlpha(0f);view.setTranslationY(dp(8));view.animate().alpha(1f).translationY(0).setDuration(240).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
 }
 private void styleInput(EditText input){
  if(ui!=null){ui.input(input);input.setTypeface(Typeface.MONOSPACE);return;}
  android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();
  states.addState(new int[]{android.R.attr.state_focused},polished(card,brandInk,14));states.addState(new int[]{},polished(card,border,14));input.setBackground(states);
  input.setTextColor(ink);input.setHintTextColor(muted);input.setTextSize(15);input.setPadding(dp(16),dp(15),dp(16),dp(15));input.setMinHeight(dp(56));
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=dp(6);input.setLayoutParams(params);
 }
 @Override public void onBackPressed(){if(settingsPage){settingsPage=false;build();updateStatus();}else super.onBackPressed();}
 private void build(){
  sleepStatus=null;visibilityText=null;visibilityButton=null;protectionText=null;stateText=null;permissionText=null;diagnosticsText=null;statusTitle=null;lastEvent=null;controlButton=null;
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);if(ui!=null)scroll.setBackgroundColor(getColor(R.color.fog));else scroll.setBackground(new JupiterBackdrop(dark));
  page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);if(ui!=null)page.setPadding(dp(16),0,dp(16),settingsPage?dp(24):0);else page.setPadding(dp(20),dp(settingsPage?16:8),dp(20),dp(settingsPage?28:8));
  android.widget.FrameLayout wrapper=new android.widget.FrameLayout(this);wrapper.addView(page,new android.widget.FrameLayout.LayoutParams(Math.min(getResources().getDisplayMetrics().widthPixels,dp(600)),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));scroll.addView(wrapper);setContentView(scroll);
  if(Build.VERSION.SDK_INT>=29)scroll.setForceDarkAllowed(false);
  getWindow().setStatusBarColor(ui!=null?card:dark?Color.rgb(22,39,53):Color.rgb(246,232,218));
  getWindow().setNavigationBarColor(ui!=null?getColor(R.color.fog):dark?Color.rgb(17,24,34):Color.rgb(233,240,244));
  if(Build.VERSION.SDK_INT>=30){
   WindowInsetsController controller=getWindow().getInsetsController();
   if(controller!=null){int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(dark?0:flags,flags);}
  }else{int flags=dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;if(!dark&&Build.VERSION.SDK_INT>=27)flags|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;getWindow().getDecorView().setSystemUiVisibility(flags);}
  scroll.setOnApplyWindowInsetsListener((v,i)->{
   if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);}
   else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
   return i;
  });
  if(ui!=null)addJdfHeader();else{
  LinearLayout brand=new LinearLayout(this);brand.setGravity(Gravity.CENTER_VERTICAL);
  ImageView planet=new ImageView(this);planet.setImageResource(R.drawable.app_logo);planet.setScaleType(ImageView.ScaleType.FIT_CENTER);planet.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  LinearLayout.LayoutParams planetParams=new LinearLayout.LayoutParams(dp(settingsPage?72:60),dp(settingsPage?80:60));planetParams.setMarginEnd(0);brand.addView(planet,planetParams);
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.tvsa_wordmark);logo.setScaleType(ImageView.ScaleType.MATRIX);
  // Keep the wordmark next to the planet; leave unused width toward Settings.
  logo.addOnLayoutChangeListener((v,l,t,r,b,oldL,oldT,oldR,oldB)->{
   android.graphics.drawable.Drawable artwork=logo.getDrawable();
   float scale=Math.min((float)(r-l)/artwork.getIntrinsicWidth(),(float)(b-t)/artwork.getIntrinsicHeight());
   android.graphics.Matrix matrix=new android.graphics.Matrix();matrix.setScale(scale,scale);
   matrix.postTranslate(0,((b-t)-artwork.getIntrinsicHeight()*scale)/2f);logo.setImageMatrix(matrix);
  });logo.setContentDescription("TVSA — TeamViewer Support App");
  LinearLayout.LayoutParams logoParams=new LinearLayout.LayoutParams(0,dp(settingsPage?62:52),1);logoParams.setMarginEnd(dp(12));brand.addView(logo,logoParams);
  ImageButton gear=new ImageButton(this);gear.setImageResource(settingsPage?R.drawable.ic_back:R.drawable.ic_settings);gear.setImageTintList(android.content.res.ColorStateList.valueOf(ink));gear.setPadding(dp(12),dp(12),dp(12),dp(12));
  gear.setContentDescription(settingsPage?"Back":"Settings");gear.setTooltipText(settingsPage?"Back":"Settings");
  gear.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x228AC7D9),surface(card,border,24),surface(Color.WHITE,0,24)));
  brand.addView(gear,new LinearLayout.LayoutParams(dp(48),dp(48)));page.addView(brand);
  gear.setOnClickListener(v->{settingsPage=!settingsPage;build();updateStatus();});
  if(settingsPage){TextView title=text("Settings",30,ink);title.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));title.setPadding(0,dp(20),0,0);text("Make it work your way",12,muted);}

  }
  enter(page);
  if(settingsPage){settingsRoot=page;buildSettings();return;}
  settingsRoot=null;
  LinearLayout root=page;
  LinearLayout hero=homeCard(root,12);page=hero;
  if(ui!=null){
   LinearLayout row=new LinearLayout(this);
   row.setOrientation(stackActions?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
   row.setGravity(Gravity.CENTER_VERTICAL);hero.addView(row);
   TextView label=new TextView(this);label.setText(R.string.assistant_status);ui.label(label);
   label.setPadding(0,0,dp(8),stackActions?dp(8):0);
   row.addView(label,stackActions?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
   statusTitle=new TextView(this);statusTitle.setGravity(Gravity.CENTER);
   if(!stackActions)statusTitle.setMaxWidth(dp(Math.min(276,getResources().getConfiguration().screenWidthDp-184)));
   row.addView(statusTitle,-2,-2);
  }else{
  TextView statusLabel=text("ASSISTANT STATUS",10,muted);statusLabel.setLetterSpacing(.12f);statusLabel.setPadding(0,0,0,dp(3));
  statusTitle=text("Checking status",21,ink);statusTitle.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));statusTitle.setPadding(0,0,0,dp(3));
  }
  stateText=text("",13,muted);stateText.setPadding(0,ui!=null?dp(8):0,0,0);stateText.setMaxLines(ui!=null?3:2);stateText.setEllipsize(android.text.TextUtils.TruncateAt.END);
  lastEvent=text("",11,muted);lastEvent.setVisibility(View.GONE);
  // Full status and last confirmation remain available without making the overview grow.
  hero.setOnClickListener(v->dialogBuilder().setTitle(statusTitle.getText()).setMessage(stateText.getText()+"\n\n"+lastEvent.getText()).setPositiveButton("Done",null).show());
  if(ui==null)hero.setContentDescription("Assistant status. Tap for details.");
  else hero.setTooltipText(getString(R.string.assistant_details));
  controlButton=button("Start assistant",()->{if(State.enabled(this))stopAssistant();else startAssistant();});compactButton(controlButton);
  LinearLayout readiness=homeCard(root,10);page=readiness;
  TextView readinessTitle=text(getString(R.string.readiness),16,ink);if(ui!=null)ui.label(readinessTitle);else readinessTitle.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));readinessTitle.setPadding(0,0,0,dp(4));
  permissionText=text("",13,muted);permissionText.setPadding(0,0,0,0);if(ui==null)permissionText.setLineSpacing(dp(1),1);
  LinearLayout quick=new LinearLayout(this);quick.setOrientation(stackActions?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
  Button setup=button("Review setup",()->{setupStep=0;showStep();});page.removeView(setup);compactButton(setup);
  Button host=button("Open Host",()->{Intent launch=getPackageManager().getLaunchIntentForPackage(State.HOST);if(launch!=null)open(launch);else toast("Install TeamViewer Host first.");});page.removeView(host);compactButton(host);
  LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,-2,1);left.setMarginEnd(dp(4));LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-2,1);right.setMarginStart(dp(4));if(stackActions){quick.addView(setup,-1,-2);quick.addView(host,-1,-2);}else{quick.addView(setup,left);quick.addView(host,right);}
  LinearLayout.LayoutParams quickParams=new LinearLayout.LayoutParams(-1,-2);quickParams.topMargin=dp(8);page.addView(quick,quickParams);
  LinearLayout visibility=homeCard(root,10);visibility.setOrientation(stackActions?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);visibility.setGravity(Gravity.CENTER_VERTICAL);visibility.setElevation(0);
  LinearLayout caption=new LinearLayout(this);caption.setOrientation(LinearLayout.VERTICAL);visibility.addView(caption,stackActions?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));page=caption;
  TextView visibilityTitle=text("Black or hidden screen?",16,ink);if(ui!=null)ui.label(visibilityTitle);else visibilityTitle.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));visibilityTitle.setPadding(0,0,0,dp(3));
  visibilityText=text("",12,muted);visibilityText.setPadding(0,0,0,0);visibilityText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  caption.setOnClickListener(v->dialogBuilder().setTitle("Screen visibility").setMessage(VisibilitySearch.summary(this)).setPositiveButton("Find and enable",(d,w)->screenSharingCompatibility()).setNegativeButton("Close",null).show());
  caption.setContentDescription("Screen visibility. Tap for the last result and details.");
  page=visibility;visibilityButton=button("Find option",this::screenSharingCompatibility);compactButton(visibilityButton);
  LinearLayout.LayoutParams visibilityAction=new LinearLayout.LayoutParams(stackActions?-1:dp(ui!=null?112:104),-2);visibilityAction.setMarginStart(stackActions?0:dp(ui!=null?8:10));visibilityButton.setLayoutParams(visibilityAction);
  if(ui==null)visibilityButton.setTextSize(13);visibilityButton.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout tools=new LinearLayout(this);tools.setOrientation(LinearLayout.VERTICAL);if(ui!=null)tools.setPadding(dp(16),0,dp(16),dp(24));else tools.setPadding(dp(20),0,dp(20),dp(20));page=tools;
  LinearLayout sleep=homeCard(tools,8);
  sleep.setOrientation(stackActions?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);
  sleep.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout sleepCaption=new LinearLayout(this);
  sleepCaption.setOrientation(LinearLayout.VERTICAL);
  sleep.addView(sleepCaption,stackActions?new LinearLayout.LayoutParams(-1,-2):new LinearLayout.LayoutParams(0,-2,1));
  page=sleepCaption;
  TextView sleepTitle=text(sleepProtectionTitle(),16,ink);
  if(ui!=null)ui.label(sleepTitle);else sleepTitle.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  sleepTitle.setPadding(0,0,0,dp(3));
  sleepStatus=text(isSamsung()?"Device Care battery settings":"TVSA and TeamViewer Host",12,muted);
  sleepStatus.setPadding(0,0,0,0);
  sleepStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
  page=sleep;
  Button sleepButton=button("Review",this::showSleepProtection);
  compactButton(sleepButton);
  LinearLayout.LayoutParams sleepAction=new LinearLayout.LayoutParams(stackActions?-1:dp(ui!=null?112:104),-2);
  sleepAction.setMarginStart(stackActions?0:dp(ui!=null?8:10));
  sleepButton.setLayoutParams(sleepAction);
  if(ui==null)sleepButton.setTextSize(13);
  page=tools;
  button("USSD protection",this::chooseUssdProtection);
  protectionText=text(UssdProtection.summary(this),11,muted);
  button("Connection help",this::connectionHelp);
  text("Black screen or connection stuck? Start here.",11,muted);
  button("Remote touch help",this::remoteTouchHelp);
  TextView hint=text("Theme, startup and diagnostics are in Settings.",11,muted);hint.setGravity(Gravity.CENTER);hint.setPadding(dp(4),dp(20),dp(4),0);
  FrameLayout toolsWrapper=new FrameLayout(this);toolsWrapper.addView(tools,new FrameLayout.LayoutParams(Math.min(getResources().getDisplayMetrics().widthPixels,dp(600)),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL));
  scroll.setOnApplyWindowInsetsListener(null);scroll.setPadding(0,0,0,0);
  ((ViewGroup)scroll.getParent()).removeView(scroll);
  HomeDashboard dashboard=new HomeDashboard(this,scroll,toolsWrapper);
  if(ui!=null)dashboard.setBackgroundColor(getColor(R.color.fog));else dashboard.setBackground(new JupiterBackdrop(dark));
  dashboard.setOnApplyWindowInsetsListener((v,i)->{
   if(Build.VERSION.SDK_INT>=30){android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);}
   else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
   return i;
  });
  setContentView(dashboard);dashboard.requestApplyInsets();
  updateStatus();
 }
 private LinearLayout homeCard(LinearLayout parent,int gap){
  LinearLayout cardView=new LinearLayout(this);cardView.setOrientation(LinearLayout.VERTICAL);cardView.setPadding(dp(14),dp(10),dp(14),dp(12));
  if(ui!=null){
   cardView.setPadding(dp(16),dp(12),dp(16),dp(8));
   cardView.setBackground(ui.shape(R.color.paper,R.color.hairline,12));
   gap=parent==settingsRoot?12:8;
  }else cardView.setBackground(polished(card,border,20));
  LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=dp(gap);parent.addView(cardView,params);return cardView;
 }
 private void compactButton(Button button){
  button.setMinHeight(dp(48));button.setMinimumHeight(dp(48));button.setTextSize(14);button.setPadding(dp(12),dp(8),dp(12),dp(8));
  LinearLayout.LayoutParams params=(LinearLayout.LayoutParams)button.getLayoutParams();params.topMargin=dp(8);button.setLayoutParams(params);
 }

 private boolean isSamsung(){
  return "samsung".equalsIgnoreCase(Build.MANUFACTURER);
 }
 private String sleepProtectionTitle(){
  return isSamsung()?"Automatic app sleep":"Keep apps awake";
 }
 private void showSleepProtection(){
  if(isSamsung()){
   SleepSearch.Result last=SleepSearch.result(this);
   String previous=last==null?"":"Last result: "+last.label+".\n\n";
   dialogBuilder().setTitle("Automatic app sleep")
    .setMessage(previous+"TVSA will look for Put unused apps to sleep in Device Care and turn it off if it is on. "
     +"This changes the setting for all apps. Keep Android Settings open while TVSA searches."
     +"\n\nIf the search does not find the setting, use Open Battery to review Background usage limits.")
    .setPositiveButton("Find and turn off",(d,w)->startAutomaticSleepSearch())
    .setNeutralButton("Open Battery",(d,w)->openSamsungBattery())
    .setNegativeButton("Close",null).show();
   return;
  }
  dialogBuilder().setTitle("Keep apps awake")
   .setMessage("Use each app's Battery settings to allow background use. Choose Unrestricted or the equivalent if available. "
    +"Some devices also have a separate manufacturer setting for sleeping apps or auto-start.\n\n"+batteryExemptionStatus())
   .setPositiveButton("App battery settings",(d,w)->showAppBatterySettings())
   .setNegativeButton("Close",null).show();
 }
 private void startAutomaticSleepSearch(){
  if(ManualSupport.searchActive()){
   toast("A Settings search is already running.");return;
  }
  if(!State.enabled(this)||!State.accessibility(this)||!ShareAccessibilityService.connected()){
   boolean paused=!State.enabled(this);
   dialogBuilder().setTitle("Start the TVSA assistant")
    .setMessage("The search needs the TVSA accessibility service. Enable it and start the assistant, then try again.")
    .setPositiveButton(paused?"Start assistant":"Review setup",(d,w)->{
     if(paused)startAssistant();else{setupStep=0;showStep();}
    }).setNegativeButton("Cancel",null).show();return;
  }
  if(State.prefs(this).getBoolean("diagnosticOnly",false)||UssdProtection.active(this)){
   toast("Search is paused by Diagnostic only or USSD protection.");return;
  }
  if(ShareAccessibilityService.startSleepSearch()){
   try{startActivity(new Intent(Settings.ACTION_SETTINGS));return;}
   catch(ActivityNotFoundException|SecurityException e){ShareAccessibilityService.stopManual();}
  }
  SleepSearch.save(this,SleepSearch.Result.UNAVAILABLE);
  updateStatus();
 }
 private void showSleepResult(){
  if(!resumed||!isSamsung())return;
  SleepSearch.Result result=SleepSearch.result(this);
  if(result==null||result==SleepSearch.Result.SEARCHING
    ||!State.prefs(this).getBoolean("automaticSleepNotice",false))return;
  State.prefs(this).edit().putBoolean("automaticSleepNotice",false).apply();
  ShareAccessibilityService.dismissVisibilityResult();
  dialogBuilder().setTitle(result.label).setMessage(SleepSearch.detail(result))
   .setPositiveButton("Done",null).show();
 }
 private void openSamsungBattery(){
  try{
   startActivity(new Intent(Intent.ACTION_POWER_USAGE_SUMMARY));
  }catch(ActivityNotFoundException|SecurityException e){
   open(new Intent(Settings.ACTION_SETTINGS));
  }
 }
 private String batteryExemptionStatus(){
  PowerManager power=getSystemService(PowerManager.class);
  String hostStatus=!State.hostInstalled(this)?"Not installed"
   :power.isIgnoringBatteryOptimizations(State.HOST)?"Exempt":"Exemption not reported";
  return "Android battery optimization\nTVSA: "+(State.battery(this)?"Exempt":"Exemption not reported")
   +"\nTeamViewer Host: "+hostStatus;
 }
 private void showAppBatterySettings(){
  AlertDialog.Builder dialog=dialogBuilder().setTitle("App battery settings")
   .setMessage("Open either app, then look for Battery and allow background use.\n\n"+batteryExemptionStatus())
   .setPositiveButton("TVSA",(d,w)->openAppDetails(getPackageName()))
   .setNegativeButton("Back",(d,w)->showSleepProtection());
  if(State.hostInstalled(this))dialog.setNeutralButton("TeamViewer Host",(d,w)->openAppDetails(State.HOST));
  dialog.show();
 }
 private void openAppDetails(String packageName){
  open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.fromParts("package",packageName,null)));
 }
 private void chooseUssdProtection(){
  dialogBuilder().setTitle("Temporary USSD protection")
   .setItems(new String[]{"Protect for 2 minutes","Protect for 5 minutes","Protect for 15 minutes","End manual protection"},(d,which)->{
    if(which==3)UssdProtection.endManual(this);else UssdProtection.startManual(this,new int[]{2,5,15}[which]);
    updateStatus();toast(which==3?"Manual protection ended. Automatic detection still applies.":"Host recovery and automatic confirmation are temporarily paused.");
   }).setNegativeButton("Cancel",null).show();
 }
 private void reportIncident(){
  String[] kinds={"Black screen","Black transition after acceptance","White screen","Stuck at Starting screen sharing","Mark incident resolved"};
  dialogBuilder().setTitle("Report remote-viewer issue").setItems(kinds,(d,which)->{
   if(which==kinds.length-1){IncidentStore.resolve(this);toast("Incident closed.");}
   else toast(IncidentStore.record(this,kinds[which])?"Incident and local context saved. No recovery action was taken.":"Already recorded. Mark it resolved before reporting the same incident again.");
  }).setNegativeButton("Cancel",null).show();
 }
 private void connectionHelp(){
  dialogBuilder().setTitle("Connection help").setMessage(ConnectionHealth.read(this)+"\n\nFor black, white or stuck video:\n1. Unlock the device and check for a sharing dialog.\n2. Open Host and verify its account assignment and permissions.\n3. Disconnect the remote session, then reconnect.\n4. Test with the Android home screen. Protected apps may block capture.\n5. If it still hangs, use Host app settings to stop and reopen Host manually. This ends its sessions. TVSA cannot force-stop another app.\n\nFor mobile-data interruptions during USSD: enable temporary USSD protection first and compare with stable Wi-Fi. Review Host Eco Mode and both apps' battery restrictions. TVSA cannot restore the carrier session or guarantee TeamViewer reconnection.")
   .setPositiveButton("Open Host",(d,w)->{Intent launch=getPackageManager().getLaunchIntentForPackage(State.HOST);if(launch!=null)open(launch);else toast("Host is not installed.");})
   .setNeutralButton("Host settings",(d,w)->open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+State.HOST))))
   .setNegativeButton("Close",null).show();
 }
 private Switch optionSwitch(){
  Switch option=new Switch(this);
  if(ui!=null){
   ui.body(option);option.setTextColor(ink);option.setMinHeight(dp(48));option.setSwitchPadding(dp(12));
   int[][] states={{android.R.attr.state_checked},{}};
   option.setTrackTintList(new android.content.res.ColorStateList(states,new int[]{getColor(R.color.navy),muted}));
   option.setThumbTintList(new android.content.res.ColorStateList(states,new int[]{getColor(R.color.navy),muted}));
  }
  return option;
 }
 private void buildSettings(){
  heading(getString(R.string.appearance));
  button("Theme: "+getResources().getStringArray(R.array.appearance_choices)[themeMode],this::chooseAppearance);
  heading("Remote touch & screen visibility");
  Switch adbMode=optionSwitch();adbMode.setText("Apply compatibility at assistant startup (ADB)");adbMode.setChecked(State.prefs(this).getBoolean("adbCompatibility",false));page.addView(adbMode);
  adbMode.setOnCheckedChangeListener((b,on)->{State.prefs(this).edit().putBoolean("adbCompatibility",on).apply();toast(on?ScreenShareSettings.apply(this):"Automatic application disabled. The Android setting was not reverted.");});
  text("Requires a one-time USB ADB authorization. May expose sensitive content during sharing. Applies only to a reported Android 15+ setting, without Shizuku. Android 14 remains supported by the assistant but this option is not assumed available. A saved value does not prove video works. Turning this off does not revert the Android setting.",13,muted);
  button("Check ADB compatibility",()->dialogBuilder().setTitle("ADB compatibility").setMessage(ScreenShareSettings.apply(this)+"\n\n"+ScreenShareSettings.summary(this)).setPositiveButton("Close",null).show());
  button("Screen visibility help",this::screenSharingCompatibility);
  text("Review the optional Developer setting for sensitive-content visibility. It does not grant remote control or remove every protected screen.",13,muted);
  button("TeamViewer accessibility button",this::teamViewerAccessibilityButton);
  button("Manual support · Copy / Paste",this::remoteTouchHelp);
  Switch shortcuts=optionSwitch();shortcuts.setText("Keyboard Copy / Paste (no floating panel)");shortcuts.setChecked(State.prefs(this).getBoolean("keyboardShortcuts",false));page.addView(shortcuts);
  shortcuts.setOnCheckedChangeListener((b,on)->{State.prefs(this).edit().putBoolean("keyboardShortcuts",on).apply();ShareAccessibilityService.refreshShortcuts();});
  button("Choose Copy / Paste keys",this::chooseShortcutKeys);
  text("Default: F8 = Copy, F9 = Paste. Requires TVSA running and TeamViewer forwarding real key events. Select text before Copy. No TVSA popups are shown. Android or the target app may still show clipboard UI. Other key-filtering accessibility services can prevent delivery. Shortcuts pause during manual support, USSD protection, Diagnostic only and screen lock.",13,muted);
  text("A temporary panel offers Copy / Paste for the focused text field and actions for supported dialog buttons. It closes after five minutes, on lock or when TVSA is paused. Android can still require a physical tap.",13,muted);
  heading("USSD protection");
  Switch ussd=optionSwitch();ussd.setText("Automatic phone / USSD protection");ussd.setChecked(State.prefs(this).getBoolean("ussdAuto",true));page.addView(ussd);
  ussd.setOnCheckedChangeListener((b,on)->{State.prefs(this).edit().putBoolean("ussdAuto",on).apply();LogStore.write(this,on?"Automatic USSD protection enabled":"Automatic USSD protection disabled");updateStatus();});
  text("Defers Host recovery and automatic sharing confirmation while a recognized phone app is visible, and for 30 seconds afterward. This also protects ordinary dialer use; it cannot identify every manufacturer's USSD screen. Detection uses app identity, not USSD text. Codes and responses are not stored. Existing remote sessions continue.",13,muted);
  button("Temporary USSD protection",this::chooseUssdProtection);
  protectionText=text(UssdProtection.summary(this),13,muted);
  text("Use 2, 5 or 15 minutes before a query when automatic detection is unavailable. The timer expires automatically and clears on reboot. Protection cannot prevent carrier errors or restore an expired USSD response.",13,muted);
  heading("Support mode");
  Switch diagnostic=optionSwitch();diagnostic.setText("Diagnostic only");diagnostic.setChecked(State.prefs(this).getBoolean("diagnosticOnly",false));page.addView(diagnostic);diagnostic.setOnCheckedChangeListener((b,on)->{State.prefs(this).edit().putBoolean("diagnosticOnly",on).apply();LogStore.write(this,on?"Diagnostic-only mode enabled":"Automatic assistance enabled");});
  text("While the assistant is running, observe recognized dialogs without confirming them or reopening Host. Each observed dialog is logged once while it remains in the foreground. Existing TeamViewer sessions are not stopped.",13,muted);
  button("Report connection issue",this::reportIncident);
  text("Reports are stored locally with diagnostics. Repeated reports of the same open issue are ignored until you mark it resolved. Export them from Diagnostics below.",13,muted);
  heading("Permissions & startup");button("Guided setup",()->{setupStep=0;showStep();});
  button(sleepProtectionTitle(),this::showSleepProtection);
  button("TVSA app & battery settings",()->open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()))));
  Switch resume=optionSwitch();resume.setText("Resume after device restart");resume.setPadding(0,dp(16),0,dp(12));resume.setChecked(State.prefs(this).getBoolean("resume",true));page.addView(resume);resume.setOnCheckedChangeListener((b,on)->State.prefs(this).edit().putBoolean("resume",on).apply());
  text("Resume works after a normal restart, potentially after the first unlock. Force stop and manufacturer restrictions can prevent it.",13,muted);
  Switch recovery=optionSwitch();recovery.setText("Reopen Host when its service is missing");recovery.setPadding(0,dp(12),0,dp(12));recovery.setChecked(State.prefs(this).getBoolean("recoverHost",true));page.addView(recovery);recovery.setOnCheckedChangeListener((b,on)->State.prefs(this).edit().putBoolean("recoverHost",on).apply());
  text("Only a missing service signal triggers recovery. Unknown state never triggers a launch. Failed attempts slow down automatically.",13,muted);
  heading("Remote configuration");
  Switch remote=optionSwitch();remote.setText("Read selectors from ntfy.sh");remote.setChecked(RemoteConfig.enabled(this));remote.setEnabled(RemoteConfig.configured(this));page.addView(remote);
  remote.setOnCheckedChangeListener((b,on)->RemoteConfig.setEnabled(this,on));
  if(ui==null)text("ntfy topic",12,muted);
  TextView topicLabel=ui!=null?text("ntfy topic",13,muted):null;
  EditText topic=new EditText(this);
  if(topicLabel!=null){ui.label(topicLabel);topic.setId(View.generateViewId());topicLabel.setLabelFor(topic.getId());}topic.setSingleLine(true);topic.setHint("ntfy topic");topic.setText(State.prefs(this).getString("topic",""));page.addView(topic);styleInput(topic);
  button("Save topic",()->{String s=topic.getText().toString().trim();if(!s.matches("[A-Za-z0-9_-]{1,128}")){topic.setError("Use 1-128 letters, digits, hyphens or underscores");return;}
   RemoteConfig.setTopic(this,s);remote.setEnabled(true);toast(remote.isChecked()?"Topic saved. Waiting for a valid update.":"Topic saved. Turn on remote updates to use it.");});
  button("Use local selector",()->{RemoteConfig.useLocal(this);remote.setChecked(false);toast("Remote configuration disabled; local selector selected.");});
  text("Save a topic to make remote updates available. Read-only HTTPS polling, about once a minute while awake. No screen contents or logs are sent. The topic is a shared configuration channel: anyone able to publish to it can change the selector. Remote selectors still require a recognized TeamViewer capture dialog.",13,muted);
  button("Keyboard & display test",()->startActivity(new Intent(this,KeyboardTestActivity.class)));
  heading("Diagnostics");diagnosticsText=text(Diagnostics.read(this),13,muted);diagnosticsText.setTextIsSelectable(true);panel(diagnosticsText,false);diagnosticsText.setLineSpacing(dp(3),1);
  button("View event log",()->(ui==null?dialogBuilder():ui.new Dialog().asLog()).setTitle("Event log (max 256 KiB)").setMessage(LogStore.read(this)).setPositiveButton("Close",null).show());
  button("Export diagnostics",()->open(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"TVSA-diagnostics.txt"),92));

  button("Export event log",()->open(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"TVSA-events.txt"),EXPORT));
  button("Clear event log",()->dialogBuilder().setTitle("Clear event log?").setMessage("Stored events will be removed. Monitoring will continue.").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{LogStore.clear(this);toast("Event log cleared.");}).show());
  text("TVSA 0.8.16 • TeamViewer Host only\nIndependent app; not affiliated with TeamViewer or LlamaLab. Service detection does not prove remote connectivity. Compatibility must be tested on each device.",12,muted);
 }
 private void screenSharingCompatibility(){
  if(ManualSupport.searchActive()){toast("Search in progress. Keep Developer options open, or close the search panel to cancel.");return;}
  if(ScreenShareSettings.value(this)==1){
   VisibilitySearch.record(this,VisibilitySearch.Outcome.ALREADY_ENABLED,"Android reports the setting is already on. No change was made. Reconnect TeamViewer to check the picture; other causes of black video may remain.");
   showVisibilityResult();updateStatus();return;
  }
  if(!ScreenShareSettings.developerEnabled(this)){
   dialogBuilder().setTitle("Enable Developer options first")
    .setMessage("This search needs Android Developer options. Enable them manually in Android Settings, then return to TVSA and tap Find and enable. Their location and availability vary by device.")
    .setPositiveButton("Open Android Settings",(d,w)->open(new Intent(Settings.ACTION_SETTINGS))).setNegativeButton("Not now",null).show();return;
  }
  if(!State.enabled(this)||!State.accessibility(this)||!ShareAccessibilityService.connected()){
   boolean paused=!State.enabled(this);
   dialogBuilder().setTitle(paused?"Start the assistant first":"Review accessibility setup")
    .setMessage("The guided search needs the running TVSA accessibility service. Complete this step, then tap Find and enable again.")
    .setPositiveButton(paused?"Start assistant":"Review setup",(d,w)->{if(paused)startAssistant();else{setupStep=0;showStep();}})
    .setNegativeButton("Not now",null).show();return;
  }
  if(State.prefs(this).getBoolean("diagnosticOnly",false)||UssdProtection.active(this)){
   dialogBuilder().setTitle("Search temporarily unavailable")
    .setMessage("Diagnostic only or USSD protection is active. Wait for protection to end, or review these modes in Settings, then try again.")
    .setPositiveButton("Settings",(d,w)->{settingsPage=true;build();updateStatus();}).setNegativeButton("Close",null).show();return;
  }
  dialogBuilder().setTitle("Find and enable screen visibility?")
   .setMessage("1. TVSA opens Developer options and looks for Turn off screen share protections (also called Disable screen share protections). Keep that page open for up to one minute.\n\n2. If found, TVSA enables the switch once, or skips it if already on. The panel shows the result; tap Back to TVSA to review it here.\n\nEnabling this option can expose sensitive app content and notifications in upcoming sharing sessions. Continue only if you intend to share them. Availability varies by device. This does not fix every black screen or blocked remote tap. You can turn it off again in Developer options.")
   .setPositiveButton("Find and enable",(d,w)->{
    if(beginManual(true)){
     try{startActivity(ScreenShareSettings.intent());}catch(RuntimeException e){
      ShareAccessibilityService.stopManual();VisibilitySearch.record(this,VisibilitySearch.Outcome.UNAVAILABLE,"Developer options could not be opened on this device.");showVisibilityResult();
     }
    }else{VisibilitySearch.record(this,VisibilitySearch.Outcome.UNAVAILABLE,"The search could not start. Check accessibility, screen lock, Diagnostic only and USSD protection.");showVisibilityResult();}
   }).setNeutralButton("Open manually",(d,w)->open(ScreenShareSettings.intent()))
   .setNegativeButton("Not now",null).show();
 }
 private void showVisibilityResult(){
  VisibilitySearch.Outcome result=VisibilitySearch.outcome(this);
  if(!resumed||result==null||result==VisibilitySearch.Outcome.SEARCHING||!State.prefs(this).getBoolean("visibilityNotice",false))return;
  VisibilitySearch.acknowledge(this);
  ShareAccessibilityService.dismissVisibilityResult();
  dialogBuilder().setTitle(result.title).setMessage(VisibilitySearch.detail(this))
   .setPositiveButton("Done",null).setNeutralButton("Developer options",(d,w)->open(ScreenShareSettings.intent())).show();
 }
 private boolean beginManual(boolean findSetting){
  if(!State.enabled(this)){toast("Start the assistant first.");return false;}
  if(!ShareAccessibilityService.startManual(findSetting)){toast("Manual support is unavailable. Check accessibility, Diagnostic only and USSD protection.");return false;}
  return true;
 }
 private void chooseShortcutKeys(){
  String[] keys=new String[12];for(int i=0;i<12;i++)keys[i]="F"+(i+1);
  dialogBuilder().setTitle("Copy key").setSingleChoiceItems(keys,State.prefs(this).getInt("copyKey",138)-131,(d,which)->{
   d.dismiss();final int copy=131+which;
   dialogBuilder().setTitle("Paste key (different from Copy)").setSingleChoiceItems(keys,State.prefs(this).getInt("pasteKey",139)-131,(p,index)->{
    int paste=131+index;if(!ShortcutKeys.valid(copy,paste)){toast("Choose different keys for Copy and Paste.");return;}
    State.prefs(this).edit().putInt("copyKey",copy).putInt("pasteKey",paste).apply();ShareAccessibilityService.refreshShortcuts();p.dismiss();
   }).setNegativeButton("Cancel",null).show();
  }).setNegativeButton("Cancel",null).show();
 }
 private void teamViewerAccessibilityButton(){
  var preferences=State.prefs(this);
  boolean automatic=preferences.getBoolean(TeamViewerAccessibilityButton.PROTECT_PREF,false);
  String lastResult=preferences.getString("accessibilityButtonResult","");
  String message=(automatic?"Automatic protection is on.":"Automatic protection is off.")
   +"\n\n"+TeamViewerAccessibilityButton.status(this)
   +(lastResult.isEmpty()?"":"\nLast change: "+lastResult)
   +"\n\nWhen enabled, TVSA removes recognized TeamViewer assignments at assistant startup and checks again in the background. "
   +"This requires Android 14 or later, the one-time TVSA ADB authorization, and a running assistant. "
   +"The change only targets the on-screen shortcut. Keep the TeamViewer accessibility service enabled."
   +"\n\nTo do this in Android Settings, turn off the shortcut for TeamViewer or its add-on. On Samsung, look under Accessibility shortcuts > Accessibility button > Select actions.";
  dialogBuilder().setTitle("TeamViewer accessibility button").setMessage(message)
   .setPositiveButton(automatic?"Turn off protection":"Turn on protection",(d,w)->{
    preferences.edit().putBoolean(TeamViewerAccessibilityButton.PROTECT_PREF,!automatic).apply();
    toast(automatic?"Automatic protection off. Restore shortcuts in Android Settings if desired."
     :State.enabled(this)?"Protection enabled. The assistant checks it in the background.":"Protection enabled. Start the assistant to apply it.");
   })
   .setNeutralButton("Open Accessibility",(d,w)->open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
   .setNegativeButton("Close",null).show();
 }
 private void remoteTouchHelp(){
  dialogBuilder().setTitle("Remote touch help")
   .setMessage("If physical taps work but remote taps do not, review TeamViewer Host's control permissions and manufacturer support. Content visibility and input control are separate.\n\nStart the manual helper. For text, focus an editable field, select text for Copy, then tap Copy or Paste. Text actions work only where the app exposes them; password fields are excluded. TVSA never reads the clipboard or logs text.\n\nFor dialogs, open the dialog and tap Read buttons. Choose the exact button you want to activate. TVSA removes its panel before sending one accessibility action, then asks you to verify the result.\n\nSupported controls: visible buttons in Android Settings, System UI, standard permission installers, Play Store, TeamViewer Host and TVSA. Hidden or protected controls may still require a physical tap. TVSA does not disable Play Protect.\n\nThe session expires after five minutes. Automatic confirmation and Host recovery pause while it is open; the current remote session continues. Button labels stay in memory and are not logged or uploaded.")
   .setPositiveButton("Start manual helper",(d,w)->beginManual(false))
   .setNeutralButton("Visibility settings",(d,w)->screenSharingCompatibility())
   .setNegativeButton("Close",null).show();
 }
 private void updateStatus(){
  if(isSamsung()&&sleepStatus!=null){
   SleepSearch.Result result=SleepSearch.result(this);
   String status=result==null?"Device Care battery settings":result.label;
   if(!status.contentEquals(sleepStatus.getText()))sleepStatus.setText(status);
  }
  showSleepResult();
  if(visibilityText!=null){
   VisibilitySearch.Outcome outcome=VisibilitySearch.outcome(this);
   String summary=outcome!=null?outcome.title:ScreenShareSettings.value(this)==1?"Already enabled":"Check Android sharing settings";
   if(!summary.contentEquals(visibilityText.getText()))visibilityText.setText(summary);
   boolean searching=ManualSupport.searchActive();visibilityButton.setEnabled(!searching);
   visibilityButton.setText(ManualSupport.visibilitySearchActive()?"Searching...":ScreenShareSettings.value(this)==1?"Review":"Find option");
  }
  showVisibilityResult();
  if(protectionText!=null)protectionText.setText(UssdProtection.summary(this));
  if(diagnosticsText!=null)diagnosticsText.setText(Diagnostics.read(this));
  if(stateText==null)return;
  boolean enabled=State.enabled(this);
  String s=!enabled?"Stopped":!MonitorService.active?"Enabled — service is not running":State.prefs(this).getString("status","Starting assistant…");
  Boolean host=HostNotificationService.hostRunning();
  boolean access=State.accessibility(this)&&ShareAccessibilityService.connected(),listener=State.listener(this),overlay=Settings.canDrawOverlays(this),battery=State.battery(this),installed=State.hostInstalled(this);
  boolean ready=access&&listener&&overlay&&battery&&installed;
  boolean observe=State.prefs(this).getBoolean("diagnosticOnly",false);
  statusTitle.setText(enabled&&observe?"Diagnostic only":!enabled?(ui==null?"Assistant paused":"Paused"):!MonitorService.active?"Starting assistant":!access||!listener?"Needs attention":Boolean.TRUE.equals(host)?"Watching for requests":"Checking TeamViewer");
  if(ui==null)statusTitle.setTextColor(enabled&&MonitorService.active&&access&&listener&&Boolean.TRUE.equals(host)?(dark?Color.rgb(144,215,191):Color.rgb(31,106,82)):ink);
  stateText.setText(enabled&&observe?"Observing only. Automatic confirmation and Host recovery are disabled.":!enabled?"Start the assistant to accept recognized TeamViewer sharing requests.":!MonitorService.active?"Waiting for the monitoring service to start.":!access?"Accessibility is missing or disconnected. Review setup; Android may require re-enabling the service.":!listener?"Enable notification access in Review setup.":Boolean.TRUE.equals(host)?"TeamViewer Host is running. Sharing requests will be checked automatically.":s);
  if(enabled&&!observe&&MonitorService.active&&UssdProtection.active(this)){
   statusTitle.setText("USSD protection active");stateText.setText("Host recovery and automatic sharing confirmation are paused. Existing sessions continue. "+UssdProtection.summary(this));
  }
  if(enabled&&ManualSupport.active()){
   statusTitle.setText(ManualSupport.sleepSearchActive()?"Checking automatic app sleep":ManualSupport.searchActive()?"Checking screen visibility":"Manual support active");stateText.setText(ManualSupport.sleepSearchActive()?"Keep Android Settings open while TVSA searches.":ManualSupport.searchActive()?"Keep Developer options open. The search panel will show the result.":"Use Copy / Paste or choose a dialog button in the floating panel. Automatic confirmation and Host recovery are temporarily paused.");
  }
  if(ui!=null){
   if(!enabled)ui.chip(statusTitle,R.color.text_2,R.color.mist);
   else if(observe||ManualSupport.active()||UssdProtection.active(this)||!MonitorService.active)
    ui.chip(statusTitle,R.color.navy,R.color.navy_tint);
   else if(!access||!listener)ui.chip(statusTitle,R.color.sienna,R.color.peach);
   else if(Boolean.TRUE.equals(host))ui.chip(statusTitle,R.color.pine,R.color.pine_tint);
   else ui.chip(statusTitle,R.color.navy,R.color.navy_tint);
  }
  long time=State.prefs(this).getLong("lastAccepted",0);lastEvent.setText(time>0?"Last confirmation · "+DateFormat.getDateTimeInstance(DateFormat.MEDIUM,DateFormat.SHORT).format(new Date(time)):"No confirmation sent yet");
  String action=enabled?"Pause assistant":"Start assistant";
  if(!action.contentEquals(controlButton.getText())||controlButton.getCompoundDrawablesRelative()[0]==null){controlButton.setText(action);icon(controlButton,enabled?R.drawable.ic_pause:R.drawable.ic_play,primaryInk);if(android.animation.ValueAnimator.areAnimatorsEnabled()){controlButton.setAlpha(.65f);controlButton.animate().alpha(1).setDuration(160).start();}}
  permissionText.setText((ready?"✓  Required setup is ready":"○  Setup needs review")+"\n"+(installed?"✓  TeamViewer Host installed":"○  TeamViewer Host not installed")+"\n"+(Boolean.TRUE.equals(host)?"✓  Host service detected":host==null?"○  Host service status unknown":"○  Host service not detected"));

 }
 private void startAssistant(){
  if(!State.accessibility(this)||!State.listener(this)||!Settings.canDrawOverlays(this)){
   dialogBuilder().setTitle("Complete setup first").setMessage("Accessibility, notification access and display over other apps are required. You will enable them manually in Android Settings.").setPositiveButton("Open setup",(d,w)->{setupStep=0;showStep();}).setNegativeButton("Cancel",null).show();return;
  }
  if(!State.hostInstalled(this)){toast("Install and configure TeamViewer Host first.");return;}
  if(!State.prefs(this).getBoolean("consented",false)){
   dialogBuilder().setTitle("Enable automatic screen sharing?").setMessage("While running, TVSA can confirm recognized TeamViewer screen-sharing requests without asking again. Anyone authorized through your Host configuration may then see your screen. TVSA uses accessibility for this action. You can stop it at any time from this app or its notification.").setPositiveButton("Enable and start",(d,w)->{State.prefs(this).edit().putBoolean("consented",true).apply();runAssistant();}).setNegativeButton("Cancel",null).show();
  }else runAssistant();
 }
 private void runAssistant(){LifecycleAudit.choice(this,true,"Started from TVSA");State.start(this);updateStatus();}
 private void stopAssistant(){
  if(!State.enabled(this))return;
  dialogBuilder().setTitle("Pause assistant?").setMessage("Automatic sharing confirmation and Host recovery will stop. TVSA will stay paused after updates and restarts until you tap Start assistant.").setNegativeButton("Keep running",null).setPositiveButton("Pause",(d,w)->{
   LifecycleAudit.choice(this,false,"Pause confirmed in TVSA");ShareAccessibilityService.stopManual();stopService(new Intent(this,MonitorService.class));updateStatus();
  }).show();
 }
 private boolean granted(int step){switch(step){case 0:return State.accessibility(this);case 1:return State.listener(this);case 2:return Settings.canDrawOverlays(this);case 3:return State.battery(this);case 4:return Build.VERSION.SDK_INT<33||checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED;default:return false;}}
 private void showStep(){
  if(!resumed||isFinishing()||isDestroyed()||setupStep<0||setupDialog!=null)return;
  while(setupStep<FIRST_MANUAL_STEP&&granted(setupStep))setupStep++;
  if(setupStep>=STEPS.length){
   setupStep=-1;
   dialogBuilder().setTitle("Setup reviewed").setMessage("Manufacturer and Host settings must be checked manually. Tap Start assistant when ready.").setPositiveButton("Done",null).show();
   updateStatus();
   return;
  }
  final int step=setupStep;
  boolean manual=step>=FIRST_MANUAL_STEP;
  AlertDialog.Builder builder=dialogBuilder();
  Context context=builder.getContext();
  // Keep the actions in the same scrollable content on every Android skin.
  // A vendor's native button panel may collapse or clip a third (neutral) button.
  ScrollView scroll=new ScrollView(context);
  LinearLayout panel=new LinearLayout(context);
  panel.setOrientation(LinearLayout.VERTICAL);
  panel.setPadding(dp(20),dp(16),dp(20),dp(12));
  scroll.addView(panel,new ScrollView.LayoutParams(-1,-2));
  TextView title=new TextView(context);
  title.setText(getString(R.string.setup_step_title,step+1,STEPS.length,STEPS[step]));
  if(ui!=null)ui.title(title,24);else{title.setTextSize(21);title.setTextColor(ink);}
  if(Build.VERSION.SDK_INT>=28)title.setAccessibilityHeading(true);
  panel.addView(title,-1,-2);
  TextView detail=new TextView(context);
  detail.setText(HELP[step]);
  if(ui!=null)ui.body(detail);else{detail.setTextSize(15);detail.setTextColor(ink);}
  detail.setPadding(0,dp(12),0,dp(12));panel.addView(detail,-1,-2);

  Button advance=setupAction(panel,manual?R.string.setup_reviewed:R.string.setup_skip,manual);
  Button settings=setupAction(panel,R.string.setup_open,!manual);
  Button close=setupAction(panel,R.string.setup_close,false);
  if(ui!=null)close.setBackground(ui.ripple(0,0,R.color.ink));

  AlertDialog dialog=builder.setView(scroll).setOnCancelListener(d->setupStep=-1).create();
  setupDialog=dialog;
  dialog.setOnDismissListener(d->{if(setupDialog==dialog)setupDialog=null;});
  advance.setOnClickListener(v->{
   if(setupDialog!=dialog)return;
   setupDialog=null;dialog.dismiss();
   setupStep=step+1;showStep();
  });
  settings.setOnClickListener(v->{
   if(setupDialog!=dialog)return;
   setupDialog=null;dialog.dismiss();
   openStep(step);
  });
  close.setOnClickListener(v->dialog.cancel());
  dialog.show();
  if(ui!=null&&dialog.getWindow()!=null){
   int width=Math.min(dp(520),getResources().getDisplayMetrics().widthPixels-dp(32));
   dialog.getWindow().setLayout(width,ViewGroup.LayoutParams.WRAP_CONTENT);
  }
 }
 private Button setupAction(LinearLayout panel,int label,boolean primary){
  Button action=new Button(panel.getContext());
  action.setText(label);action.setAllCaps(false);
  if(ui!=null)ui.button(action,primary,false);
  action.setSingleLine(false);action.setMaxLines(Integer.MAX_VALUE);
  action.setEllipsize(null);action.setMinHeight(dp(48));
  panel.addView(action,-1,-2);
  return action;
 }
 private void openStep(int step){
  Intent i;
  switch(step){
   case 0:i=new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);break;
   case 1:i=new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);break;
   case 2:i=new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()));break;
   case 3:i=new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,Uri.parse("package:"+getPackageName()));break;
   case 4:if(Build.VERSION.SDK_INT>=33){requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},NOTIFICATIONS);return;}else{setupStep++;showStep();return;}
   case 5:i=new Intent(Settings.ACTION_SETTINGS);break;
   default:i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+State.HOST));
  }
  if(!open(i))showStep();
 }
 private boolean open(Intent i){try{startActivity(i);return true;}catch(RuntimeException e){toast("This screen is unavailable. Open Android Settings manually.");return false;}}
 private void open(Intent i,int request){try{startActivityForResult(i,request);}catch(RuntimeException e){toast("No compatible file picker available.");}}
 @Override public void onRequestPermissionsResult(int r,String[] p,int[] g){super.onRequestPermissionsResult(r,p,g);if(r==NOTIFICATIONS)showStep();}
 @Override protected void onActivityResult(int r,int result,Intent data){super.onActivityResult(r,result,data);if((r==EXPORT||r==92)&&result==RESULT_OK&&data!=null&&data.getData()!=null){try(OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new IOException();out.write((r==92?Diagnostics.read(this)+"\n\n"+LogStore.read(this):LogStore.read(this)).getBytes(StandardCharsets.UTF_8));toast("Log exported.");}catch(IOException e){toast("Could not export log.");}}}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
