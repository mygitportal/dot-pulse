package id.dot.pulse;
import android.app.LocaleManager;
import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import java.util.Locale;

final class Language {
 static final String SYSTEM="system",EN="en",ID="id";
 final boolean indonesian;final Locale locale;
 private Language(String code){indonesian=ID.equals(code);locale=indonesian?new Locale("id","ID"):Locale.US;}
 static String preference(Context c){
  if(Build.VERSION.SDK_INT>=33){LocaleManager m=c.getSystemService(LocaleManager.class);if(m!=null){LocaleList ls=m.getApplicationLocales();if(!ls.isEmpty()){String lang=ls.get(0).getLanguage();return lang.equals("id")||lang.equals("in")?ID:EN;}return SYSTEM;}}
  String s=c.getSharedPreferences("pulse",0).getString("language",SYSTEM);return ID.equals(s)||EN.equals(s)?s:SYSTEM;
 }
 static Language of(Context c){String p=preference(c);if(SYSTEM.equals(p)){
  Locale l=Resources.getSystem().getConfiguration().getLocales().get(0);
  String lang=l==null?"en":l.getLanguage();
  p=lang.equals("id")||lang.equals("in")?ID:EN;
 }return new Language(p);}
 static void set(Context c,String p){c.getSharedPreferences("pulse",0).edit().putString("language",p).apply();if(Build.VERSION.SDK_INT>=33){LocaleManager m=c.getSystemService(LocaleManager.class);if(m!=null)m.setApplicationLocales(SYSTEM.equals(p)?LocaleList.getEmptyLocaleList():LocaleList.forLanguageTags(p));}}
 String t(String en,String id){return indonesian?id:en;}
 String status(int s){switch(s){case 2:return t("Charging","Mengisi");case 3:return t("Discharging","Menguras");case 4:return t("Not charging","Tidak mengisi");case 5:return t("Full","Penuh");default:return t("Unknown","Tidak diketahui");}}
 String plug(int s){if(s<0)return t("Unknown","Tidak diketahui");if(s==0)return t("Battery","Baterai");String r="";if((s&1)!=0)r+="AC ";if((s&2)!=0)r+="USB ";if((s&4)!=0)r+=t("Wireless ","Nirkabel ");if((s&8)!=0)r+="Dock ";return r.trim().isEmpty()?t("Source ","Sumber ")+s:r.trim();}
 String thermal(int s){String[] en={"Normal","Light","Moderate","Severe","Critical","Emergency","Shutdown"},id={"Normal","Ringan","Sedang","Berat","Kritis","Darurat","Mati"};return s>=0&&s<en.length?t(en[s],id[s]):t("Unavailable","Tidak tersedia");}
 String health(int s){switch(s){case 2:return t("Good (OS)","Baik (OS)");case 3:return t("Overheat (OS)","Panas (OS)");case 4:return t("Dead (OS)","Mati (OS)");case 5:return t("Overvoltage (OS)","Tegangan berlebih (OS)");case 6:return t("Failure (OS)","Gagal (OS)");case 7:return t("Cold (OS)","Dingin (OS)");default:return t("Unknown","Tidak diketahui");}}
 String duration(Long ms){if(ms==null||ms<0)return "—";long m=ms/60000;return m>=60?m/60+t("h ","j ")+String.format(Locale.US,"%02d",m%60)+"m":m+t(" min"," menit");}
 String time(long wall){return new java.text.SimpleDateFormat("HH:mm:ss",locale).format(new java.util.Date(wall));}
 String value(Double d,int precision,String unit){return d==null?"—":String.format(locale,"%."+precision+"f%s",d,unit);}
 String signed(Double d,int precision,String unit){return d==null?"—":String.format(locale,"%+."+precision+"f%s",d==0?0.:d,unit);}
}
