package cz.krovak.widgetforge;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.util.SizeF;
import android.widget.*;
import java.util.*;
import static cz.krovak.widgetforge.Data.*;
public class Tiles extends AppWidgetProvider{
 static int[] colors={0xff74efc2,0xffff91a8,0xff88ccff,0xffc7adff,0xff74efc2,0xffffd189};
 static int[] ids(Context c){return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c,Tiles.class));}
 static void all(Context c){for(int id:ids(c))update(c,id);}
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){
 Refresh.schedule(c);PendingResult r=goAsync();Context app=c.getApplicationContext();
 queue.execute(()->{try{load(app,false);all(app);}finally{r.finish();}});
 }
 public void onDisabled(Context c){c.getSystemService(android.app.job.JobScheduler.class).cancel(71);}
 public void onDeleted(Context c,int[] list){for(int id:list)prefs(c).edit().remove("type"+id).remove("light"+id).apply();}
 public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle b){update(c,id);}
 static void update(Context c,int id){
 AppWidgetManager m=AppWidgetManager.getInstance(c);Bundle b=m.getAppWidgetOptions(id);
 ArrayList<SizeF> sizes=b.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES,SizeF.class);
 if(sizes==null||sizes.isEmpty())sizes=new ArrayList<>(Collections.singletonList(new SizeF(b.getInt("appWidgetMinWidth",190),b.getInt("appWidgetMaxHeight",110))));
 Map<SizeF,RemoteViews> map=new LinkedHashMap<>();
 for(SizeF s:sizes){
 if(map.size()>=4)break;
 int type=prefs(c).getInt("type"+id,4);
 Card a=new Card(c,type,Math.max(76,(int)s.getWidth()),Math.max(38,(int)s.getHeight()),prefs(c).getBoolean("light"+id,false));
 RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.tile);
 v.setImageViewBitmap(R.id.tile,a.bitmap);v.setContentDescription(R.id.tile,a.desc.toString());
 v.setOnClickPendingIntent(R.id.tile,PendingIntent.getActivity(c,id,new Intent(c,Main.class).putExtra("edit",id),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
 map.put(s,v);
 }
 if(!map.isEmpty())m.updateAppWidget(id,map.size()==1?map.values().iterator().next():new RemoteViews(map));
 }
 static class Card{
 Canvas g;Bitmap bitmap;Paint p=new Paint(3);int fg,sub,ac,track;StringBuilder desc=new StringBuilder();SharedPreferences d;Context c;
 void label(String s,float x,float y,float size,int color,float width,boolean bold){
 if(width<5)return;
 desc.append(s).append(" ");p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextSize(size);p.setColor(color);
 if(p.measureText(s)>width){p.setTextSize(Math.max(size*.73f,size*width/p.measureText(s)));if(p.measureText(s)>width)s=s.substring(0,p.breakText(s,true,Math.max(0,width-p.measureText("…")),null))+"…";}
 g.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
 }
 String val(int i){return !has(c,i)||(daily(i)&&d.getLong("t"+i,0)<midnight())?"—":d.getString("v"+i,"—");}
 String stamp(int i){return !has(c,i)?"Povolit přístup":d.getBoolean("err"+i,false)?"Chyba čtení":val(i).equals("—")?"Bez dat":time(d.getLong("t"+i,0));}
 void bar(float x,float y,float width,float f,int color){
 p.setColor(track);g.drawRoundRect(x,y,x+width,y+4,2,2,p);p.setColor(color);g.drawRoundRect(x,y,x+width*Math.min(1,f),y+4,2,2,p);
 }
 Card(Context ctx,int type,int w,int h,boolean light){
 c=ctx;d=prefs(c);float scale=Math.min(3f,(float)Math.sqrt(110000.0/w/h));
 bitmap=Bitmap.createBitmap((int)(w*scale),(int)(h*scale),Bitmap.Config.ARGB_8888);g=new Canvas(bitmap);g.scale(scale,scale);
 fg=light?0xff15243b:0xfff6f9ff;sub=light?0xff435567:0xffb2c3d6;track=light?0x21000000:0x30ffffff;
 ac=light?0xff006657:colors[type%colors.length];
 p.setShader(new LinearGradient(0,0,w,h,light?0xfff6fffe:0xff1d2c41,light?0xffdce9f3:0xff0e1524,Shader.TileMode.CLAMP));
 g.drawRoundRect(0,0,w,h,Math.min(23,h/3),Math.min(23,h/3),p);p.setShader(null);
 float x=w<135?9:15,room=w-2*x;
 if(type!=4&&type!=5){
 boolean big=h>=94;
 float sz=Math.min(w*.24f,Math.min(56,h*.41f));
 label(names[type],x,h*.19f,Math.min(16,h*.26f),ac,room*.58f,true);
 label(stamp(type),x+room*.59f,h*.19f,12,sub,room*.41f,false);
 float y=h*(big?.5f:.65f);
 label(val(type),x,y,sz,fg,room*.63f,true);
 label(units[type],x+room*.65f,y,14,sub,room*.35f,false);
 if(big){
 String note=type==0?"Cíl  "+d.getInt("goal",10000):daily(type)?"Dnes":"Poslední měření";
 label(note,x,h*.78f,13,sub,room,false);
 if(type==0)bar(x,h*.89f,room,val(0).equals("—")?0:Float.parseFloat(val(0))/d.getInt("goal",10000),ac);
 }
 }else if(type==4){
 int cols=w>=260&&h<100?4:2;
 int n=h<74?cols:4;
 float cw=room/cols,rh=(float)h/(n/cols);
 for(int i=0;i<n;i++){
 float xx=x+i%cols*cw,yy=i/cols*rh;
 label(names[i],xx,yy+rh*.23f,Math.min(14,rh*.26f),light?ac:colors[i],cw-3,true);
 label(val(i)+(i==2?" %":i==3?" km":""),xx,yy+rh*.59f,Math.min(35,rh*.39f),fg,cw-4,true);
 if(rh>=69)label(stamp(i),xx,yy+rh*.84f,11,sub,cw-4,false);
 }
 }else{
 int count=usage(c)&&d.getLong("usageTime",0)>=midnight()?d.getInt("count",0):0;
 float top=h>=83?34:4;
 if(top>4)label("Dnes   "+(count>0?duration(d.getLong("sum",0)):""),x,18,15,ac,room,true);
 int rows=Math.min(count,Math.max(1,(int)((h-top-4)/28)));
 if(rows==0)label(usage(c)?"Bez dat":"Povolit přístup",x,(top+h)/2,14,fg,room,true);
 for(int i=0;i<rows;i++){
 float step=Math.min(48,(h-top-4)/rows),y=top+step*(i+.42f);
 long ms=d.getLong("m"+i,0);
 label(d.getString("a"+i,""),x,y,14,fg,room*.57f,true);label(duration(ms),x+room*.59f,y,13,ac,room*.41f,false);
 bar(x,y+step*.36f,room,(float)ms/d.getLong("m0",1),ac);
 }
 }
 }
 }
}
