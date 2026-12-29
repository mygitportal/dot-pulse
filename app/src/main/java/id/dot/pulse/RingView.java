package id.dot.pulse;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Locale;
final class RingView extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private Double level;private boolean charge;
 RingView(Context c){super(c);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);}
 void setLevel(Double level,boolean charge){if(java.util.Objects.equals(this.level,level)&&this.charge==charge)return;this.level=level;this.charge=charge;setContentDescription(level==null?"Level baterai tidak tersedia":"Level baterai "+Math.round(level)+" persen");invalidate();}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float size=Math.min(getWidth(),getHeight()),cx=getWidth()/2f,cy=getHeight()/2f,r=size*.39f;
 p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(size*.064f);p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xFF333833);c.drawCircle(cx,cy,r,p);
 if(level!=null){p.setColor(level<=15?0xFFFF927D:0xFFD4F797);c.drawArc(cx-r,cy-r,cx+r,cy+r,-90,(float)(3.6*level),false,p);}
 p.setStyle(Paint.Style.FILL);p.setColor(0xFFF2F6F9);p.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));p.setTextAlign(Paint.Align.CENTER);p.setTextSize(size*.245f);c.drawText(level==null?"—":String.format(Locale.US,"%.0f%%",level),cx,cy+size*.026f,p);
 p.setTextSize(size*.079f);p.setColor(0xFFAFB2AA);c.drawText(charge?"CHARGING":"BATTERY",cx,cy+size*.16f,p);
 }
}
