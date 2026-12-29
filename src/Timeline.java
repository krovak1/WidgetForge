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
        Stats app(String name) { return apps.computeIfAbsent(name, k -> new Stats()); }
    }
    final Day[] days = new Day[7];
    final ZoneId zone;
    final LocalDate first;
    final long start;
    private String active;
    private boolean screen = true, locked;
    private long since;

    Timeline(LocalDate today, ZoneId z) {
        zone = z;
        first = today.minusDays(6);
        start = first.atStartOfDay(z).toInstant().toEpochMilli();
        Arrays.setAll(days, i -> new Day());
    }
    private int index(long ms) {
        return (int)(Instant.ofEpochMilli(ms).atZone(zone).toLocalDate().toEpochDay()-first.toEpochDay());
    }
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
            case 26: case 27: close(t);active=null;break;
        }
    }
}
