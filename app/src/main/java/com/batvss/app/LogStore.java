package com.batvss.app;
import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

final class LogStore {
 static final int LIMIT=131072; // two files, at most 256 KiB total
 static synchronized void write(Context c,String message){
  try{
   File current=new File(c.getFilesDir(),"events.log"), previous=new File(c.getFilesDir(),"events.previous.log");
   String safe=message.replace('\n',' ').replace('\r',' ');
   if(safe.length()>512)safe=safe.substring(0,512);
   byte[] line=(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).format(new Date())+" "+safe+"\n").getBytes(StandardCharsets.UTF_8);
   if(current.length()+line.length>LIMIT){
    if(previous.exists()&&!previous.delete())throw new IOException("rotation");
    if(!current.renameTo(previous)){try(FileOutputStream clear=new FileOutputStream(current)){}}
   }
   try(FileOutputStream out=new FileOutputStream(current,true)){out.write(line);}
  }catch(IOException ignored){} // Logging must never stop the assistant.
 }
 static synchronized String read(Context c){
  StringBuilder b=new StringBuilder();
  for(String n:new String[]{"events.previous.log","events.log"})try{
   File f=new File(c.getFilesDir(),n);
   try(FileInputStream in=new FileInputStream(f)){byte[] bytes=new byte[LIMIT];int count=in.read(bytes);if(count>0)b.append(new String(bytes,0,count,StandardCharsets.UTF_8));}
  }catch(IOException ignored){}
  return b.toString();
 }
 static synchronized void clear(Context c){for(String n:new String[]{"events.log","events.previous.log"})new File(c.getFilesDir(),n).delete();}
}
