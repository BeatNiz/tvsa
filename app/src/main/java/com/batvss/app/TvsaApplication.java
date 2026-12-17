package com.batvss.app;
public class TvsaApplication extends android.app.Application {
 @Override public void onCreate(){super.onCreate();LifecycleAudit.processStarted(this);}
}
