package id.dot.pulse;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.io.*;
import java.util.*;

final class History extends SQLiteOpenHelper {
 static final long DAY=86400000L;
 static final class Point {
  final long t; final Double level,temp,current,volt,power; final int status,thermal;final long expectedMs;
  Point(long t,Double level,Double temp,Double current,Double volt,Double power,int status,int thermal,long expectedMs){this.expectedMs=expectedMs;this.t=t;this.level=level;this.temp=temp;this.current=current;this.volt=volt;this.power=power;this.status=status;this.thermal=thermal;}
  Double metric(int m){switch(m){case 0:return temp;case 1:return level;case 2:return current;case 3:return power;default:return volt;}}
 }
 History(Context c){super(c,"pulse-history.db",null,2);}
 @Override public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE samples (t INTEGER PRIMARY KEY, level REAL, temp REAL, current REAL, volt REAL, power REAL, status INTEGER, thermal INTEGER, expected_ms INTEGER NOT NULL DEFAULT 30000)");}
 @Override public void onUpgrade(SQLiteDatabase d,int from,int to){if(from<2)d.execSQL("ALTER TABLE samples ADD COLUMN expected_ms INTEGER NOT NULL DEFAULT 30000");}
 void add(Reading r,long expectedMs){
  ContentValues v=new ContentValues();v.put("t",r.time);v.put("level",r.percent);v.put("temp",r.temp);v.put("current",r.current);
  v.put("volt",r.volts);v.put("power",r.watts);v.put("status",r.status);v.put("thermal",r.thermal);v.put("expected_ms",expectedMs);
  SQLiteDatabase d=getWritableDatabase();d.insertWithOnConflict("samples",null,v,SQLiteDatabase.CONFLICT_REPLACE);
  d.delete("samples","t<?",new String[]{Long.toString(r.time-7*DAY)});
 }
 List<Point> points(long since){
  List<Point> rows=new ArrayList<>();
  try(Cursor c=getReadableDatabase().query("samples",null,"t>=?",new String[]{String.valueOf(since)},null,null,"t ASC")){
   while(c.moveToNext())rows.add(new Point(c.getLong(0),n(c,1),n(c,2),n(c,3),n(c,4),n(c,5),c.getInt(6),c.getInt(7),c.getLong(8)));
  }return rows;
 }
 private static Double n(Cursor c,int k){return c.isNull(k)?null:c.getDouble(k);}
 void clear(){getWritableDatabase().delete("samples",null,null);}
 void export(Writer w) throws IOException {
  w.write("timestamp_epoch_ms,battery_percent,battery_temp_c,current_ma,voltage_v,battery_net_power_w,status_android,thermal_status_android,expected_interval_ms\n");
  for(Point p:points(System.currentTimeMillis()-7*DAY)){
   w.write(p.t+","+csv(p.level)+","+csv(p.temp)+","+csv(p.current)+","+csv(p.volt)+","+csv(p.power)+","+p.status+","+p.thermal+","+p.expectedMs+"\n");
  }
 }
 private static String csv(Double x){return x==null?"":Double.toString(x);}
}
