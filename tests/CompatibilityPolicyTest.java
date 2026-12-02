package com.batvss.app;
public class CompatibilityPolicyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  for(int sdk:new int[]{34,35,36})for(boolean enabled:new boolean[]{false,true})for(boolean permission:new boolean[]{false,true})for(int value:new int[]{-1,0,1,2}){
   boolean write=CompatibilityPolicy.decide(enabled,permission,sdk,value)==CompatibilityPolicy.Decision.WRITE;
   check(write==(enabled&&permission&&sdk>=35&&value==0));
  }
  check(!CompatibilityPolicy.transitionProtected(-1,100));check(!CompatibilityPolicy.transitionProtected(100,99));
  check(CompatibilityPolicy.transitionProtected(100,90099));check(!CompatibilityPolicy.transitionProtected(100,90100));
  System.out.println("PASS: 48 compatibility combinations and transition boundaries");
 }
}
