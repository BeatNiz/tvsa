package com.batvss.app;
import org.w3c.dom.*;
import javax.xml.xpath.*;
import javax.xml.namespace.NamespaceContext;
import javax.xml.XMLConstants;
import java.util.*;

final class Selector {
 static final String NS="http://schemas.android.com/apk/res/android";
 static XPath xpath(){
  XPath x=XPathFactory.newInstance().newXPath();
  x.setNamespaceContext(new NamespaceContext(){
   public String getNamespaceURI(String p){return "android".equals(p)?NS:XMLConstants.NULL_NS_URI;}
   public String getPrefix(String uri){return NS.equals(uri)?"android":null;}
   public Iterator<String> getPrefixes(String uri){return Collections.singleton("android").iterator();}
  });return x;
 }
 static boolean valid(String s){if(s.isEmpty())return false;try{xpath().compile(s);return true;}catch(Exception e){return false;}}
 static boolean captureMarker(String id){return id.contains(":id/screen_share_permission_dialog")||id.contains(":id/screen_share_dialog_title")||id.contains(":id/media_projection");}
 static boolean positive(String id){return id.equals("@android:id/button1")||id.endsWith(":id/start_button")||id.endsWith(":id/button_start");}
 static boolean hostMention(String text,String label){
  String t=text.toLowerCase(Locale.ROOT);
  if(t.contains("teamviewer")||t.matches("(?s).*\\bhost\\b.*"))return true;
  return label!=null&&label.length()>2&&!label.equalsIgnoreCase("Host")&&t.contains(label.toLowerCase(Locale.ROOT));
 }
 static Element select(Document d,String remote,String label,boolean recentHost){
  NodeList all=d.getElementsByTagName("node");boolean marker=false,host=false,legacyMessage=false;
  for(int i=0;i<all.getLength();i++){
   Element e=(Element)all.item(i);String id=e.getAttributeNS(NS,"id"),text=e.getAttributeNS(NS,"text");
   marker|=captureMarker(id);host|=hostMention(text,label);
   legacyMessage|=id.equals("@android:id/message")&&hostMention(text,label);
  }
  // A remote selector never bypasses the package, capture-dialog and Host guards.
  if(!((marker&&(host||recentHost))||legacyMessage))return null;
  if(remote!=null&&!remote.isEmpty())try{
   NodeList matches=(NodeList)xpath().evaluate(remote,d,XPathConstants.NODESET);
   if(matches.getLength()==1&&matches.item(0) instanceof Element)return (Element)matches.item(0);
   return null; // Ambiguous remote rules must never produce a click.
  }catch(Exception ignored){return null;}
  Element candidate=null;
  for(int i=0;i<all.getLength();i++){Element e=(Element)all.item(i);if(positive(e.getAttributeNS(NS,"id"))){if(candidate!=null)return null;candidate=e;}}
  return candidate;
 }
}
