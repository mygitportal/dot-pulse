package id.dot.pulse;
import android.widget.*;
import java.util.*;
final class HistoryScreen extends Screen{
 final ChartView chart;final TextView summary;
 HistoryScreen(MainActivity a){super(a);u.title(root,t("History","Riwayat"),t("Real saved samples. Gaps are not interpolated.","Sampel asli. Celah tidak diinterpolasi."));
  LinearLayout r=u.row();long[] ranges={3600000L,21600000L,86400000L};for(long x:ranges){u.weight(r,u.button((x/3600000)+t(" hr"," jam"),a.window==x,()->{a.window=x;a.open(1);}));}u.fill(root,r);u.gap(root,8);
  LinearLayout m=u.row();String[] names={t("Temp","Suhu"),t("Level","Level"),t("Current","Arus"),t("Power","Daya")};for(int i=0;i<4;i++){final int j=i;u.weight(m,u.button(names[i],a.metric==i,()->{a.metric=j;a.open(1);}));}u.fill(root,m);u.gap(root,10);
  chart=new ChartView(a);u.add(root,chart,-1,u.dp(280));summary=u.small("");u.margin(root,summary,6);u.margin(root,u.small(t("Seven-day local retention. Sampling pauses outside a live view unless a session is active.","Riwayat lokal tujuh hari. Sampling berhenti di luar layar live kecuali sesi aktif.")),12);
  LinearLayout data=u.section(root,t("Your data","Data kamu"));u.fill(data,u.button(t("Export CSV","Ekspor CSV"),true,a::export));u.margin(data,u.button(t("Clear history","Hapus riwayat"),false,a::clearHistory),8);historyChanged();
 }
 void render(TelemetryEngine.Snapshot s){}
 void historyChanged(){if(chart==null)return;long end=a.historyEnd>0?a.historyEnd:System.currentTimeMillis(),start=end-a.window;List<History.Point> pts=new ArrayList<>();double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;int n=0;for(History.Point q:a.historyRows)if(q.t>=start&&q.t<=end){pts.add(q);Double x=q.metric(a.metric);if(x!=null){lo=Math.min(lo,x);hi=Math.max(hi,x);n++;}}
  chart.setData(pts,start,end,a.metric);String[] unit={"°C","%"," mA"," W"};u.set(summary,!a.historyError.isEmpty()?t("History read failed","Gagal membaca riwayat"):n==0?t("No valid samples yet","Belum ada sampel valid"):n+" "+t("samples • min ","sampel • min ")+l.value(lo,1,unit[a.metric])+" • max "+l.value(hi,1,unit[a.metric]));}
}
