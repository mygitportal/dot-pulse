package id.dot.pulse;
public final class AdbProtocolTest{
 private static int n;
 private static void ok(boolean b,String name){n++;if(!b)throw new AssertionError(name);}
 public static void main(String[] x){
  String valid=AdbData.parseInputPacket("RAW\tusb\tUSB_PD\t1\t9000000\t2000000");
  ok(valid.equals("OK\tusb\t9.0\t2.0\t18.0"),"raw to V/A/W");
  ok(AdbData.parseInputPacket("RAW\tbattery\tBattery\t1\t4200000\t1000000").startsWith("UNAVAILABLE"),"no battery fallback");
  ok(AdbData.parseInputPacket("RAW\tusb\tUSB\t1\t9000000\t-2000000").startsWith("UNAVAILABLE"),"no sign flipping");
  ok(AdbData.parseInputPacket("RAW\t../abc\tUSB\t1\t5000000\t1000000").startsWith("UNAVAILABLE"),"invalid source");
  ok(AdbData.parseInputPacket("UNAVAILABLE\tblocked").equals("UNAVAILABLE\tblocked"),"pass unavailable");
  String usage=AdbData.parseUsagePacket("Estimated power use (mAh):\n UID u0a12: 3.5\n UID u0a13: 1.5\n---PACKAGES---\npackage:com.a uid:10012\npackage:com.b uid:10013");
  ok(usage.equals("OK\t2\t5.0\nu0a12\tcom.a\t3.5\nu0a13\tcom.b\t1.5"),"complete packet decoded");
  ok(AdbData.parseUsagePacket("Permission denial").startsWith("UNAVAILABLE"),"malformed packet");
  ok(AdbData.parseUsagePacket("Estimated power use (mAh):\n---PACKAGES---\n").startsWith("UNAVAILABLE"),"no UID");
  System.out.println("PASS: "+n+" direct ADB packet checks");
 }
}
