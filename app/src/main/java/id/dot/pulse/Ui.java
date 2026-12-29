package id.dot.pulse;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

final class Ui {
 static final int BG=0xFF101820,SURFACE=0xFF192630,HERO=0xFF233A46,LINE=0xFF354653,TEXT=0xFFF2F5F7,MUTED=0xFFB3C3CC,ACCENT=0xFF9DDCE6,AMBER=0xFFFFC284,RED=0xFFFFAAA1;
 final Context c;final Language l;
 Ui(Context c,Language l){this.c=c;this.l=l;}
 int dp(float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 TextView text(String s,float sp,int color,boolean bold){TextView t=new TextView(c);t.setText(s);t.setTextSize(sp);t.setTextColor(color);t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",Typeface.NORMAL));t.setIncludeFontPadding(true);return t;}
 LinearLayout column(){LinearLayout a=new LinearLayout(c);a.setOrientation(LinearLayout.VERTICAL);return a;}
 LinearLayout row(){LinearLayout a=new LinearLayout(c);a.setOrientation(LinearLayout.HORIZONTAL);a.setGravity(Gravity.CENTER_VERTICAL);return a;}
 void add(LinearLayout p,View v,int w,int h){p.addView(v,new LinearLayout.LayoutParams(w,h));}
 void fill(LinearLayout p,View v){add(p,v,-1,-2);}
 void weight(LinearLayout p,View v){p.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 void gap(LinearLayout p,int h){add(p,new View(c),1,dp(h));}
 void margin(LinearLayout p,View v,int top){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);p.addView(v,lp);}
 GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 Drawable ripple(int color,int radius){return new RippleDrawable(ColorStateList.valueOf(0x40FFFFFF),shape(color,radius),null);}
 TextView button(String s,boolean primary,Runnable run){TextView t=text(s,14,primary?BG:ACCENT,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(48));t.setPadding(dp(10),dp(10),dp(10),dp(10));t.setBackground(ripple(primary?ACCENT:SURFACE,14));t.setOnClickListener(v->run.run());t.setFocusable(true);return t;}
 TextView small(String s){return text(s,12,MUTED,false);}
 TextView number(String s,int size,int color){TextView t=text(s,size,color,true);t.setFontFeatureSettings("tnum");return t;}
 void title(LinearLayout p,String s,String note){fill(p,text(s,26,TEXT,true));if(!note.isEmpty())margin(p,small(note),2);gap(p,13);}
 LinearLayout section(LinearLayout p,String title){gap(p,18);View line=new View(c);line.setBackgroundColor(LINE);add(p,line,-1,dp(1));gap(p,12);LinearLayout s=column();fill(s,text(title,17,TEXT,true));gap(s,8);fill(p,s);return s;}
 LinearLayout panel(LinearLayout p,int color){LinearLayout s=column();s.setPadding(dp(16),dp(14),dp(16),dp(14));s.setBackground(shape(color,20));margin(p,s,10);return s;}
 TextView metric(LinearLayout p,String label,int size,int color){fill(p,small(label));TextView t=number("—",size,color);fill(p,t);return t;}
 TextView detail(LinearLayout p,String title,String subtitle){LinearLayout h=row();h.setPadding(0,dp(8),0,dp(8));LinearLayout left=column();fill(left,text(title,15,TEXT,true));if(subtitle!=null&&!subtitle.isEmpty())fill(left,small(subtitle));weight(h,left);TextView v=number("—",15,TEXT);v.setMaxLines(3);v.setGravity(Gravity.END);v.setPadding(dp(10),0,0,0);add(h,v,-2,-2);fill(p,h);return v;}
 void set(TextView t,String s){if(t!=null&&s!=null&&!s.contentEquals(t.getText()))t.setText(s);}
 void tint(TextView t,int color){if(t!=null&&t.getCurrentTextColor()!=color)t.setTextColor(color);}
 ProgressBar progress(int color){ProgressBar b=new ProgressBar(c,null,android.R.attr.progressBarStyleHorizontal);b.setMax(1000);b.setProgressTintList(ColorStateList.valueOf(color));b.setProgressBackgroundTintList(ColorStateList.valueOf(LINE));return b;}
 void bar(LinearLayout p,ProgressBar b,int height){add(p,b,-1,dp(height));}
}
