package id.dot.pulse;

import android.content.*;
import android.os.*;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.*;

/** Direct ADB only. Receives bounded, authenticated telemetry; no code execution. */
final class ShellBridge {
 static final String ACTION="id.dot.pulse.ADB_TELEMETRY";
 static final String PERMISSION="android.permission.DUMP";
 static final int OK=202, REQUEST_USAGE=203, STOP=204;
 private final Context context;
 private final Runnable changed;
 private final HandlerThread thread;
 private volatile boolean enabled=false,closed=false,requestUsage=false;
 private volatile String token="",input="UNAVAILABLE\tBelum ada data",usage="";
 private volatile long packetAt=0,inputAt=0,usageSeq=0;
 private boolean registered=false;
 private final BroadcastReceiver receiver=new BroadcastReceiver(){
  @Override public void onReceive(Context c,Intent i){
   if(!ACTION.equals(i.getAction()) || !isOrderedBroadcast())return;
   synchronized(ShellBridge.this){
   if(!enabled||closed){if(isOrderedBroadcast())setResultCode(STOP);return;}
   String supplied=i.getStringExtra("session");
   if(supplied==null||!token.equals(supplied)){if(isOrderedBroadcast())setResultCode(STOP);return;}
   String kind=i.getStringExtra("kind"),encoded=i.getStringExtra("payload");
   if(kind==null||encoded==null||encoded.length()>100000){if(isOrderedBroadcast())setResultCode(STOP);return;}
   String payload;
   try{payload=new String(Base64.decode(encoded,Base64.DEFAULT),StandardCharsets.UTF_8);}catch(IllegalArgumentException e){if(isOrderedBroadcast())setResultCode(STOP);return;}
   if("input".equals(kind)){
    input=AdbData.parseInputPacket(payload);packetAt=inputAt=SystemClock.elapsedRealtime();
    if(isOrderedBroadcast())setResultCode(requestUsage?REQUEST_USAGE:OK);
    changed.run();
   }else if("usage".equals(kind)){
    if(!requestUsage){if(isOrderedBroadcast())setResultCode(OK);return;}
    usage=AdbData.parseUsagePacket(payload);usageSeq++;requestUsage=false;packetAt=SystemClock.elapsedRealtime();
    if(isOrderedBroadcast())setResultCode(OK);changed.run();
   }else if(isOrderedBroadcast())setResultCode(STOP);
  }}
 };
 ShellBridge(Context c,Runnable changed){
  this.context=c.getApplicationContext();this.changed=changed;
  thread=new HandlerThread("pulse-adb-receiver");thread.start();Handler h=new Handler(thread.getLooper());
  IntentFilter f=new IntentFilter(ACTION);
  try{if(Build.VERSION.SDK_INT>=33)context.registerReceiver(receiver,f,PERMISSION,h,Context.RECEIVER_EXPORTED);
  else context.registerReceiver(receiver,f,PERMISSION,h);registered=true;}catch(RuntimeException e){registered=false;}
 }
 boolean enabled(){return enabled;}
 String code(){return token;}
 boolean ready(){return enabled&&packetAt>0&&SystemClock.elapsedRealtime()-packetAt<=18000;}
 String state(){if(!registered)return "Receiver ADB tidak tersedia pada firmware ini";if(!enabled)return "ADB tidak aktif";return ready()?"ADB langsung · tersambung":"Menunggu collector · kode "+token;}
 long inputAt(){return inputAt;}
 String latestInput(){return ready()&&inputAt>0&&SystemClock.elapsedRealtime()-inputAt<=12000?input:"UNAVAILABLE\tCollector tidak terhubung atau data kedaluwarsa";}
 String latestUsage(){return usage;}
 long usageSequence(){return usageSeq;}
 synchronized void connect(){
  if(closed||enabled||!registered)return;
  byte[] b=new byte[6];new SecureRandom().nextBytes(b);StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02X",x&255));token=s.toString();
  packetAt=0;inputAt=0;requestUsage=false;input="UNAVAILABLE\tMenunggu sampel";enabled=true;changed.run();
 }
 synchronized void disconnect(){enabled=false;token="";packetAt=0;inputAt=0;requestUsage=false;changed.run();}
 synchronized boolean requestUsage(){if(!ready())return false;requestUsage=true;return true;}
 synchronized void cancelUsage(){requestUsage=false;}
 void close(){closed=true;enabled=false;requestUsage=false;try{if(registered)context.unregisterReceiver(receiver);}catch(IllegalArgumentException ignored){}thread.quitSafely();}
}
