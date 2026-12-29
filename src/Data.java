package cz.krovak.widgetforge;
import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.os.*;
import android.health.connect.*;
import android.health.connect.datatypes.*;
import android.health.connect.datatypes.units.Length;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
class Data {
 static final String[] names={"Kroky","Tep","Okysličení","Vzdálenost","Zdraví","Aplikace"};
 static final String[] units={"kroků","tepů/min","% SpO₂","km"};
 static final String[] perm={"STEPS","HEART_RATE","OXYGEN_SATURATION","DISTANCE","HEALTH_DATA_IN_BACKGROUND"};
 static String permission(int i){return "android.permission.health.READ_"+perm[i];}
 static boolean has(Context c,int i){return c.checkSelfPermission(permission(i))==0;}
 static boolean usage(Context c){return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==0;}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("local",0);}
 static long midnight(){return LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();}
 static String time(long t){return t==0?"Bez dat":new java.text.SimpleDateFormat(t<midnight()?"d.M. HH:mm":"HH:mm",Locale.US).format(new Date(t));}
 static String duration(long ms){long m=ms/60000;return m==0?"<1 min":m<60?m+" min":m/60+" h "+m%60+" min";}
 static final ExecutorService queue=Executors.newSingleThreadExecutor();
 static class Result<T> extends CompletableFuture<T> implements OutcomeReceiver<T,HealthConnectException>{
 public void onResult(T r){complete(r);}
 public void onError(HealthConnectException e){completeExceptionally(e);}
 }
 static <T> T total(HealthConnectManager h,TimeRangeFilter range,AggregationType<T> type)throws Exception{
 Result<AggregateRecordsResponse<T>> r=new Result<>();
 h.aggregate(new AggregateRecordsRequest.Builder<T>(range).addAggregationType(type).build(),Runnable::run,r);
 return r.get(1400,TimeUnit.MILLISECONDS).get(type);
 }
 static <T extends android.health.connect.datatypes.Record> List<T> latest(HealthConnectManager h,Class<T> cls,Instant now)throws Exception{
 Result<ReadRecordsResponse<T>> r=new Result<>();
 h.readRecords(new ReadRecordsRequestUsingFilters.Builder<T>(cls).setAscending(false).setPageSize(20).setTimeRangeFilter(new TimeInstantRangeFilter.Builder().setStartTime(now.minusSeconds(604800)).setEndTime(now).build()).build(),Runnable::run,r);
 return r.get(1400,TimeUnit.MILLISECONDS).getRecords();
 }
 static void load(Context c,boolean foreground){
 SharedPreferences.Editor e=prefs(c).edit();
 Instant now=Instant.now();
 TimeRangeFilter today=new TimeInstantRangeFilter.Builder().setStartTime(Instant.ofEpochMilli(midnight())).setEndTime(now).build();
 for(int i=0;i<4;i++){
 if(!has(c,i)){e.remove("v"+i).remove("t"+i);continue;}
 if(!foreground&&!has(c,4))continue;
 try{
 HealthConnectManager h=c.getSystemService(HealthConnectManager.class);
 String v="—";long t=0;
 if(i==0){Long n=total(h,today,StepsRecord.STEPS_COUNT_TOTAL);if(n!=null){v=n.toString();t=now.toEpochMilli();}}
 if(i==3){Length n=total(h,today,DistanceRecord.DISTANCE_TOTAL);if(n!=null){v=String.format(Locale.GERMANY,"%.2f",n.getInMeters()/1000);t=now.toEpochMilli();}}
 if(i==1)for(HeartRateRecord a:latest(h,HeartRateRecord.class,now))for(HeartRateRecord.HeartRateSample s:a.getSamples())if(s.getTime().toEpochMilli()>t&&!s.getTime().isAfter(now)){t=s.getTime().toEpochMilli();v=""+s.getBeatsPerMinute();}
 if(i==2)for(OxygenSaturationRecord a:latest(h,OxygenSaturationRecord.class,now))if(a.getTime().toEpochMilli()>t){t=a.getTime().toEpochMilli();v=""+Math.round(a.getPercentage().getValue());}
 e.putString("v"+i,v).putLong("t"+i,t).remove("err"+i);
 }catch(Exception ex){e.putBoolean("err"+i,true);}
 }
 try{apps(c,e);}catch(Exception ex){e.putInt("count",0);}
 e.apply();
 }
 static void apps(Context c,SharedPreferences.Editor ed){
 ed.putInt("count",0);if(!usage(c))return;
 long start=midnight(),now=System.currentTimeMillis();
 UsageEvents events=c.getSystemService(UsageStatsManager.class).queryEvents(start-86400000,now);
 Map<String,Long> totals=new HashMap<>();
 String active=null;long since=start;boolean screen=true,locked=false;
 UsageEvents.Event ev=new UsageEvents.Event();
 while(events.hasNextEvent()){
 events.getNextEvent(ev);int k=ev.getEventType();String pkg=ev.getPackageName();
 if(k==15)screen=true;if(k==18)locked=false;
 if(k==16)screen=false;if(k==17)locked=true;
 if(k==1||((k==2||k==23)&&Objects.equals(active,pkg))||k==16||k==17||k==26){
 long end=Math.max(start,ev.getTimeStamp());
 if(active!=null&&end>since)totals.merge(active,end-since,Long::sum);
 since=end;active=k==1&&screen&&!locked?pkg:null;
 }}
 if(active!=null&&now>since)totals.merge(active,now-since,Long::sum);
 List<String> keys=new ArrayList<>(totals.keySet());keys.sort((a,b)->Long.compare(totals.get(b),totals.get(a)));
 int n=0;long sum=0;
 for(String key:keys)try{
 android.content.pm.PackageManager pm=c.getPackageManager();
 if(pm.getLaunchIntentForPackage(key)==null)continue;
 String label=pm.getApplicationLabel(pm.getApplicationInfo(key,0)).toString();
 sum+=totals.get(key);
 if(n<15){ed.putString("a"+n,label).putLong("m"+n,totals.get(key));n++;}
 }catch(Exception ignored){}
 ed.putInt("count",n).putLong("sum",sum).putLong("usageTime",now);
 }
}
