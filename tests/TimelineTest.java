package cz.krovak.widgetforge;
import java.time.*;
import java.util.Arrays;

public class TimelineTest {
    static final ZoneId z=ZoneId.of("Europe/Prague");
    public static void main(String[] args) {
        LocalDate d=LocalDate.of(2026,12,29);
        Timeline line=new Timeline(d,z);
        long zero=d.atStartOfDay(z).toInstant().toEpochMilli(), minute=60000;
        line.event(1,"A",zero-10*minute);
        line.event(1,"B",zero+5*minute);
        line.event(2,"A",zero+6*minute);
        line.event(16,null,zero+8*minute);
        line.event(17,null,zero+9*minute);
        line.event(15,null,zero+58*minute);
        line.event(18,null,zero+59*minute);
        line.finish(zero+61*minute);
        assert line.days[6].display==10*minute;
        assert line.days[6].displayHours[0]==9*minute;
        assert line.days[6].displayHours[1]==minute;
        assert line.days[5].display==10*minute;
        Timeline screen=new Timeline(d,z);
        screen.event(18,null,zero);
        screen.event(1,"A",zero+minute);
        screen.event(2,"A",zero+3*minute);
        screen.event(17,null,zero+5*minute);
        screen.finish(zero+10*minute);
        assert screen.days[6].display==5*minute;
        assert screen.days[6].app("A").total==2*minute;
        assert line.days[5].app("A").total==10*minute;
        assert line.days[6].app("A").total==5*minute;
        assert line.days[6].unlocks==1;
        Timeline.Stats b=line.days[6].app("B");
        assert b.total==5*minute && b.longest==3*minute;
        assert b.hours[0]==4*minute && b.hours[1]==minute && b.visits==1;
        for(LocalDate date:new LocalDate[]{LocalDate.of(2026,3,29),LocalDate.of(2026,10,25)}){
            Timeline t=new Timeline(date,z);
            long start=date.atStartOfDay(z).toInstant().toEpochMilli();
            long end=date.plusDays(1).atStartOfDay(z).toInstant().toEpochMilli();
            t.event(1,"C",start); t.close(end);
            assert Arrays.stream(t.days[6].app("C").hours).sum()==end-start;
            assert end-start==(date.getMonthValue()==3?23:25)*3600000L;
        }
        System.out.println("Timeline OK");
    }
}
