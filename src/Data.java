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
import android.health.connect.datatypes.units.*;
class Data {
 static final String[] names={"Kroky","Tep","Okysličení","Vzdálenost","Zdraví","Aplikace","Spánek","Trénink","Aktivní energie","Celkový výdej","Patra","Stoupání","Klidový tep","Variabilita tepu","Dýchání","VO₂ max","Krevní tlak","Glykémie","Teplota","Hmotnost","Výška","Tělesný tuk","Beztuková hmota","Voda v těle","Kostní hmota","Pitný režim","Příjem energie","Bílkoviny","Sacharidy","Tuky","Vláknina","Cukry","Průměrný tep","Nejnižší tep","Nejvyšší tep"};
 static final String[] units={"kroků","tepů/min","% SpO₂","km","","","min","min","kcal","kcal","pater","m","tepů/min","ms","dechů/min","ml/kg/min","mmHg","mmol/l","°C","kg","cm","%","kg","kg","kg","l","kcal","g","g","g","g","g","tepů/min","tepů/min","tepů/min"};
 static final String[] perm={"STEPS","HEART_RATE","OXYGEN_SATURATION","DISTANCE","","","SLEEP","EXERCISE","ACTIVE_CALORIES_BURNED","TOTAL_CALORIES_BURNED","FLOORS_CLIMBED","ELEVATION_GAINED","RESTING_HEART_RATE","HEART_RATE_VARIABILITY","RESPIRATORY_RATE","VO2_MAX","BLOOD_PRESSURE","BLOOD_GLUCOSE","BODY_TEMPERATURE","WEIGHT","HEIGHT","BODY_FAT","LEAN_BODY_MASS","BODY_WATER_MASS","BONE_MASS","HYDRATION","NUTRITION","NUTRITION","NUTRITION","NUTRITION","NUTRITION","NUTRITION","HEART_RATE","HEART_RATE","HEART_RATE"};
 static final int BG=4;
 static boolean daily(int i){switch(i){case 0:case 3:case 6:case 7:case 8:case 9:case 10:case 11:case 25:case 26:case 27:case 28:case 29:case 30:case 31:case 32:case 33:case 34:return true;default:return false;}}
 static String permission(int i){return "android.permission.health.READ_"+(i==BG?"HEALTH_DATA_IN_BACKGROUND":perm[i]);}
 static boolean has(Context c,int i){return c.checkSelfPermission(permission(i))==0;}
 static boolean usage(Context c){return c.getSystemService(AppOpsManager.class).unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,android.os.Process.myUid(),c.getPackageName())==0;}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("local",0);}
 static long midnight(){return LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();}
 static String time(long t){return t==0?"Bez dat":new java.text.SimpleDateFormat(t<midnight()?"d.M. HH:mm":"HH:mm",Locale.US).format(new Date(t));}
 static String duration(long ms){if(ms<=0)return "0 min";long m=ms/60000;return m==0?"<1 min":m<60?m+" min":m/60+" h "+m%60+" min";}
 static final ExecutorService queue=Executors.newSingleThreadExecutor();
 static class Result<T> extends CompletableFuture<T> implements OutcomeReceiver<T,HealthConnectException>{
 public void onResult(T r){complete(r);}
 public void onError(HealthConnectException e){completeExceptionally(e);}
 }
 static void read(HealthConnectManager h,int i,Series week)throws Exception{
 switch(i){
 case 0: grouped(h,week,StepsRecord.STEPS_COUNT_TOTAL); break;
 case 1: pulse(h,week); break;
 case 2: samples(h,week,OxygenSaturationRecord.class,a->a.getPercentage().getValue()); break;
 case 3: grouped(h,week,DistanceRecord.DISTANCE_TOTAL); break;
 case 6: grouped(h,week,SleepSessionRecord.SLEEP_DURATION_TOTAL); break;
 case 7: grouped(h,week,ExerciseSessionRecord.EXERCISE_DURATION_TOTAL); break;
 case 8: grouped(h,week,ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL); break;
 case 9: grouped(h,week,TotalCaloriesBurnedRecord.ENERGY_TOTAL); break;
 case 10: grouped(h,week,FloorsClimbedRecord.FLOORS_CLIMBED_TOTAL); break;
 case 11: grouped(h,week,ElevationGainedRecord.ELEVATION_GAINED_TOTAL); break;
 case 12: samples(h,week,RestingHeartRateRecord.class,a->a.getBeatsPerMinute()); break;
 case 13: samples(h,week,HeartRateVariabilityRmssdRecord.class,a->a.getHeartRateVariabilityMillis()); break;
 case 14: samples(h,week,RespiratoryRateRecord.class,a->a.getRate()); break;
 case 15: samples(h,week,Vo2MaxRecord.class,a->a.getVo2MillilitersPerMinuteKilogram()); break;
 case 16: samples(h,week,BloodPressureRecord.class,a->a.getSystolic().getInMillimetersOfMercury()); break;
 case 17: samples(h,week,BloodGlucoseRecord.class,a->a.getLevel().getInMillimolesPerLiter()); break;
 case 18: samples(h,week,BodyTemperatureRecord.class,a->a.getTemperature().getInCelsius()); break;
 case 19: samples(h,week,WeightRecord.class,a->a.getWeight().getInGrams()/1000); break;
 case 20: samples(h,week,HeightRecord.class,a->a.getHeight().getInMeters()*100); break;
 case 21: samples(h,week,BodyFatRecord.class,a->a.getPercentage().getValue()); break;
 case 22: samples(h,week,LeanBodyMassRecord.class,a->a.getMass().getInGrams()/1000); break;
 case 23: samples(h,week,BodyWaterMassRecord.class,a->a.getBodyWaterMass().getInGrams()/1000); break;
 case 24: samples(h,week,BoneMassRecord.class,a->a.getMass().getInGrams()/1000); break;
 case 25: grouped(h,week,HydrationRecord.VOLUME_TOTAL); break;
 case 26: grouped(h,week,NutritionRecord.ENERGY_TOTAL); break;
 case 27: grouped(h,week,NutritionRecord.PROTEIN_TOTAL); break;
 case 28: grouped(h,week,NutritionRecord.TOTAL_CARBOHYDRATE_TOTAL); break;
 case 29: grouped(h,week,NutritionRecord.TOTAL_FAT_TOTAL); break;
 case 30: grouped(h,week,NutritionRecord.DIETARY_FIBER_TOTAL); break;
 case 31: grouped(h,week,NutritionRecord.SUGAR_TOTAL); break;
 case 32: grouped(h,week,HeartRateRecord.BPM_AVG); break;
 case 33: grouped(h,week,HeartRateRecord.BPM_MIN); break;
 case 34: grouped(h,week,HeartRateRecord.BPM_MAX); break;
 }}
 static final class Series {
    final int id;
    final LocalDate today=LocalDate.now();
    final long now=System.currentTimeMillis();
    final double[] values=new double[7];
    final String[] labels=new String[7], origins=new String[7];
    final long[] times=new long[7];
    Series(int i){id=i;Arrays.fill(labels,"—");Arrays.fill(origins,"");}
    void point(LocalDate date,long stamp,double v,String origin,String extra){
        int j=(int)(date.toEpochDay()-today.toEpochDay()+6);
        if(j<0||j>6||stamp<times[j]||stamp>now)return;
        values[j]=v;
        times[j]=stamp;
        origins[j]=origin;
        java.text.DecimalFormat fmt=new java.text.DecimalFormat("0.##",java.text.DecimalFormatSymbols.getInstance(Locale.GERMANY));
        labels[j]=fmt.format(v)+extra;
    }
    void sample(Instant t,double v,android.health.connect.datatypes.Record r){
        String extra="";
        if(r instanceof BloodPressureRecord)extra="/"+Math.round(((BloodPressureRecord)r).getDiastolic().getInMillimetersOfMercury());
        point(t.atZone(ZoneId.systemDefault()).toLocalDate(),t.toEpochMilli(),v,r.getMetadata().getDataOrigin().getPackageName(),extra);
    }
    int last(){int j=6;if(!daily(id))while(j>0&&times[j]==0)j--;return j;}
 }
 static volatile Series[] history=new Series[names.length];
 static <T> void grouped(HealthConnectManager h,Series s,AggregationType<T> type)throws Exception{
    LocalTimeRangeFilter range=new LocalTimeRangeFilter.Builder().setStartTime(s.today.minusDays(6).atStartOfDay())
        .setEndTime(LocalDateTime.ofInstant(Instant.ofEpochMilli(s.now),ZoneId.systemDefault())).build();
    Result<List<AggregateRecordsGroupedByPeriodResponse<T>>> result=new Result<>();
    h.aggregateGroupByPeriod(new AggregateRecordsRequest.Builder<T>(range).addAggregationType(type).build(),Period.ofDays(1),Runnable::run,result);
    for(AggregateRecordsGroupedByPeriodResponse<T> day:result.get(2500,TimeUnit.MILLISECONDS)){
        Object value=day.get(type);
        if(value==null)continue;
        double v;
        if(value instanceof Energy)v=((Energy)value).getInCalories()/1000;
        else if(value instanceof Volume)v=((Volume)value).getInLiters();
        else if(value instanceof Mass)v=((Mass)value).getInGrams();
        else if(value instanceof Length)v=((Length)value).getInMeters()/(s.id==3?1000:1);
        else v=((Number)value).doubleValue()/((s.id==6||s.id==7)?60000:1);
        StringJoiner origin=new StringJoiner(", ");
        Set<DataOrigin> sources=day.getDataOrigins(type);
        if(sources!=null)for(DataOrigin source:sources)origin.add(source.getPackageName());
        s.point(day.getStartTime().toLocalDate(),s.now,v,origin.toString(),"");
    }
 }
 static <T extends android.health.connect.datatypes.Record> List<T> page(HealthConnectManager h,Class<T> cls,Series s,Instant end)throws Exception{
    Result<ReadRecordsResponse<T>> r=new Result<>();
    TimeRangeFilter range=new TimeInstantRangeFilter.Builder().setStartTime(s.today.minusDays(6).atStartOfDay(ZoneId.systemDefault()).toInstant())
        .setEndTime(end).build();
    h.readRecords(new ReadRecordsRequestUsingFilters.Builder<T>(cls).setAscending(false).setPageSize(500).setTimeRangeFilter(range).build(),Runnable::run,r);
    return r.get(2500,TimeUnit.MILLISECONDS).getRecords();
 }
 static <T extends InstantRecord> void samples(HealthConnectManager h,Series s,Class<T> cls,java.util.function.ToDoubleFunction<T> extract)throws Exception{
    Instant end=Instant.ofEpochMilli(s.now);
    for(int pass=0;pass<7;pass++){
        List<T> rows=page(h,cls,s,end);
        for(T a:rows)s.sample(a.getTime(),extract.applyAsDouble(a),a);
        if(rows.size()<500)break;
        Instant next=beforeDay(s,rows.get(rows.size()-1).getTime());
        if(next==null||!next.isBefore(end))break;
        end=next;
    }
 }
 static Instant beforeDay(Series s,Instant last){
    ZoneId z=ZoneId.systemDefault();
    LocalDate day=last.atZone(z).toLocalDate();
    return day.isAfter(s.today.minusDays(6))?day.atStartOfDay(z).toInstant():null;
 }
 static void pulse(HealthConnectManager h,Series s)throws Exception{
    Instant end=Instant.ofEpochMilli(s.now);
    for(int pass=0;pass<7;pass++){
        List<HeartRateRecord> rows=page(h,HeartRateRecord.class,s,end);
        for(HeartRateRecord a:rows)
            for(HeartRateRecord.HeartRateSample p:a.getSamples())s.sample(p.getTime(),p.getBeatsPerMinute(),a);
        if(rows.size()<500)break;
        Instant next=beforeDay(s,rows.get(rows.size()-1).getStartTime());
        if(next==null||!next.isBefore(end))break;
        end=next;
    }
 }
 static void load(Context c,boolean foreground){
    SharedPreferences d=prefs(c);
    SharedPreferences.Editor e=d.edit();
    try{Usage.read(c,e,foreground);e.remove("usageError");}
    catch(Exception ex){Usage.week=null;e.putBoolean("usageError",true).putInt("count",0);}
    e.apply();
    e=d.edit();
    Series[] next=history.clone();
    Set<Integer> needed=new HashSet<>();
    if(!foreground)for(int id:Tiles.ids(c)){
        for(int metric:Tiles.metrics(c,id))if(metric<35)needed.add(metric);
    }
    long until=SystemClock.elapsedRealtime()+(foreground?25000:45000);
    for(int i=0;i<names.length;i++){
        if(i==4||i==5)continue;
        if(!has(c,i)){e.remove("v"+i).remove("t"+i).remove("err"+i);next[i]=null;continue;}
        if(!foreground&&(!needed.contains(i)||!has(c,BG)))continue;
        if(SystemClock.elapsedRealtime()>until){e.putBoolean("err"+i,true);continue;}
        try{
            Series s=new Series(i);
            read(c.getSystemService(HealthConnectManager.class),i,s);
            next[i]=s;
            if(i==0||i==6||i==32){
                for(int j=0;j<7;j++)e.putFloat("bar"+i+"_"+j,(float)s.values[j]);
                e.putLong("barsDay"+i,midnight());
            }
            e.putString("v"+i,s.labels[s.last()]).putLong("t"+i,s.times[s.last()]).remove("err"+i);
        }catch(Exception ex){e.putBoolean("err"+i,true);}
    }
    history=next;
    e.apply();
 }
}
