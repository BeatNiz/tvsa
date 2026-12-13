package com.batvss.app;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.widget.*;
import java.util.ArrayDeque;

/** Foreground-only test. Never observes other apps or stores typed/clipboard text. */
public class KeyboardTestActivity extends Activity {
 private TextView results;
 private final ArrayDeque<String> events=new ArrayDeque<>();
 private boolean recording;
 private void record(String message){
  if(!recording)return;
  if(events.size()==24)events.removeFirst();
  events.addLast(message);
  results.setText(String.join("\n",events));
  android.util.Log.i("TVSAKeyboardTest",message);
 }
 @Override protected void attachBaseContext(android.content.Context base){
  super.attachBaseContext(JdfUi.configured(base));
 }
 private void displayCheck(Button button,boolean alternate,JdfUi ui){
  if(ui==null){
   button.setText(alternate?"Display check: ORANGE":"Display check: BLUE");
   button.setBackgroundColor(alternate?0xffa84b10:0xff3168a8);button.setTextColor(0xffffffff);
   return;
  }
  int fill=alternate?R.color.peach:R.color.navy_tint;
  int text=alternate?R.color.sienna:R.color.navy;
  button.setText(alternate?"Display check: Peach":"Display check: Blue");
  button.setBackground(new android.graphics.drawable.InsetDrawable(ui.ripple(fill,0,text),0,ui.dp(4),0,ui.dp(4)));
  button.setTextColor(getColor(text));
 }
 @Override public void onCreate(Bundle state){
  JdfUi ui=JdfUi.mode(this)>=JdfUi.LIGHT?new JdfUi(this):null;
  if(ui!=null)setTheme(R.style.JdfTheme);
  super.onCreate(state);
  LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);
  int pad=(int)(20*getResources().getDisplayMetrics().density);if(ui!=null)pad=ui.dp(16);page.setPadding(pad,pad,pad,pad);
  ScrollView scroll=new ScrollView(this);scroll.addView(page);setContentView(scroll);
  scroll.setOnApplyWindowInsetsListener((view,insets)->{view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets;});
  TextView title=new TextView(this);title.setText("Keyboard & display test");title.setTextSize(24);page.addView(title);
  TextView help=new TextView(this);help.setText("Use test text only. Select the sample, then try Ctrl+C and Ctrl+V (or Command on macOS) from TeamViewer. Also try F8 / F9 with shortcuts enabled. Compare with long-press Paste. Only modifier and input-route metadata is recorded while this screen is visible; clipboard and typed text are never logged. Close clears the field.\n\nThe alternating panel below helps check whether remote video updates.");page.addView(help);
  if(ui!=null){
   ui.title(title,28);ui.body(help);help.setPadding(0,ui.dp(12),0,ui.dp(16));
   TextView label=new TextView(this);label.setText(R.string.test_text);ui.label(label);
   label.setPadding(0,0,0,ui.dp(4));page.addView(label);
  }
  EditText field=new EditText(this){
   @Override public InputConnection onCreateInputConnection(EditorInfo info){
    InputConnection base=super.onCreateInputConnection(info);if(base==null)return null;
    return new InputConnectionWrapper(base,false){
     @Override public boolean commitText(CharSequence text,int position){record("IME commitText (content omitted)");return super.commitText(text,position);}
     @Override public boolean sendKeyEvent(KeyEvent event){record("IME key: "+describe(event));return super.sendKeyEvent(event);}
    };
   }
   @Override public boolean onTextContextMenuItem(int id){
    String name=id==android.R.id.copy?"Copy":id==android.R.id.paste?"Paste":id==android.R.id.selectAll?"Select all":"Other";
    boolean handled=super.onTextContextMenuItem(id);record("Edit action: "+name+" handled="+handled);return handled;
   }
  };
  if(ui!=null)ui.input(field);
  field.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  field.setImeOptions(EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);field.setSaveEnabled(false);field.setText("TVSA test 123");page.addView(field);
  Button select=new Button(this);select.setText("Select test text");select.setOnClickListener(v->{field.requestFocus();field.selectAll();});page.addView(select);
  Button redraw=new Button(this);if(ui!=null){ui.button(select,true,false);ui.button(redraw,false,false);}displayCheck(redraw,false,ui);
  redraw.setOnClickListener(v->{boolean next=redraw.getTag()==null;redraw.setTag(next?Boolean.TRUE:null);displayCheck(redraw,next,ui);record("Display panel changed");});page.addView(redraw);
  results=new TextView(this);results.setText("Waiting for test input…");results.setTextIsSelectable(true);page.addView(results);
  Button close=new Button(this);close.setText("Close test");close.setOnClickListener(v->{field.setText("");finish();});page.addView(close);
  if(ui!=null){ui.log(results);ui.button(close,false,false);}
 }
 private String describe(KeyEvent e){
  int code=e.getKeyCode();String key;
  switch(code){case KeyEvent.KEYCODE_C:key="C";break;case KeyEvent.KEYCODE_V:key="V";break;case KeyEvent.KEYCODE_CTRL_LEFT:case KeyEvent.KEYCODE_CTRL_RIGHT:key="CTRL";break;case KeyEvent.KEYCODE_META_LEFT:case KeyEvent.KEYCODE_META_RIGHT:key="META";break;default:key=code>=KeyEvent.KEYCODE_F1&&code<=KeyEvent.KEYCODE_F12?"F"+(code-KeyEvent.KEYCODE_F1+1):"OTHER";}
  return "key="+key+" action="+e.getAction()+" ctrl="+e.isCtrlPressed()+" meta="+e.isMetaPressed()+" repeat="+e.getRepeatCount();
 }
 @Override public boolean dispatchKeyEvent(KeyEvent e){record("Activity: "+describe(e));return super.dispatchKeyEvent(e);}
 @Override protected void onResume(){super.onResume();recording=true;}
 @Override protected void onPause(){recording=false;super.onPause();}
}
