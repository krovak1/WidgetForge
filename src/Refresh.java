package cz.krovak.widgetforge;
import android.app.job.*;
import android.content.*;
import java.util.*;

public class Refresh extends JobService {
    static final int PERIODIC=71, REQUEST=72;
    static void schedule(Context c){
        JobScheduler jobs=c.getSystemService(JobScheduler.class);
        if(jobs.getPendingJob(PERIODIC)==null)
            jobs.schedule(new JobInfo.Builder(PERIODIC,new ComponentName(c,Refresh.class))
                .setPersisted(true).setPeriodic(900000).build());
    }
    static void now(Context c){
        JobScheduler jobs=c.getSystemService(JobScheduler.class);
        if(jobs.getPendingJob(REQUEST)==null)
            jobs.schedule(new JobInfo.Builder(REQUEST,new ComponentName(c,Refresh.class))
                .setOverrideDeadline(0).build());
    }
    static void cancel(Context c){
        JobScheduler jobs=c.getSystemService(JobScheduler.class);
        jobs.cancel(PERIODIC);jobs.cancel(REQUEST);
    }
    final Set<JobParameters> active=Collections.synchronizedSet(new HashSet<>());
    public boolean onStartJob(JobParameters p){
        active.add(p);
        Data.queue.execute(()->{
            try{
                if(!active.contains(p))return;
                if(Tiles.ids(this).length==0)return;
                Data.load(this,false);
                if(active.contains(p))Tiles.all(this);
            }finally{if(active.remove(p))jobFinished(p,false);}
        });
        return true;
    }
    public boolean onStopJob(JobParameters p){active.remove(p);return false;}
}
