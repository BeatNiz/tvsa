package com.batvss.app;
import java.nio.file.*;
import java.io.*;
public class LogStoreTest {
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("batvss-log-test");
  android.content.Context ctx=new android.content.Context(){public File getFilesDir(){return dir.toFile();}};
  for(int i=0;i<4000;i++){
   LogStore.write(ctx,"Event "+i+" "+"界".repeat(600));
   long total=0;for(File f:dir.toFile().listFiles()){if(f.length()>131072)throw new AssertionError("File exceeded cap");total+=f.length();}
   if(total>262144)throw new AssertionError("Total exceeded cap");
  }
  LogStore.write(ctx,"FINAL_MARKER");
  if(!LogStore.read(ctx).contains("FINAL_MARKER"))throw new AssertionError("Newest event missing");
  if(dir.toFile().listFiles().length!=2)throw new AssertionError("Rotation did not occur");
  LogStore.clear(ctx);
  if(!LogStore.read(ctx).isEmpty())throw new AssertionError("Clear failed");
  Files.delete(dir);
  System.out.println("PASS: 4000 Unicode log writes, per-write size bounds, rotation, latest event and clear");
 }
}
