package id.dot.pulse;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Activity{
 Language lang;Ui u;SharedPreferences prefs;TelemetryEngine engine;TelemetryEngine.Snapshot snapshot;ShellBridge adb;
 List<History.Point> historyRows=Collections.emptyList();long historyEnd=System.currentTimeMillis(),window=3600000;int metric=0;String historyError="";
 boolean usageBusy=false;String usageRaw="";long usageTime=0,usageVersion=0;private long usageSeq=0;
 private final Handler main=new Handler(Looper.getMainLooper());private boolean visible=false,destroyed=false,querying=false,starting=false;private long lastQuery=-1;private int historyGeneration=0,page=0;
 private LinearLayout root,nav,body;private ScrollView scroll;private TextView stamp;private Screen screen;
 private final TelemetryEngine.Listener listener=s->{snapshot=s;if(s.session)starting=false;if(visible)refresh();};
 private final Runnable heartbeat=new Runnable(){public void run(){if(!visible||destroyed)return;refresh();main.postDelayed(this,1000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("pulse",0);lang=Language.of(this);u=new Ui(this,lang);engine=TelemetryEngine.get(this);snapshot=engine.snapshot();
  getWindow().setStatusBarColor(Ui.BG);getWindow().setNavigationBarColor(Ui.BG);getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  adb=new ShellBridge(this,()->main.post(()->{if(!destroyed)onAdb();}));buildShell();open(b==null?0:b.getInt("page",0));}
 private String t(String en,String id){return lang.t(en,id);}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 @Override protected void onStart(){super.onStart();visible=true;engine.addListener(listener);engine.visible(true);main.removeCallbacks(heartbeat);main.post(heartbeat);lastQuery=-1;refresh();}
 @Override protected void onStop(){visible=false;main.removeCallbacks(heartbeat);engine.removeListener(listener);engine.visible(false);super.onStop();}
 @Override protected void onDestroy(){destroyed=true;if(adb!=null)adb.close();main.removeCallbacksAndMessages(null);super.onDestroy();}
 @Override protected void onSaveInstanceState(Bundle out){out.putInt("page",page);super.onSaveInstanceState(out);}
 private void buildShell(){
  root=u.column();root.setBackgroundColor(Ui.BG);root.setPadding(u.dp(16),u.dp(7),u.dp(16),u.dp(7));setContentView(root);LinearLayout top=u.row();TextView name=u.text("Dot Pulse",26,Ui.TEXT,true);name.setLetterSpacing(-.025f);u.weight(top,name);u.add(top,u.button(t("Settings","Pengaturan"),false,()->open(3)),-2,-2);u.fill(root,top);
  stamp=u.small(t("Waiting for sensors","Menunggu sensor"));u.margin(root,stamp,5);
  scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setVerticalScrollBarEnabled(false);body=u.column();body.setPadding(0,u.dp(10),0,u.dp(14));scroll.addView(body,new ScrollView.LayoutParams(-1,-2));root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  nav=u.row();nav.setPadding(0,u.dp(5),0,u.dp(3));u.fill(root,nav);
 }
 void open(int p){
  page=p;body.removeAllViews();nav.removeAllViews();String[] names={t("Live","Langsung"),t("Apps","Aplikasi"),t("History","Riwayat"),t("Sensors","Sensor")};int[] ids={0,4,1,2};
  for(int i=0;i<ids.length;i++){final int x=ids[i];u.weight(nav,u.button(names[i],page==x,()->open(x)));}
  screen=p==0?new DashboardScreen(this):p==1?new HistoryScreen(this):p==2?new SensorScreen(this):p==4?new AppsScreen(this):new SettingsScreen(this);u.fill(body,screen.root);scroll.scrollTo(0,0);lastQuery=-1;historyGeneration++;querying=false;refresh();
 }
 private void refresh(){
  if(screen==null||destroyed)return;TelemetryEngine.Snapshot s=snapshot=engine.snapshot();long now=SystemClock.elapsedRealtime();
  String label=s.reading==null?t("Waiting for sensors","Menunggu sensor"):t("Last sample ","Sampel terakhir ")+lang.time(s.reading.time)+" • "+Math.max(0,(now-s.sampledElapsed)/1000)+"s "+t("ago","lalu");
  if(s.reading!=null&&SamplingPolicy.stale(now,s.sampledElapsed,interval()))label+=" • "+t("STALE","TERLAMBAT");
  if(!s.error.isEmpty())label+=" • "+(s.error.equals("history")?t("Save failed","Gagal simpan"):t("Sensor unavailable","Sensor tidak tersedia"));
  if(starting&&!s.session)label+=" • "+t("Starting session…","Memulai sesi…");u.set(stamp,label);u.tint(stamp,!s.error.isEmpty()?Ui.RED:Ui.MUTED);screen.render(s);
  if(visible&&(page==0||page==1)&&!querying&&SamplingPolicy.due(now,lastQuery,s.session?5000:15000)){
   final int g=historyGeneration;querying=true;lastQuery=now;engine.history(page==0?3600000:window,(pts,end,error)->{if(destroyed||g!=historyGeneration)return;querying=false;historyRows=pts;historyEnd=end;historyError=error;if(screen!=null)screen.historyChanged();});
  }
 }
 int interval(){return SamplingPolicy.sanitize(prefs.getInt("interval",2000));}float warning(){return prefs.getFloat("warn",42);}
 void changeInterval(int ms){prefs.edit().putInt("interval",ms).apply();engine.interval(ms);open(3);}
 void changeLanguage(String code){if(Language.preference(this).equals(code))return;Language.set(this,code);if(Build.VERSION.SDK_INT<33)recreate();else{main.postDelayed(()->{if(!destroyed){Language next=Language.of(this);if(next.indonesian!=lang.indonesian||!Language.preference(this).equals(code))recreate();else open(3);}},450);}}
 void toggleRecording(){if(engine.snapshot().session||starting){starting=false;stopService(new Intent(this,RecordingService.class));return;}if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},102);return;}startRecording();}
 private void startRecording(){NotificationManager n=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);if(n==null||!n.areNotificationsEnabled()){toast(t("Enable notifications for recording.","Aktifkan notifikasi untuk sesi rekam."));return;}
  NotificationChannel ch=n.getNotificationChannel(RecordingService.CHANNEL);if(ch!=null&&ch.getImportance()==NotificationManager.IMPORTANCE_NONE){toast(t("Recording notification channel is disabled.","Channel notifikasi sesi diblokir."));return;}
  try{starting=true;startForegroundService(new Intent(this,RecordingService.class));refresh();main.postDelayed(()->{if(!destroyed&&starting&&!engine.snapshot().session){starting=false;toast(t("Session did not start. Check system restrictions.","Sesi tidak dimulai. Cek pembatasan sistem."));refresh();}},7000);}catch(RuntimeException e){starting=false;toast(t("System prevented recording.","Sistem mencegah sesi rekam."));}}
 @Override public void onRequestPermissionsResult(int req,String[] p,int[] granted){super.onRequestPermissionsResult(req,p,granted);if(req==102){if(granted.length>0&&granted[0]==PackageManager.PERMISSION_GRANTED)startRecording();else toast(t("Live monitoring still works without notifications.","Monitoring live tetap berfungsi tanpa notifikasi."));}}
 boolean adbEnabled(){return adb!=null&&adb.enabled();}
 String adbStatus(){if(adb==null)return t("ADB unavailable","ADB tidak tersedia");if(!adb.enabled())return t("ADB off","ADB tidak aktif");return adb.ready()?t("ADB connected","ADB tersambung"):t("Waiting for collector • code ","Menunggu collector • kode ")+adb.code();}
 void toggleAdb(){if(adb==null)return;if(adb.enabled()){adb.disconnect();usageBusy=false;}else{adb.connect();if(!adb.enabled()){toast(t("ADB receiver unavailable on this firmware.","Receiver ADB tidak tersedia di firmware ini."));return;}new AlertDialog.Builder(this).setTitle(t("Direct ADB","ADB langsung")).setMessage(t("Session code: ","Kode sesi: ")+adb.code()+"\n\n"+t("Run Start-DotPulseADB.ps1 on your authorized computer. No extra phone app.","Jalankan Start-DotPulseADB.ps1 di komputer yang sudah diotorisasi. Tidak perlu app tambahan.")).setPositiveButton("OK",null).show();}if(screen!=null)screen.adbChanged();}
 void copyAdb(){if(!adbEnabled()){toast(t("Enable ADB first","Aktifkan ADB dulu"));return;}copy("Dot Pulse session",adb.code());}
 private void onAdb(){if(adb.usageSequence()!=usageSeq){usageSeq=adb.usageSequence();usageRaw=adb.latestUsage();usageTime=System.currentTimeMillis();usageBusy=false;usageVersion++;}if(visible&&screen!=null)screen.adbChanged();}
 void requestUsage(){if(adb==null||!adb.ready()){toast(t("Connect the ADB collector first","Hubungkan collector ADB dulu"));return;}if(usageBusy||!adb.requestUsage())return;usageBusy=true;if(screen!=null)screen.adbChanged();long expected=usageSeq;main.postDelayed(()->{if(!destroyed&&usageBusy&&usageSeq==expected){usageBusy=false;adb.cancelUsage();usageRaw="UNAVAILABLE";usageVersion++;if(screen!=null)screen.adbChanged();}},35000);}
 String[] charger(){
  Reading r=snapshot==null?null:snapshot.reading;if(r!=null&&r.plug==0)return new String[]{"—",t("Charger disconnected","Charger tidak terpasang")};if(adb==null||!adb.ready())return new String[]{"—",t("Enable ADB and run the collector.","Aktifkan ADB dan jalankan collector.")};
  if(adb.inputAt()<=0||SystemClock.elapsedRealtime()-adb.inputAt()>12000)return new String[]{"—",t("Waiting for fresh input data","Menunggu data input terbaru")};
  String[] p=adb.latestInput().split("\\t",-1);if(p.length==5&&p[0].equals("OK"))try{return new String[]{lang.value(Double.parseDouble(p[4]),2," W"),lang.value(Double.parseDouble(p[2]),2," V")+" • "+lang.value(Double.parseDouble(p[3]),3," A")+" • "+p[1]+"/current_now"};}catch(RuntimeException ignored){}
  return new String[]{"—",t("Input sensor unavailable or blocked by OEM.","Sensor input tidak tersedia atau diblokir OEM.")};
 }
 private void copy(String label,String s){((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText(label,s));toast(t("Copied","Disalin"));}
 void copySnapshot(){Reading r=engine.snapshot().reading;if(r==null){toast(t("Waiting for sensors","Menunggu sensor"));return;}String[] c=charger();copy("Dot Pulse","Dot Pulse 1.3 beta\n"+Build.MANUFACTURER+" "+Build.MODEL+" / API "+Build.VERSION.SDK_INT+"\n"+new Date(r.time)+"\n"+t("Battery ","Baterai ")+lang.value(r.percent,1,"%")+"\n"+t("Temperature ","Suhu ")+lang.value(r.temp,1," °C")+"\n"+t("Thermal ","Termal ")+lang.thermal(r.thermal)+"\n"+t("Voltage ","Tegangan ")+lang.value(r.volts,3," V")+"\n"+t("Net current ","Arus net ")+lang.signed(r.current,0," mA")+"\n"+t("Net power ","Daya net ")+lang.signed(r.watts,2," W")+"\n"+t("Input charger ","Daya charger ")+c[0]+"\n"+lang.status(r.status)+" / "+lang.plug(r.plug)+"\n"+t("Health ","Kondisi ")+lang.health(r.health)+"\n"+t("Cycles ","Siklus ")+(r.cycles==null?"—":r.cycles)+"\n"+t("Remaining charge ","Muatan tersisa ")+lang.value(r.charge,0," mAh")+"\n"+t("Session active: ","Sesi aktif: ")+engine.snapshot().session+"\n"+t("Session saved samples: ","Sampel sesi tersimpan: ")+engine.snapshot().saved+"\n"+t("Last saved age (s): ","Usia sampel tersimpan (dtk): ")+(engine.snapshot().lastSavedElapsed<0?"—":String.valueOf(Math.max(0,(SystemClock.elapsedRealtime()-engine.snapshot().lastSavedElapsed)/1000)))+"\n"+t("Engine error: ","Error mesin: ")+(engine.snapshot().error.isEmpty()?"—":engine.snapshot().error));}
 void clearHistory(){new AlertDialog.Builder(this).setTitle(t("Clear history?","Hapus riwayat?")).setMessage(t("Saved samples are deleted. Live recording continues if active.","Sampel tersimpan dihapus. Rekaman aktif tetap berjalan.")).setNegativeButton(t("Cancel","Batal"),null).setPositiveButton(t("Clear","Hapus"),(d,w)->engine.clear(ok->{if(destroyed)return;historyRows=Collections.emptyList();lastQuery=-1;toast(ok?t("History cleared","Riwayat dihapus"):t("Clear failed","Gagal menghapus"));refresh();})).show();}
 void export(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("text/csv");i.putExtra(Intent.EXTRA_TITLE,"DotPulse-history-"+new java.text.SimpleDateFormat("yyyyMMdd-HHmm",Locale.US).format(new Date())+".csv");try{startActivityForResult(i,101);}catch(ActivityNotFoundException e){toast(t("File picker unavailable","Pemilih file tidak tersedia"));}}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==101&&result==RESULT_OK&&data!=null&&data.getData()!=null)engine.export(data.getData(),ok->{if(!destroyed)toast(ok?t("CSV saved","CSV disimpan"):t("Export failed","Ekspor gagal"));});}
 @Override public void onBackPressed(){if(page!=0)open(0);else super.onBackPressed();}
}
