package id.dot.pulse;
import java.util.*;
public final class AdbDataTest{
 private static int n;
 private static void ok(boolean b,String name){n++;if(!b)throw new AssertionError(name);}
 private static void near(double a,double b,String name){ok(Math.abs(a-b)<1e-7,name);}
 public static void main(String[] args){
  AdbData.Input a=AdbData.input("usb","USB_PD","1","9000000","2000000");
  near(a.volts,9,"VBUS µV");near(a.amps,2,"IBUS µA");near(a.watts,18,"charger input watt");
  ok(AdbData.input("battery","Battery","1","4200000","1000000")==null,"battery node rejected");
  ok(AdbData.input("usb","USB","0","9000000","2000000")==null,"offline");
  ok(AdbData.input("usb","USB","1","9000000","")==null,"missing I");
  ok(AdbData.input("usb","USB","1","9000000","-2000000")==null,"negative not absolute");
  ok(AdbData.input("usb","USB","1","9000","2000")==null,"wrong units not inferred");
  ok(AdbData.input("usb","USB","1","9000000","0").watts==0,"real zero");
  ok(AdbData.numericUid("u0a123")==10123,"UID app");
  ok(AdbData.numericUid("u999a123")==99910123,"dual profile UID");
  ok(AdbData.numericUid("u0s1000")==1000,"UID system");
  ok(AdbData.numericUid("10123")==10123,"numeric UID");
  ok(AdbData.numericUid("u0i3")==-1,"isolated UID not guessed");
  String d="UID u0a123: 9999\nEstimated power use (mAh):\n  Capacity: 6500\n  UID u0a123: 12.5 (cpu=11)\n  UID u0a234: 3.2\n  UID 10123: 99\n  UID u999a123: 1.5\n  UID u0i3: 0.02\n  UID u0a555: -1.5\n  UID u0a556: NaN\nEstimated power use (mAh):\n  UID u0a888: 44";
  List<AdbData.Usage> rows=AdbData.parse(d,"package:com.test.alpha uid:10123\npackage:com.test.shared uid:10123\npackage:com.test.beta uid:10234");
  ok(rows.size()==4,"only valid UID rows first section, canonical dedup");
  near(rows.get(0).mah,12.5,"mAh not raw power");
  ok(rows.get(0).packages.contains("com.test.alpha")&&rows.get(0).packages.contains("com.test.shared"),"shared UID grouped");
  ok(rows.get(2).packages.isEmpty(),"unmapped profile stays unknown");
  ok(AdbData.parse("Permission Denial\nUID u0a123: 9","").isEmpty(),"no section");
  ok(AdbData.parse("Estimated power use (mAh):\nUID 1234: 1.2e-3","").size()==1,"scientific notation");
  System.out.println("PASS: "+n+" ADB input/UID parser checks");
 }
}
