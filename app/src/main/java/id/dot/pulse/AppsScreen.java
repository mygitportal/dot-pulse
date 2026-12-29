package id.dot.pulse;
import android.widget.*;
import java.util.*;
final class AppsScreen extends Screen{
 final TextView state,connect,refresh;final LinearLayout list;private long shownVersion=-1;
 AppsScreen(MainActivity a){super(a);u.title(root,t("App energy","Energi per aplikasi"),t("Android UID attribution, not live app wattage.","Atribusi UID Android, bukan watt realtime."));
  LinearLayout p=u.panel(root,Ui.SURFACE);state=u.small("");u.fill(p,state);LinearLayout h=u.row();connect=u.button(t("Enable ADB","Aktifkan ADB"),false,a::toggleAdb);u.weight(h,connect);u.weight(h,u.button(t("Copy code","Salin kode"),false,a::copyAdb));u.margin(p,h,8);refresh=u.button(t("Refresh estimate","Perbarui estimasi"),true,a::requestUsage);u.margin(p,refresh,8);u.margin(p,u.small(t("Connect authorized ADB over USB or wireless debugging, then run Start-DotPulseADB.ps1 with the session code.","Hubungkan ADB resmi via USB atau wireless debugging, lalu Start-DotPulseADB.ps1 dengan kode sesi.")),8);
  list=u.column();u.margin(root,list,12);adbChanged();
 }
 void render(TelemetryEngine.Snapshot s){adbChanged();}
 void adbChanged(){u.set(state,a.adbStatus());u.set(connect,a.adbEnabled()?t("Disable ADB","Hentikan ADB"):t("Enable ADB","Aktifkan ADB"));u.set(refresh,a.usageBusy?t("Reading estimates…","Membaca estimasi…"):t("Refresh estimate","Perbarui estimasi"));if(shownVersion!=a.usageVersion){shownVersion=a.usageVersion;drawRows();}}
 private void drawRows(){list.removeAllViews();String[] lines=a.usageRaw.split("\\n",-1),h=lines[0].split("\\t",-1);if(h.length!=3||!h[0].equals("OK")){u.fill(list,u.text(t("No data yet","Belum ada data"),18,Ui.TEXT,true));u.fill(list,u.small(a.usageRaw.isEmpty()?t("Refresh after connecting ADB.","Perbarui setelah ADB tersambung."):t("Statistics unavailable or timed out.","Statistik tidak tersedia atau waktu habis.")));return;}
  double total;try{total=Double.parseDouble(h[2]);}catch(Exception e){return;}
  u.fill(list,u.small(t("Reported UID total","Total UID yang dilaporkan")));u.fill(list,u.number(l.value(total,2," mAh"),36,Ui.ACCENT));u.margin(list,u.small(l.time(a.usageTime)+" • "+h[1]+" UID • batterystats --charged. "+t("Shares refer to reported UID estimates only; shared UIDs appear once.","Persentase dari estimasi UID yang dilaporkan; shared UID ditampilkan sekali.")),5);
  int n=0;for(int i=1;i<lines.length;i++){String[] p=lines[i].split("\\t",-1);if(p.length!=3)continue;double mah;try{mah=Double.parseDouble(p[2]);}catch(Exception e){continue;}if(!Double.isFinite(mah)||mah<=0)continue;if(++n>50)break;
   LinearLayout q=u.section(list,p[1].isEmpty()?"UID "+p[0]:p[1]);LinearLayout row=u.row();u.weight(row,u.small("UID "+p[0]));u.add(row,u.number(l.value(mah,2," mAh"),19,Ui.TEXT),-2,-2);u.fill(q,row);ProgressBar b=u.progress(Ui.ACCENT);b.setProgress(total>0?(int)Math.min(1000,Math.round(1000*mah/total)):0);u.bar(q,b,5);
  }
  if(n==0)u.fill(list,u.small(t("No positive attribution yet.","Belum ada atribusi positif.")));
 }
}
