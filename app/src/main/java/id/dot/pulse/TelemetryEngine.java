package id.dot.pulse;
import android.content.*;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.util.*;

/** Process-wide single writer and scheduler for live UI + foreground service. */
final class TelemetryEngine {
 interface Listener{void changed(Snapshot s);}
 interface HistoryListener{void loaded(List<History.Point> data,long end,String error);}
 interface Done{void done(boolean ok);}
 static final class Snapshot {
  final Reading reading;final boolean session;final long sampledElapsed,startedElapsed,lastSavedElapsed;final int saved;final String error;
  Snapshot(Reading r,boolean s,long sample,long start,long write,int count,String e){reading=r;session=s;sampledElapsed=sample;startedElapsed=start;lastSavedElapsed=write;saved=count;error=e;}
 }
 private static TelemetryEngine instance;
 static synchronized TelemetryEngine get(Context c){if(instance==null)instance=new TelemetryEngine(c.getApplicationContext());return instance;}
 private final Context context;
 private final Handler main=new Handler(Looper.getMainLooper()), work;
 private final Monitor monitor;private final History history;
 private final Set<Listener> listeners=new LinkedHashSet<>();
 private boolean visible=false,session=false;
 private int interval=2000,count=0;
 private long started=-1,lastWrite=-1,lastSample=-1;
 private Reading reading;private String error="";
 private volatile Snapshot latest=new Snapshot(null,false,-1,-1,-1,0,"");
 private final Runnable poll=this::sample;
 private TelemetryEngine(Context c){context=c;monitor=new Monitor(c);history=new History(c);HandlerThread t=new HandlerThread("pulse-telemetry");t.start();work=new Handler(t.getLooper());interval=SamplingPolicy.sanitize(c.getSharedPreferences("pulse",0).getInt("interval",2000));}
 Snapshot snapshot(){return latest;}
 void addListener(Listener l){listeners.add(l);l.changed(latest);}
 void removeListener(Listener l){listeners.remove(l);}
 void visible(boolean v){work.post(()->{visible=v;reschedule(true);});}
 void interval(int ms){work.post(()->{interval=SamplingPolicy.sanitize(ms);reschedule(true);});}
 void begin(){work.post(()->{if(!session){session=true;count=0;started=SystemClock.elapsedRealtime();lastWrite=-1;error="";publish();reschedule(true);}});}
 void end(){work.post(()->{if(session){session=false;publish();reschedule(true);}});}
 private void reschedule(boolean immediately){work.removeCallbacks(poll);if(SamplingPolicy.active(visible,session)){if(immediately)work.post(poll);else {long delay=SamplingPolicy.sample(interval,visible,session);if(lastWrite>=0){long due=lastWrite+SamplingPolicy.log(session)-SystemClock.elapsedRealtime();if(due>0)delay=Math.min(delay,Math.max(50,due));}work.postDelayed(poll,delay);}}}
 private void sample(){
  if(!SamplingPolicy.active(visible,session))return;
  long now=SystemClock.elapsedRealtime();
  try{
   Reading r=monitor.read();reading=r;lastSample=now;error="";
   if(SamplingPolicy.due(now,lastWrite,SamplingPolicy.log(session))){
    // Do not log a totally empty probe as if it were a useful sample.
    if(r.percent!=null||r.temp!=null||r.current!=null||r.volts!=null||r.thermal>=0){try{history.add(r,SamplingPolicy.log(session));lastWrite=now;if(session)count++;}catch(RuntimeException x){error="history";}}
    else error="sensor";
   }
  }catch(RuntimeException e){error="sensor";}
  publish();reschedule(false);
 }
 private void publish(){Snapshot s=new Snapshot(reading,session,lastSample,started,lastWrite,count,error);latest=s;main.post(()->{for(Listener l:new ArrayList<>(listeners))l.changed(s);});}
 void history(long window,HistoryListener l){work.post(()->{long end=System.currentTimeMillis();try{List<History.Point> p=history.points(end-window);main.post(()->l.loaded(p,end,""));}catch(RuntimeException e){main.post(()->l.loaded(Collections.emptyList(),end,"history"));}});}
 void clear(Done d){work.post(()->{boolean ok=true;try{history.clear();lastWrite=-1;count=0;publish();}catch(RuntimeException e){ok=false;}final boolean b=ok;main.post(()->d.done(b));});}
 void export(Uri uri,Done d){work.post(()->{boolean ok=false;try(OutputStream out=context.getContentResolver().openOutputStream(uri,"w")){if(out==null)throw new IOException();try(Writer w=new OutputStreamWriter(out,java.nio.charset.StandardCharsets.UTF_8)){history.export(w);}ok=true;}catch(Exception ignored){}final boolean b=ok;main.post(()->d.done(b));});}
}
