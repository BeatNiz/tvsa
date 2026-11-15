package com.batvss.app;
import android.content.*;
public class BootReceiver extends BroadcastReceiver {
 @Override public void onReceive(Context c,Intent i){
  if(State.enabled(c)&&State.prefs(c).getBoolean("resume",true)){
   LogStore.write(c,"Resuming after "+i.getAction());State.start(c);
  }
 }
}
