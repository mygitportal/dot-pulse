package id.dot.pulse;
public final class ReadingTest {
 private static int count;
 private static void check(boolean b,String name){count++;if(!b)throw new AssertionError(name);}
 private static void near(Double a,double b,String n){check(a!=null&&Math.abs(a-b)<1e-9,n);}
 public static void main(String[] args){
  near(Reading.percentage(75,100),75,"level");near(Reading.percentage(1,3),100.0/3,"non100 scale");
  near(Reading.percentage(0,100),0,"zero SOC");near(Reading.percentage(100,100),100,"full SOC");
  check(Reading.percentage(-1,100)==null,"missing SOC");check(Reading.percentage(101,100)==null,"bad SOC");check(Reading.percentage(50,0)==null,"zero scale");
  near(Reading.temp(423),42.3,"tenths Celsius");near(Reading.temp(-40),-4,"negative Celsius");near(Reading.temp(0),0,"zero Celsius");check(Reading.temp(Integer.MIN_VALUE)==null,"missing temp");check(Reading.temp(1501)==null,"implausible temp");
  near(Reading.voltage(4321),4.321,"mV");check(Reading.voltage(-1)==null,"missing voltage");check(Reading.voltage(0)==null,"invalid zero voltage");
  near(Reading.current(1250000),1250,"positive current");near(Reading.current(-330000),-330,"negative current");near(Reading.current(0),0,"zero real current");check(Reading.current(Integer.MIN_VALUE)==null,"unsupported current");
  near(Reading.charge(4123456),4123.456,"uAh->mAh");near(Reading.charge(0),0,"empty charge");check(Reading.charge(Integer.MIN_VALUE)==null,"unsupported charge");
  near(Reading.energy(19100000000L),19.1,"nWh->Wh");check(Reading.energy(Long.MIN_VALUE)==null,"unsupported energy");
  near(Reading.headroom(0f),0,"headroom zero");near(Reading.headroom(1.5f),1.5,"headroom > 1");check(Reading.headroom(Float.NaN)==null,"unsupported headroom");check(Reading.headroom(Float.POSITIVE_INFINITY)==null,"infinite headroom");
  Reading r=new Reading(0,50.0,38.0,4.2,-1000.0,null,null,null,3,0,2,0,null,null,null,null);
  near(r.watts,-4.2,"discharge net power");
  Reading r2=new Reading(0,50.0,38.0,4.2,2000.0,null,null,null,2,1,2,0,null,null,null,null);
  near(r2.watts,8.4,"charge power");
  Reading r3=new Reading(0,null,null,null,2000.0,null,null,null,2,1,2,0,null,null,null,null);
  check(r3.watts==null,"missing voltage -> missing power");
  check(Reading.signed(null,1," W").equals("—"),"missing display");check(Reading.signed(-3.1,1," W").equals("-3.1 W"),"negative sign");check(Reading.signed(2.0,1," W").equals("+2.0 W"),"positive sign");
  check(Reading.duration(null).equals("—"),"unsupported ETA");check(Reading.duration(-1L).equals("—"),"negative ETA");check(Reading.duration(3660000L).equals("1j 01m"),"ETA");
  check(Reading.health(2).equals("Baik (OS)"),"health not percentage");check(Reading.thermal(3).startsWith("SEVERE"),"throttling mapping");check(Reading.thermal(-1).equals("Tidak tersedia"),"unknown thermal");
  check(Reading.plugged(0).equals("Baterai"),"unplugged");check(Reading.plugged(2).equals("USB"),"usb");check(Reading.status(5).equals("Penuh"),"full");
  System.out.println("PASS: "+count+" numerical, unsupported-value and presentation checks");
 }
}
