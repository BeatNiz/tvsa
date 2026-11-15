package com.batvss.app;
final class PromptRetry {
 private int window=-1,count;private long next;
 boolean take(int id,long now){if(window!=id){reset();window=id;}if(count>=3||now<next)return false;count++;next=now+8000;return true;}
 boolean exhausted(){return count>=3;}
 void reset(){window=-1;count=0;next=0;}
}
