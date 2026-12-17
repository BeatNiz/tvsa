package com.batvss.app;
import android.content.Context;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import javax.net.ssl.HttpsURLConnection;

final class RemoteConfig {
 // A distribution build has no shared channel. Existing user-saved topics keep their settings.
 static boolean configured(Context c){return !State.prefs(c).getString("topic","").isEmpty();}
 static boolean enabled(Context c){return configured(c)&&State.prefs(c).getBoolean("remote",true);}
 static synchronized void setEnabled(Context c,boolean on){State.prefs(c).edit().putBoolean("remote",on).putLong("configRevision",State.prefs(c).getLong("configRevision",0)+1).apply();}
 static synchronized void setTopic(Context c,String topic){
  boolean active=enabled(c);
  State.prefs(c).edit().putBoolean("remote",active).putString("topic",topic).remove("remoteId").remove("xpath").remove("remoteUpdated").remove("remoteChecked").putLong("configRevision",State.prefs(c).getLong("configRevision",0)+1).apply();}
 static synchronized void useLocal(Context c){setEnabled(c,false);State.prefs(c).edit().remove("xpath").remove("remoteId").remove("remoteUpdated").apply();}
 static void poll(Context c)throws Exception{
  if(!enabled(c))return;
  long revision=State.prefs(c).getLong("configRevision",0);
  String topic=State.prefs(c).getString("topic","");
  if(!topic.matches("[A-Za-z0-9_-]{1,128}"))throw new IOException("Invalid topic");
  HttpsURLConnection conn=(HttpsURLConnection)new URL("https://ntfy.sh/"+topic+"/json?poll=1&since=latest").openConnection();
  conn.setConnectTimeout(8000);conn.setReadTimeout(8000);conn.setInstanceFollowRedirects(false);
  try{
   if(conn.getResponseCode()!=200)throw new IOException("HTTP "+conn.getResponseCode());
   ByteArrayOutputStream bytes=new ByteArrayOutputStream();
   try(InputStream in=conn.getInputStream()){byte[] buf=new byte[2048];int n;while((n=in.read(buf))!=-1){if(bytes.size()+n>65536)throw new IOException("Response too large");bytes.write(buf,0,n);}}
   synchronized(RemoteConfig.class){
   if(!State.enabled(c)||!enabled(c)||revision!=State.prefs(c).getLong("configRevision",0))return;
   State.prefs(c).edit().putLong("remoteChecked",System.currentTimeMillis()).apply();
   for(String line:bytes.toString(StandardCharsets.UTF_8.name()).split("\n")){
    if(line.trim().isEmpty())continue;
    JSONObject obj=new JSONObject(line);
    if(!"message".equals(obj.optString("event")))continue;
    String id=obj.optString("id");
    if(id.isEmpty()||id.equals(State.prefs(c).getString("remoteId","")))continue;
    String xpath=obj.optString("message").trim();
    if(xpath.length()>2048||!Selector.valid(xpath)){LogStore.write(c,"Remote selector rejected; keeping last valid selector");State.prefs(c).edit().putString("remoteId",id).apply();continue;}
    State.prefs(c).edit().putString("xpath",xpath).putString("remoteId",id).putLong("remoteUpdated",System.currentTimeMillis()).apply();
    LogStore.write(c,"Remote selector updated");
   }
   }
  }finally{conn.disconnect();}
 }
}
