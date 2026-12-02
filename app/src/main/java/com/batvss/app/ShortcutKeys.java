package com.batvss.app;

import java.util.HashSet;
import java.util.Set;

/** Tracks one action per physical press, including repeated DOWN events. */
final class ShortcutKeys {
 private final Set<String> held=new HashSet<>();
 boolean press(int device,int key,int repeat){return repeat==0&&held.add(device+":"+key);}
 boolean held(int device,int key){return held.contains(device+":"+key);}
 boolean release(int device,int key){return held.remove(device+":"+key);}
 void clear(){held.clear();}
 static boolean valid(int copy,int paste){return copy>=131&&copy<=142&&paste>=131&&paste<=142&&copy!=paste;}
}
