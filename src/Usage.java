package cz.krovak.widgetforge;

import android.app.usage.*;
import android.content.*;
import android.content.pm.*;
import java.time.*;
import java.util.*;
import static cz.krovak.widgetforge.Data.*;

class Usage {
    static class App {
        String key,label,category;
        Timeline.Stats stats;
        App(String pkg,String name,String group,Timeline.Stats s) {
            key=pkg;label=name;category=group;stats=s;
        }
    }
    static class Day {
        List<App> apps=new ArrayList<>();
        long total;
        long[] hours=new long[24];
        int visits,unlocks;
        Map<String,Long> groups=new HashMap<>();
    }
    static volatile Day[] week;
    static final String[] groups={"Hry","Hudba","Video","Fotky","Sociální sítě","Zprávy","Mapy","Produktivita","Přístupnost"};
    static void read(Context c,SharedPreferences.Editor ed,boolean full){
        ed.putInt("count",0);
        for(int i=0;i<15;i++) ed.remove("pkg"+i).remove("a"+i).remove("m"+i);
        if(!usage(c)){week=null;ed.remove("sum").remove("usageTime");return;}
        long now=System.currentTimeMillis();
        Timeline line=new Timeline(LocalDate.now(),ZoneId.systemDefault());
        UsageEvents events=c.getSystemService(UsageStatsManager.class).queryEvents((full?line.start:midnight())-86400000L,now);
        if(events==null){week=null;return;}
        UsageEvents.Event ev=new UsageEvents.Event();
        while(events.hasNextEvent()){
            events.getNextEvent(ev);
            line.event(ev.getEventType(),ev.getPackageName(),ev.getTimeStamp());
        }
        line.finish(now);
        PackageManager pm=c.getPackageManager();
        Map<String,ApplicationInfo> installed=new HashMap<>();
        for(ResolveInfo ri:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
            ApplicationInfo a=ri.activityInfo.applicationInfo;
            installed.put(a.packageName,a);
        }
        Day[] days=new Day[7];
        for(int i=full?0:6;i<7;i++){
            Day day=days[i]=new Day();
            day.unlocks=line.days[i].unlocks;
            for(Map.Entry<String,Timeline.Stats> entry:line.days[i].apps.entrySet()){
                Timeline.Stats s=entry.getValue();
                ApplicationInfo a=installed.get(entry.getKey());
                if(a==null || s.total<=0)continue;
                String category=a.category>=0 && a.category<groups.length?groups[a.category]:"Ostatní";
                day.apps.add(new App(a.packageName,pm.getApplicationLabel(a).toString(),category,s));
                day.groups.merge(category,s.total,Long::sum);
                day.total+=s.total;
                day.visits+=s.visits;
                for(int j=0;j<24;j++)day.hours[j]+=s.hours[j];
            }
            day.apps.sort((a,b)->Long.compare(b.stats.total,a.stats.total));
        }
        Day today=days[6];
        int n=Math.min(15,today.apps.size());
        for(int i=0;i<n;i++){
            App a=today.apps.get(i);
            ed.putString("pkg"+i,a.key).putString("a"+i,a.label).putLong("m"+i,a.stats.total);
        }
        for(int j=0;j<24;j++)ed.putLong("displayHour"+j,line.days[6].displayHours[j]);
        ed.putLong("display",line.days[6].display).putInt("count",n).putLong("sum",today.total).putLong("usageTime",now);
        ed.putInt("visits",today.visits).putInt("unlocks",today.unlocks).putInt("apps",today.apps.size());
        long max=0;for(App a:today.apps)max=Math.max(max,a.stats.longest);
        ed.putLong("longest",max);
        for(int j=0;j<24;j++)ed.putLong("hour"+j,today.hours[j]);
        if(full)week=days;
    }
}
