package com.batvss.app;
public class CoordinationLeaseTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  CoordinationLease l=new CoordinationLease();
  check(!l.held(100));check(l.acquire("first",100));check(l.held(29999));
  check(!l.acquire("second",101));l.release("wrong");check(l.held(102));
  check(!l.held(30100));check(l.acquire("second",30100));
  l.release("first");check(l.held(30101));l.release("second");check(!l.held(30102));
  check(!l.acquire("",30103));check(l.acquire("third",30103));
  System.out.println("PASS: 11 lease checks: exclusion, expiry, wrong/stale release and reacquisition");
 }
}
