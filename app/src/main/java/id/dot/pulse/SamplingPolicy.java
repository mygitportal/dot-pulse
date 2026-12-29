package id.dot.pulse;
/** Pure scheduling policy, independently JVM-testable. */
final class SamplingPolicy {
 static final long SESSION_MS=5000,IDLE_LOG_MS=15000;
 static int sanitize(int ms){return ms==1000||ms==2000||ms==5000?ms:2000;}
 static boolean active(boolean visible,boolean session){return visible||session;}
 static long sample(long interval,boolean visible,boolean session){return visible?Math.min(sanitize((int)interval),SESSION_MS):SESSION_MS;}
 static long log(boolean session){return session?SESSION_MS:IDLE_LOG_MS;}
 static boolean due(long now,long last,long interval){return last<0||now<last||now-last>=interval;}
 static boolean stale(long now,long sample,long expected){return sample<0||now<sample||now-sample>Math.max(12000,expected*3);}
}
