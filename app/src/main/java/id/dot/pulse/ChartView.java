package id.dot.pulse;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.*;

final class ChartView extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private List<History.Point> rows=Collections.emptyList();
 private long start,end;
 private int metric=0;
 private final float d;private final Language language;
 private int color=Color.rgb(119,244,181);
 ChartView(Context c){super(c);d=getResources().getDisplayMetrics().density;language=Language.of(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
 void setData(List<History.Point> r,long start,long end,int m){rows=r;this.start=start;this.end=end;metric=m;color=m==0?Ui.AMBER:m==1?Ui.ACCENT:m==2?0xFF8DBFFF:0xFFBCA4FF;invalidate();setContentDescription(language.t("History chart ","Grafik riwayat ")+r.size()+language.t(" samples; gaps not recorded"," sampel; celah tidak direkam"));}
 @Override protected void onDraw(Canvas c){
  super.onDraw(c);float l=47*d, r=getWidth()-12*d,t=16*d,b=getHeight()-30*d;if(r<=l||b<=t)return;
  double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;int valid=0;
  for(History.Point q:rows){Double x=q.metric(metric);if(x!=null){min=Math.min(min,x);max=Math.max(max,x);valid++;}}
  p.setStyle(Paint.Style.FILL);p.setTextSize(11*d);p.setColor(Ui.MUTED);
  if(valid==0){p.setTextAlign(Paint.Align.CENTER);c.drawText(language.t("No valid samples","Belum ada sampel valid"),getWidth()/2f,getHeight()/2f,p);return;}
  if(metric==1){min=0;max=100;}else{double span=Math.max(max-min,metric==0?2:metric==2?100:.5);double mid=(max+min)/2;min=mid-span*.6;max=mid+span*.6;}
  p.setTextAlign(Paint.Align.RIGHT);
  for(int i=0;i<4;i++){float y=t+(b-t)*i/3;double val=max-(max-min)*i/3;p.setColor(Ui.MUTED);c.drawText(String.format(Locale.US,metric==2||metric==1?"%.0f":"%.1f",val),l-7*d,y+4*d,p);p.setColor(Ui.LINE);p.setStrokeWidth(d);c.drawLine(l,y,r,y,p);}
  p.setColor(Ui.MUTED);p.setTextAlign(Paint.Align.LEFT);c.drawText(language.t("Start","Awal"),l,b+19*d,p);p.setTextAlign(Paint.Align.RIGHT);c.drawText(language.t("Now","Sekarang"),r,b+19*d,p);
  Path path=new Path(); boolean open=false;long last=0,lastExpected=30000;long dt=Math.max(1,end-start);
  p.setColor(color);p.setStrokeWidth(2.1f*d);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
  for(History.Point q:rows){Double v=q.metric(metric);if(v==null){open=false;continue;}float x=(float)(l+(r-l)*Math.max(0,Math.min(1,(double)(q.t-start)/dt)));float y=(float)(b-(b-t)*(Math.max(min,Math.min(max,v))-min)/(max-min));if(!open||q.t-last>Math.max(10000,2*Math.max(q.expectedMs,lastExpected))||q.t<=last){path.moveTo(x,y);c.drawCircle(x,y,1.5f*d,p);}else path.lineTo(x,y);open=true;last=q.t;lastExpected=q.expectedMs;}
  c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
 }
}
