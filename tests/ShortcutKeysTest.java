package com.batvss.app;
public class ShortcutKeysTest {
 public static void main(String[] args){
  ShortcutKeys keys=new ShortcutKeys();
  check(keys.press(1,138,0));check(!keys.press(1,138,0));check(!keys.press(1,138,1));
  check(keys.held(1,138));check(!keys.held(2,138));check(keys.press(2,138,0));
  check(keys.release(1,138));check(!keys.release(1,138));check(keys.held(2,138));
  check(!keys.press(1,139,3));check(!keys.held(1,139));check(keys.press(1,139,0));
  keys.clear();check(!keys.held(1,139));check(!keys.held(2,138));
  for(int copy=130;copy<=143;copy++)for(int paste=130;paste<=143;paste++)
   check(ShortcutKeys.valid(copy,paste)==(copy>=131&&copy<=142&&paste>=131&&paste<=142&&copy!=paste));
  System.out.println("PASS: shortcut press/repeat/release/device isolation and 196 key configurations");
 }
 private static void check(boolean value){if(!value)throw new AssertionError();}
}
