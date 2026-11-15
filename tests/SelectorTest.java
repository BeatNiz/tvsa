package com.batvss.app;
import org.w3c.dom.*;
import javax.xml.parsers.*;
public class SelectorTest {
 static int passed;
 static Document dialog(String text,String id,boolean marker)throws Exception{
  Document d=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();Element root=d.createElement("node");d.appendChild(root);
  root.setAttributeNS(Selector.NS,"android:id",marker?"@com.android.systemui:id/screen_share_permission_dialog":"@android:id/message");
  root.setAttributeNS(Selector.NS,"android:text",text);
  Element button=d.createElement("node");button.setAttributeNS(Selector.NS,"android:id",id);root.appendChild(button);return d;
 }
 static void check(boolean v,String name){if(!v)throw new AssertionError(name);passed++;}
 public static void main(String[] args)throws Exception{
  for(String text:new String[]{"Share with Host","Compartir con Host","Partager avec Host","Mit Host teilen","TeamViewer 画面共有"})
   check(Selector.select(dialog(text,"@android:id/button1",true),"","Host",false)!=null,"Language "+text);
  check(Selector.select(dialog("Other app","@android:id/button1",true),"","Host",false)==null,"Other app rejected");
  check(Selector.select(dialog("Ghost app","@android:id/button1",true),"","Host",false)==null,"Host substring rejected");
  check(Selector.select(dialog("Delete file","@android:id/button1",false),"","Host",true)==null,"Unrelated dialog rejected");
  check(Selector.select(dialog("TeamViewer sharing","@android:id/button1",false),"","Host",false)!=null,"Legacy message");
  check(Selector.select(dialog("Sharing","@android:id/button1",true),"","Host",true)!=null,"Recent Host gate");
  check(Selector.select(dialog("Sharing","@android:id/button1",true),"","Host",false)==null,"No identity rejected");
  check(Selector.select(dialog("Host","@android:id/button1",true),"//*[@android:id='@android:id/button1']","Host",false)!=null,"Remote XPath");
  check(Selector.select(dialog("Other app","@android:id/button1",true),"//*","Host",false)==null,"Remote cannot bypass guard");
  check(Selector.select(dialog("Host","@android:id/button1",true),"//*","Host",false)==null,"Ambiguous XPath rejected");
  check(!Selector.valid("//*[")&&Selector.valid("//*[@android:id='@android:id/button1']"),"Syntax validation");
  for(String id:new String[]{"@oem:id/start_button","@oem:id/button_start"})check(Selector.select(dialog("Host",id,true),"","Host",false)!=null,"ID variant");
  System.out.println("PASS: "+passed+" selector checks");
 }
}
