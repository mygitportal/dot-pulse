package id.dot.pulse;

import java.util.Locale;

final class Reading {
 final long time;
 final Double percent,temp,volts,current,average,charge,energy,watts,headroom;
 final int status,plug,health,thermal;
 final Integer cycles;
 final Long remainingMs;
 final String technology;

 Reading(long time, Double percent,Double temp,Double volts,Double current,Double average,Double charge,Double energy,int status,int plug,int health,int thermal,Integer cycles,Long remainingMs,Double headroom,String technology) {
  this.time=time;this.percent=percent;this.temp=temp;this.volts=volts;this.current=current;this.average=average;
  this.charge=charge;this.energy=energy;this.status=status;this.plug=plug;this.health=health;this.thermal=thermal;
  this.cycles=cycles;this.remainingMs=remainingMs;this.headroom=headroom;this.technology=technology;
  this.watts=volts==null||current==null?null:volts*current/1000.0;
 }
 static Double percentage(int level,int scale){return scale>0&&level>=0&&level<=scale?100.0*level/scale:null;}
 static Double temp(int raw){return raw==Integer.MIN_VALUE||raw< -500||raw>1500?null:raw/10.0;}
 static Double voltage(int mV){return mV<=0||mV>20000?null:mV/1000.0;}
 static Double current(int uA){return uA==Integer.MIN_VALUE?null:uA/1000.0;}
 static Double charge(int uAh){return uAh<0?null:uAh/1000.0;}
 static Double energy(long nWh){return nWh<0?null:nWh/1e9;}
 static Double headroom(float h){return Float.isNaN(h)||Float.isInfinite(h)||h<0?null:(double)h;}
 static String value(Double n,int decimals,String unit){return n==null?"—":String.format(Locale.US,"%."+decimals+"f%s",n,unit);}
 static String signed(Double n,int decimals,String unit){return n==null?"—":String.format(Locale.US,"%+."+decimals+"f%s",n==0.0?0.0:n,unit);}
 static String status(int v){switch(v){case 2:return "Mengisi";case 3:return "Menguras";case 4:return "Tidak mengisi";case 5:return "Penuh";default:return "Tidak diketahui";}}
 static String plugged(int v){if(v<0)return "Tidak diketahui";if(v==0)return "Baterai";String s="";if((v&1)!=0)s+="AC ";if((v&2)!=0)s+="USB ";if((v&4)!=0)s+="Nirkabel ";if((v&8)!=0)s+="Dock ";return s.trim().isEmpty()?"Sumber "+v:s.trim();}
 static String health(int v){switch(v){case 2:return "Baik (OS)";case 3:return "Overheat (OS)";case 4:return "Mati (OS)";case 5:return "Overvoltage (OS)";case 6:return "Gagal (OS)";case 7:return "Dingin (OS)";default:return "Tidak diketahui";}}
 static String thermal(int v){switch(v){case 0:return "NONE · Normal";case 1:return "LIGHT · Ringan";case 2:return "MODERATE · Sedang";case 3:return "SEVERE · Berat";case 4:return "CRITICAL · Kritis";case 5:return "EMERGENCY · Darurat";case 6:return "SHUTDOWN · Mati";default:return "Tidak tersedia";}}
 static String duration(Long ms){if(ms==null||ms<0)return "—";long m=ms/60000;return m>=60?String.format(Locale.US,"%dj %02dm",m/60,m%60):m+" menit";}
}
