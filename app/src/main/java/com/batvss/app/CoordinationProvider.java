package com.batvss.app;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import java.util.UUID;
import java.util.concurrent.*;

/** Short, caller-checked UI reservation. Never grants Android privileges. */
public final class CoordinationProvider extends ContentProvider {
 private static final CoordinationLease lease = new CoordinationLease();
 static boolean reserved(){return lease.held(SystemClock.elapsedRealtime());}
 @Override public boolean onCreate(){return true;}
 @Override public Bundle call(String method,String arg,Bundle extras){
  if(!"mx.jupiterdroid".equals(getCallingPackage()))throw new SecurityException("Caller not allowed");
  FutureTask<Bundle> work=new FutureTask<>(()->{
   Bundle result=new Bundle();
   if("status".equals(method)) {
    result.putBoolean("handles_support", State.enabled(getContext()) && ShareAccessibilityService.connected()
        && !State.prefs(getContext()).getBoolean("diagnosticOnly",false)); return result;
   }
   if("release".equals(method)){
    lease.release(arg);return result;
   }
   if(!"acquire".equals(method))throw new IllegalArgumentException("Unknown operation");
   String owner=UUID.randomUUID().toString();
   boolean allow=!ManualSupport.active()&&!UssdProtection.active(getContext())&&lease.acquire(owner,SystemClock.elapsedRealtime());
   if(allow)result.putString("lease",owner);
   result.putBoolean("granted",allow);return result;
  });
  new Handler(Looper.getMainLooper()).post(work);
  try{return work.get(2,TimeUnit.SECONDS);}catch(Exception e){work.cancel(false);throw new IllegalStateException("Coordination unavailable");}
 }
 @Override public Cursor query(Uri u,String[]p,String s,String[]a,String o){throw new UnsupportedOperationException();}
 @Override public String getType(Uri u){return null;}
 @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 @Override public int delete(Uri u,String s,String[]a){throw new UnsupportedOperationException();}
 @Override public int update(Uri u,ContentValues v,String s,String[]a){throw new UnsupportedOperationException();}
}
