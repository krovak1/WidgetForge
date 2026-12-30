package cz.krovak.widgetforge;

import java.time.*;
import java.util.*;

final class Timeline {
    static final class Stats {
        long total, longest;
        int visits;
        final long[] hours = new long[24];
    }
    static final class Day {
        final Map<String,Stats> apps = new HashMap<>();
        int unlocks;
        long display; final long[] displayHours=new long[24];
        Stats app(String name) { return apps.computeIfAbsent(name, k -> new Stats()); }
    }
    final Day[] days = new Day[7];
    final ZoneId zone;
    final LocalDate first;
    final long start;
    private String active;
    private boolean screen = true, locked;
    private long since, displayStart=-1;

    Timeline(LocalDate today, ZoneId z) {
        zone = z;
        first = today.minusDays(6);
        start = first.atStartOfDay(z).toInstant().toEpochMilli();
        Arrays.setAll(days, i -> new Day());
    }
    private int index(long ms) {
        return (int)(Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toEpochDay()-first.toEpochDay());
    }
    private void displayUntil(long end) {
        if(displayStart<0)return;
        long pos=Math.max(displayStart,start);
        while(pos<end){
            int i=index(pos);
            if(i<0||i>6)break;
            long stop=Math.min(end,first.plusDays(i+1).atStartOfDay(zone).toInstant().toEpochMilli());
            days[i].display+=stop-pos;
            while(pos<stop){
                ZonedDateTime z=Instant.ofEpochMilli(pos).atZone(zone);
                long next=Math.min(stop,z.truncatedTo(java.time.temporal.ChronoUnit.HOURS).plusHours(1).toInstant().toEpochMilli());
                if(next<=pos)next=stop;
                days[i].displayHours[z.getHour()]+=next-pos;
                pos=next;
            }
        }
        displayStart=-1;
    }
    void finish(long end){displayUntil(end);close(end);}
    void close(long end) {
        long pos = Math.max(start,since);
        while(active != null && pos < end && screen && !locked) {
            int i = index(pos);
            if(i<0 || i>=7) break;
            Stats stats = days[i].app(active);
            long stop = Math.min(end, first.plusDays(i+1).atStartOfDay(zone).toInstant().toEpochMilli());
            stats.total += stop-pos;
            stats.longest = Math.max(stats.longest,stop-pos);
            while(pos<stop) {
                ZonedDateTime t = Instant.ofEpochMilli(pos).atZone(zone);
                long next = Math.min(stop,t.withMinute(0).withSecond(0).withNano(0).plusHours(1).toInstant().toEpochMilli());
                if(next<=pos) next=stop;
                stats.hours[t.getHour()] += next-pos;
                pos=next;
            }
        }
        since=end;
    }
    void event(int kind,String pkg,long t) {
        // Keep counting between apps, including the launcher and system UI.
        if(kind==16||kind==17||kind==26||kind==27)displayUntil(t);
        if(displayStart<0 && ((kind==1&&screen&&!locked)||(kind==15&&!locked)||(kind==18&&screen)))displayStart=t;
        switch(kind) {
            case 1:
                if(Objects.equals(active,pkg)) return;
                close(t);
                active=pkg;
                int day=index(t);
                if(pkg!=null && day>=0 && day<7 && screen && !locked) days[day].app(pkg).visits++;
                break;
            case 2: case 23:
                if(Objects.equals(active,pkg)) { close(t); active=null; }
                break;
            case 15: if(!screen){close(t);screen=true;} break;
            case 16: close(t);screen=false;break;
            case 17: close(t);locked=true;break;
            case 18:
                close(t);
                int i=index(t);
                if(i>=0 && i<7) days[i].unlocks++;
                locked=false;
                break;
            case 26: case 27: close(t);active=null;screen=false;locked=true;break;
        }
    }
}
