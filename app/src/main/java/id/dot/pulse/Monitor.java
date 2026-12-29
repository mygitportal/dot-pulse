package id.dot.pulse;
import android.content.*;
import android.os.*;

final class Monitor {
 private final Context context;
 private final BatteryManager bm;
 private final PowerManager pm;
 private long lastSlow=-120000, lastHead=-120000;
 private Long remaining;
 private int lastStatus=-1;
 private Double head;
 Monitor(Context c){context=c.getApplicationContext();bm=(BatteryManager)c.getSystemService(Context.BATTERY_SERVICE);pm=(PowerManager)c.getSystemService(Context.POWER_SERVICE);}
 private int prop(int id){try{return bm==null?Integer.MIN_VALUE:bm.getIntProperty(id);}catch(RuntimeException e){return Integer.MIN_VALUE;}}
 private long lprop(int id){try{return bm==null?Long.MIN_VALUE:bm.getLongProperty(id);}catch(RuntimeException e){return Long.MIN_VALUE;}}
 Reading read(){
  long t=System.currentTimeMillis(), elapsed=SystemClock.elapsedRealtime();
  Intent i=null;
  try { i=context.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED)); }catch(RuntimeException ignored){}
  int level=get(i,BatteryManager.EXTRA_LEVEL,-1), scale=get(i,BatteryManager.EXTRA_SCALE,-1);
  int status=get(i,BatteryManager.EXTRA_STATUS,-1), plug=get(i,BatteryManager.EXTRA_PLUGGED,-1);
  int temp=get(i,BatteryManager.EXTRA_TEMPERATURE,Integer.MIN_VALUE), voltage=get(i,BatteryManager.EXTRA_VOLTAGE,-1);
  int health=get(i,BatteryManager.EXTRA_HEALTH,-1);
  int cycle=Build.VERSION.SDK_INT>=34?get(i,BatteryManager.EXTRA_CYCLE_COUNT,-1):-1;
  int thermal=-1;
  if(Build.VERSION.SDK_INT>=29&&pm!=null)try{thermal=pm.getCurrentThermalStatus();}catch(RuntimeException ignored){}
  if(elapsed-lastHead>=15000){lastHead=elapsed;head=null;if(Build.VERSION.SDK_INT>=30&&pm!=null)try{head=Reading.headroom(pm.getThermalHeadroom(0));}catch(RuntimeException ignored){}}
  if(elapsed-lastSlow>=30000 || status!=lastStatus){lastSlow=elapsed;remaining=null;if(Build.VERSION.SDK_INT>=28&&bm!=null&&status==BatteryManager.BATTERY_STATUS_CHARGING)try{long v=bm.computeChargeTimeRemaining();if(v>=0)remaining=v;}catch(RuntimeException ignored){}}
  lastStatus=status;
  return new Reading(t,Reading.percentage(level,scale),Reading.temp(temp),Reading.voltage(voltage),Reading.current(prop(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)),Reading.current(prop(BatteryManager.BATTERY_PROPERTY_CURRENT_AVERAGE)),Reading.charge(prop(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)),Reading.energy(lprop(BatteryManager.BATTERY_PROPERTY_ENERGY_COUNTER)),status,plug,health,thermal,cycle>=0?cycle:null,remaining,head,i!=null?i.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY):null);
 }
 private static int get(Intent i,String k,int d){return i==null?d:i.getIntExtra(k,d);}
}
