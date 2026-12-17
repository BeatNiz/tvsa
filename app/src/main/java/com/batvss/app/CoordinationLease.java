package com.batvss.app;
final class CoordinationLease {
 private String owner="";
 private long until;
 synchronized boolean held(long now){return now<until;}
 synchronized boolean acquire(String token,long now){
  if(held(now)||token==null||token.isEmpty())return false;
  owner=token;until=now+30000;return true;
 }
 synchronized void release(String token){if(owner.equals(token)){owner="";until=0;}}
}
