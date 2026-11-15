package com.batvss.app;
public class PromptRetryTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){PromptRetry r=new PromptRetry();check(r.take(1,0));check(!r.take(1,7999));check(r.take(1,8000));check(r.take(1,16000));check(!r.take(1,24000));check(!r.take(1,1000000));check(r.exhausted());check(r.take(2,1000001));r.reset();check(r.take(2,1000002));System.out.println("PASS: bounded retries, cooldown, new dialog and reset");}
}
