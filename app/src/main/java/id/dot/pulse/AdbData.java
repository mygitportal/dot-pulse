package id.dot.pulse;
import java.util.*;
import java.util.regex.*;

final class AdbData {
 static final String DESCRIPTOR="id.dot.pulse.READ_ONLY_MONITOR";
 static final int INPUT=1,USAGE=2,DESTROY=16777115;
 static class Input {
  final String source;final Double volts,amps,watts;
  Input(String s,Double v,Double a){source=s;volts=v;amps=a;watts=v==null||a==null?null:v*a;}
 }
 // Standard Linux power_supply units. No estimate from maximum/limit properties.
 static Input input(String name,String type,String online,String uv,String ua){
  if(!"1".equals(online)||type==null||!type.matches("(?i)(USB.*|Wireless|Mains)"))return null;
  try{long v=Long.parseLong(uv),i=Long.parseLong(ua);if(v<3000000||v>60000000||i<0||i>30000000)return null;return new Input(name,v/1e6,i/1e6);}catch(Exception e){return null;}
 }
 static class Usage {
  final String uid;final String packages;final double mah;
  Usage(String u,String p,double m){uid=u;packages=p;mah=m;}
 }
 private static final Pattern UID=Pattern.compile("^\\s*UID\\s+(\\S+?)\\s*:\\s*([0-9]+(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)(?=\\s|$|\\()",Pattern.CASE_INSENSITIVE);
 private static final Pattern PKG=Pattern.compile("^package:([A-Za-z0-9_.]+)\\s+uid:(\\d+)\\s*$");
 private static int indent(String s){int i=0;while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;return i;}
 static int numericUid(String u){
  try{if(u.matches("\\d+"))return Integer.parseInt(u);Matcher m=Pattern.compile("u(\\d+)([as])(\\d+)").matcher(u);if(!m.matches())return -1;long user=Long.parseLong(m.group(1)),a=Long.parseLong(m.group(3));if(a<0||a>=100000)return -1;long v=user*100000+(m.group(2).equals("a")?10000:0)+a;return v<=Integer.MAX_VALUE?(int)v:-1;}catch(Exception e){return -1;}
 }
 static List<Usage> parse(String dump,String pkgDump){
  Map<Integer,TreeSet<String>> packages=new HashMap<>();for(String l:pkgDump.split("\\r?\\n")){Matcher m=PKG.matcher(l.trim());if(m.matches())try{packages.computeIfAbsent(Integer.parseInt(m.group(2)),k->new TreeSet<>()).add(m.group(1));}catch(NumberFormatException ignored){}}
  boolean section=false;int headerIndent=0;Map<String,Usage> usages=new LinkedHashMap<>();
  for(String l:dump.split("\\r?\\n")){
   if(l.contains("Estimated power use (mAh):")){if(section)break;section=true;headerIndent=indent(l);continue;}
   if(!section)continue;Matcher m=UID.matcher(l);if(!m.find()){if(!l.trim().isEmpty()&&indent(l)<=headerIndent)break;continue;}
   String uid=m.group(1);if(!uid.matches("[A-Za-z0-9]+"))continue;
   double mah;try{mah=Double.parseDouble(m.group(2));}catch(NumberFormatException e){continue;}
   if(!Double.isFinite(mah)||mah<0||mah>10000000)continue;
   Set<String> names=packages.get(numericUid(uid));String p=names==null?"":String.join(", ",names);
   if(p.length()>220)p=p.substring(0,217)+"...";
   int numeric=numericUid(uid);String key=numeric>=0?Integer.toString(numeric):uid;usages.putIfAbsent(key,new Usage(uid,p,mah));
  }
  List<Usage> out=new ArrayList<>(usages.values());out.sort((a,b)->Double.compare(b.mah,a.mah));return out;
 }
 static String parseInputPacket(String raw){
  if(raw.startsWith("UNAVAILABLE\t"))return "UNAVAILABLE\t"+safe(raw.substring(12),320);
  String[] p=raw.split("\\t",-1);
  if(p.length!=6||!p[0].equals("RAW")||!p[1].matches("[A-Za-z0-9_.-]{1,60}"))return "UNAVAILABLE\tFormat input tidak valid";
  AdbData.Input a=AdbData.input(p[1],p[2],p[3],p[4],p[5]);
  return a==null?"UNAVAILABLE\tTidak ada pasangan sensor input valid":"OK\t"+a.source+"\t"+a.volts+"\t"+a.amps+"\t"+a.watts;
 }
 static String parseUsagePacket(String raw){
  if(raw.startsWith("UNAVAILABLE\t"))return "UNAVAILABLE\t"+safe(raw.substring(12),320);
  int cut=raw.indexOf("\n---PACKAGES---\n");if(cut<0)return "UNAVAILABLE\tFormat statistik tidak valid";
  List<AdbData.Usage> rows=AdbData.parse(raw.substring(0,cut),raw.substring(cut+16));
  if(rows.isEmpty())return "UNAVAILABLE\tStatistik UID belum tersedia atau format OEM berbeda";
  double total=0;for(AdbData.Usage u:rows)total+=u.mah;
  StringBuilder out=new StringBuilder("OK\t").append(rows.size()).append('\t').append(total);
  for(int j=0;j<Math.min(80,rows.size());j++){AdbData.Usage u=rows.get(j);out.append('\n').append(u.uid).append('\t').append(u.packages).append('\t').append(u.mah);}
  return out.toString();
 }
 private static String safe(String s,int max){s=s.replaceAll("[\\r\\n\\t]"," ");return s.length()>max?s.substring(0,max):s;}
}
