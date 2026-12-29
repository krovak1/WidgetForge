package cz.krovak.widgetforge;
import android.app.job.*;
import android.content.*;
public class Refresh extends JobService{
 static void schedule(Context c){
 JobScheduler s=c.getSystemService(JobScheduler.class);
 if(s.getPendingJob(71)==null)s.schedule(new JobInfo.Builder(71,new ComponentName(c,Refresh.class)).setPersisted(true).setPeriodic(900000).build());
 }
 public boolean onStartJob(JobParameters p){Data.queue.execute(()->{try{Data.load(this,false);Tiles.all(this);}finally{jobFinished(p,false);}});return true;}
 public boolean onStopJob(JobParameters p){return false;}
}
