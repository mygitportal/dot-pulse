package id.dot.pulse;
import android.app.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;

public final class RecordingService extends Service{
 static final String STOP="id.dot.pulse.STOP",CHANNEL="pulse_recording";
 static final int NOTICE=106;
 private TelemetryEngine engine;private NotificationManager nm;private boolean started=false;private PowerManager.WakeLock lock;
 private long lastNotify=-1;
 private final TelemetryEngine.Listener listener=s->{
  if(!started||!s.session)return;long now=SystemClock.elapsedRealtime();
  if(!SamplingPolicy.due(now,lastNotify,SamplingPolicy.SESSION_MS))return;lastNotify=now;
  Language l=Language.of(this);Reading r=s.reading;String title=l.t("Dot Pulse · recording","Dot Pulse · merekam"),msg=l.t("Waiting for sensors","Menunggu sensor");
  if(r!=null){float warn=getSharedPreferences("pulse",0).getFloat("warn",42);if(r.temp!=null&&r.temp>=warn)title=l.t("Dot Pulse · temperature threshold","Dot Pulse · ambang suhu terlampaui");
   msg=l.value(r.percent,0,"%")+"  |  "+l.value(r.temp,1,"°C")+"  |  "+l.signed(r.watts,2," W")+"  |  "+s.saved+" "+l.t("samples","sampel")+"  "+l.time(r.time);}
  if(!s.error.isEmpty())msg=l.t("Sample unavailable or not saved","Sampel tidak tersedia atau gagal disimpan");
  try{nm.notify(NOTICE,notice(title,msg));}catch(RuntimeException ignored){}
 };
 @Override public void onCreate(){super.onCreate();nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);Language l=Language.of(this);nm.createNotificationChannel(new NotificationChannel(CHANNEL,l.t("Battery recording","Rekam baterai"),NotificationManager.IMPORTANCE_LOW));engine=TelemetryEngine.get(this);}
 private Notification notice(String title,String msg){
  Language l=Language.of(this);PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,RecordingService.class).setAction(STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  return new Notification.Builder(this,CHANNEL).setSmallIcon(R.drawable.ic_notice).setContentTitle(title).setContentText(msg).setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(true)
   .setStyle(new Notification.BigTextStyle().bigText(msg)).addAction(new Notification.Action.Builder(R.drawable.ic_notice,l.t("Stop","Hentikan"),stop).build()).build();
 }
 @Override public int onStartCommand(Intent i,int flags,int id){
  if(i!=null&&STOP.equals(i.getAction())){stopSelf();return START_NOT_STICKY;}if(started)return START_NOT_STICKY;
  Language l=Language.of(this);try{Notification n=notice(l.t("Dot Pulse · recording","Dot Pulse · merekam"),l.t("Starting sensors","Memulai sensor"));if(Build.VERSION.SDK_INT>=34)startForeground(NOTICE,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);else startForeground(NOTICE,n);started=true;
   if(getSharedPreferences("pulse",0).getBoolean("keep_awake",false)){try{PowerManager pm=(PowerManager)getSystemService(POWER_SERVICE);lock=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"dotpulse:measurement");lock.setReferenceCounted(false);lock.acquire(30*60*1000L);}catch(RuntimeException ignored){}}
   engine.addListener(listener);engine.begin();
  }catch(RuntimeException e){stopSelf();}return START_NOT_STICKY;
 }
 @Override public void onDestroy(){started=false;if(engine!=null){engine.removeListener(listener);engine.end();}if(lock!=null&&lock.isHeld())lock.release();stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
 @Override public IBinder onBind(Intent i){return null;}
}
