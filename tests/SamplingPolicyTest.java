package id.dot.pulse;
public final class SamplingPolicyTest{
 private static int n;
 private static void ok(boolean b,String s){n++;if(!b)throw new AssertionError(s);}
 public static void main(String[] x){
  ok(!SamplingPolicy.active(false,false),"idle stops");
  ok(SamplingPolicy.active(true,false),"foreground reads");
  ok(SamplingPolicy.active(false,true),"background session reads");
  ok(SamplingPolicy.active(true,true),"session + activity");
  ok(SamplingPolicy.sample(2000,true,true)==2000,"single visible stream");
  ok(SamplingPolicy.sample(2000,false,true)==5000,"background session cadence");
  ok(SamplingPolicy.sample(1000,true,false)==1000,"user interval");
  ok(SamplingPolicy.sanitize(99)==2000,"bad interval fallback");
  ok(SamplingPolicy.log(true)==5000,"recording writes");
  ok(SamplingPolicy.log(false)==15000,"ordinary history writes");
  ok(SamplingPolicy.due(1,-1,5000),"immediate first write");
  ok(!SamplingPolicy.due(4999,0,5000),"no premature duplicate");
  ok(SamplingPolicy.due(5000,0,5000),"due at interval");
  ok(SamplingPolicy.due(0,5000,5000),"clock reset recovery");
  ok(!SamplingPolicy.stale(9000,0,2000),"fresh");
  ok(SamplingPolicy.stale(16000,0,2000),"stale when missing");
  ok(SamplingPolicy.stale(0,-1,5000),"missing");
  System.out.println("PASS: "+n+" session scheduling, cadence and freshness checks");
 }
}
