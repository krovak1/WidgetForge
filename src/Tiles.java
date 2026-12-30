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
 public static class W1 extends Tiles {}
 public static class W2 extends Tiles {}
 public static class W3 extends Tiles {}
 public static class W4 extends Tiles {}
 public static class W5 extends Tiles {}
 public static class W6 extends Tiles {}
 public static class W7 extends Tiles {}
 public static class W8 extends Tiles {}
 public static class W9 extends Tiles {}
 public static class W10 extends Tiles {}
 public static class W11 extends Tiles {}
 public static class W12 extends Tiles {}
 public static class W13 extends Tiles {}
 public static class W14 extends Tiles {}
 public static class W15 extends Tiles {}
 public static class W16 extends Tiles {}
 public static class W17 extends Tiles {}
 public static class W18 extends Tiles {}
 public static class W19 extends Tiles {}
 public static class W20 extends Tiles {}
 static final Class<?>[] providers={Tiles.class,W1.class,W2.class,W3.class,W4.class,W5.class,W6.class,W7.class,W8.class,W9.class,W10.class,W11.class,W12.class,W13.class,W14.class,W15.class,W16.class,W17.class,W18.class,W19.class,W20.class};
 static int[] ids(Context c){
    AppWidgetManager manager=AppWidgetManager.getInstance(c);
    ArrayList<Integer> list=new ArrayList<>();
    for(Class<?> cls:providers)for(int id:manager.getAppWidgetIds(new ComponentName(c,cls)))list.add(id);
    return list.stream().mapToInt(Integer::intValue).toArray();
 }
 static int type(Context c,int id){
    int selected=prefs(c).getInt("type"+id,-1);
    if(selected>=0)return selected;
    AppWidgetProviderInfo info=AppWidgetManager.getInstance(c).getAppWidgetInfo(id);
    if(info!=null)for(int i=0;i<providers.length;i++)
        if(info.provider.equals(new ComponentName(c,providers[i])))return 100+i;
    return 100;
 }
 static int[] metrics(Context c,int id){return Boards.metrics(type(c,id),prefs(c).getString("mix"+id,""));}
 static void all(Context c){for(int id:ids(c))update(c,id);}
 static final String RELOAD="cz.krovak.widgetforge.REFRESH";
 public void onReceive(Context c,Intent intent){
    if(RELOAD.equals(intent.getAction())){Refresh.now(c);return;}
    super.onReceive(c,intent);
 }
 public void onUpdate(Context c,AppWidgetManager m,int[] ids){
    Refresh.schedule(c);
    for(int id:ids)update(c,id);
    Refresh.now(c);
 }
 public void onDisabled(Context c){if(ids(c).length==0)Refresh.cancel(c);}
 public void onDeleted(Context c,int[] list){
    for(int id:list)prefs(c).edit().remove("type"+id).remove("mode"+id).remove("light"+id).remove("mix"+id).apply();
 }
 public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle b){update(c,id);}
 static void update(Context c,int id){
    AppWidgetManager m=AppWidgetManager.getInstance(c);Bundle b=m.getAppWidgetOptions(id);
    ArrayList<SizeF> sizes=b.getParcelableArrayList(AppWidgetManager.OPTION_APPWIDGET_SIZES,SizeF.class);
    boolean legacy=sizes==null||sizes.isEmpty();
    if(legacy){
        sizes=new ArrayList<>();
        sizes.add(new SizeF(b.getInt("appWidgetMinWidth",190),b.getInt("appWidgetMaxHeight",110)));
        sizes.add(new SizeF(b.getInt("appWidgetMaxWidth",190),b.getInt("appWidgetMinHeight",110)));
    }
    int type=type(c,id);
    Map<SizeF,RemoteViews> map=new LinkedHashMap<>();
    for(SizeF s:sizes){
        if(map.size()>=16)break;
        int w=Math.max(80,(int)s.getWidth()),h=Math.max(38,(int)s.getHeight());
        Card a=new Card(c,type,w,h,Forge.widgetMode(prefs(c),id),prefs(c).getString("mix"+id,""),Math.min(300000,650000/sizes.size()),false);
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.tile);
        v.setImageViewBitmap(R.id.backdrop,a.backdrop);
        a.attach(v);v.setContentDescription(R.id.tile,a.desc.toString());
        int flags=PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT;
        v.setOnClickPendingIntent(R.id.tile,PendingIntent.getActivity(c,id,new Intent(c,Main.class).putExtra("widgetPage",a.page).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),flags));
        v.setTextColor(R.id.refresh,a.fg);
        v.setViewVisibility(R.id.refresh,h>=150&&w>=138?0:8);
        v.setOnClickPendingIntent(R.id.refresh,PendingIntent.getBroadcast(c,id,new Intent(c,Tiles.class).setAction(RELOAD),flags));
        map.put(s,v);
    }
    if(map.isEmpty())return;
    RemoteViews result;
    if(map.size()==1)result=map.values().iterator().next();
    else if(legacy){
        // Launchers without exact sizes provide portrait and landscape bounds.
        result=new RemoteViews(map.get(sizes.get(1)),map.get(sizes.get(0)));
    }else result=new RemoteViews(map);
    m.updateAppWidget(id,result);
 }
 static String[] usageNames={"Čas v aplikacích","Odemknutí","Otevření","Počet aplikací","Limit","Nejdelší úsek"};
 static String metricName(int i){return i>=40?usageNames[i-40]:names[i];}
 static final class Card extends Panel {
    Canvas g;Bitmap bitmap,backdrop;int page;Paint p=new Paint(3);StringBuilder desc=new StringBuilder();SharedPreferences d;Context c;
    // Each band receives part of the launcher's extra height without stretching glyphs.
    void attach(RemoteViews host){
        host.removeAllViews(R.id.tile);
        int start=0;
        cuts.add((float)h);
        for(float edge:cuts){
            int stop=Math.round(edge*bitmap.getHeight()/h);
            if(stop<=start)continue;
            RemoteViews item=new RemoteViews(c.getPackageName(),R.layout.widget_band);
            Bitmap band=Bitmap.createBitmap(bitmap,0,start,bitmap.getWidth(),stop-start);
            item.setImageViewBitmap(R.id.band,band);
            item.setViewLayoutHeight(R.id.band,(stop-start)*(float)h/bitmap.getHeight(),android.util.TypedValue.COMPLEX_UNIT_DIP);
            host.addView(R.id.tile,item);
            start=stop;
        }
    }
    boolean access,fresh;
    void box(float x,float y,float width,float height,float r,int color){
        p.setColor(color);g.drawRoundRect(x,y,x+width,y+height,r,r,p);
    }
    void arc(float x,float y,float r,float stroke,float start,float sweep,int color){
        p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(stroke);
        g.drawArc(x-r,y-r,x+r,y+r,start,sweep,false,p);p.setStyle(Paint.Style.FILL);
    }
    void text(String s,float x,float y,float width,float size,int color,boolean bold){
        if(width<4)return;
        desc.append(s).append(" ");p.setTypeface(bold?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);p.setTextSize(size);p.setColor(color);
        if(p.measureText(s)>width){
            p.setTextSize(Math.max(Math.min(9,size),size*width/p.measureText(s)));
            if(p.measureText(s)>width)s=android.text.TextUtils.ellipsize(s,new android.text.TextPaint(p),width,android.text.TextUtils.TruncateAt.END).toString();
        }
        g.drawText(s,x,y-(p.ascent()+p.descent())/2,p);
    }
    String label(int i){
        switch(i){case 2:return "SpO₂";case 40:return "Telefon";case 8:return "Aktivní kcal";case 12:return "Klidový tep";case 13:return "HRV";case 32:return "Ø tep";case 33:return "Min. tep";case 34:return "Max. tep";case 16:return "Tlak";default:return metricName(i);}
    }
    String raw(int i){return !has(c,i)||(daily(i)&&d.getLong("t"+i,0)<midnight())?"—":d.getString("v"+i,"—");}
    String shortTime(long ms){long min=ms/60000;return min<60?duration(ms):String.format(Locale.ROOT,"%d h %02d",min/60,min%60);}
    String value(int i){
        if(i>=40){
            if(!fresh)return "—";
            switch(i){
                case 40:if(screenValue!=null)return screenValue;return shortTime(d.getLong("sum",0));
                case 44:return shortTime(d.getInt("limit",180)*60000L);
                case 45:return shortTime(d.getLong("longest",0));
                default:return ""+d.getInt(new String[]{"unlocks","visits","apps"}[i-41],0);
            }
        }
        String v=raw(i);
        if("—".equals(v))return v;
        if(i==6||i==7)return shortTime(Math.round(Double.parseDouble(v.replace(',','.'))*60000));
        return v+(i==2||i==21?" %":i==3?" km":i==18?" °C":i==25?" l":i==19?" kg":"");
    }
    String note(int i){
        if(i>=40)return !access?"Povolit přístup":!fresh?"Bez dat":"Dnes";
        if(!has(c,i))return "Povolit přístup";
        if(d.getBoolean("err"+i,false))return "Chyba obnovy";
        if(raw(i).equals("—"))return "Bez dat";
        if(i==0)return "Cíl "+d.getInt("goal",10000);
        if(i==6||i==7||i==3)return "Dnes";
        return units[i]+(daily(i)?"":" · "+time(d.getLong("t"+i,0)));
    }
    float ratio(int i){
        if(i==0&&!raw(0).equals("—"))return Float.parseFloat(raw(0))/d.getInt("goal",10000);
        if(i==40&&fresh)return d.getLong(screenValue!=null?"display":"sum",0)/(60000f*d.getInt("limit",180));
        return -1;
    }
    float[] bars(int i){
        float[] a=new float[i==40?24:7];
        if(i==40){if(fresh)for(int j=0;j<24;j++)a[j]=d.getLong((screenValue!=null?"displayHour":"hour")+j,0);}
        else if(has(c,i)&&d.getLong("barsDay"+i,0)==midnight())for(int j=0;j<7;j++)a[j]=d.getFloat("bar"+i+"_"+j,0);
        return a;
    }
    String displayTime(){return fresh&&d.contains("display")?duration(d.getLong("display",0)):"—";}
    void icon(int i,float x,float y,float size){
        try{
            android.graphics.drawable.Drawable icon=c.getPackageManager().getApplicationIcon(d.getString("pkg"+i,""));
            icon.setBounds(Math.round(x),Math.round(y),Math.round(x+size),Math.round(y+size));
            icon.draw(g);
        }catch(Exception e){super.icon(i,x,y,size);}
    }
    int count(){return fresh?d.getInt("count",0):0;}
    String app(int i){return d.getString("a"+i,"");}
    String durationAt(int i){return duration(d.getLong("m"+i,0));}
    float fraction(int i){return d.getLong("m"+i,0)/(float)Math.max(1,d.getLong("m0",0));}
    Card(Context ctx,int type,int width,int height,int mode,String custom,int budget,boolean preview){
        drawRefresh=false;
        w=width;h=height;c=ctx;d=prefs(c);access=usage(c);fresh=access&&!d.getBoolean("usageError",false)&&d.getLong("usageTime",0)>=midnight();
        float scale=Math.min(3f,(float)Math.sqrt((double)budget/w/h));
        bitmap=Bitmap.createBitmap(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)),Bitmap.Config.ARGB_8888);
        g=new Canvas(bitmap);g.scale(scale,scale);
        Forge theme=new Forge(ctx,mode==7?d.getInt("theme",0):mode);
        int mask=0xffffff | (Math.round(255*d.getInt("opacity",100)/100f)<<24);
        fg=theme.text;sub=theme.dim;track=theme.border;accent=theme.readable;alt=Forge.mix(theme.second,fg,.26f);fill=theme.surface&mask;
        // Scale only the decorative layer to the host bounds. Preserve glyph proportions.
        Canvas bg=g;
        if(!preview){
            float factor=Math.min(1f,128f/Math.max(w,h));
            backdrop=Bitmap.createBitmap(Math.max(1,Math.round(w*factor)),Math.max(1,Math.round(h*factor)),Bitmap.Config.ARGB_8888);
            bg=new Canvas(backdrop);
            bg.scale((float)backdrop.getWidth()/w,(float)backdrop.getHeight()/h);
        }
        p.setShader(new LinearGradient(0,0,w,h,Forge.mix(theme.sel,theme.surface,.42f)&mask,theme.bg&mask,Shader.TileMode.CLAMP));
        float r=Math.min(20,h/3);bg.drawRoundRect(0,0,w,h,r,r,p);p.setShader(null);
        int[] metrics=Boards.metrics(type,custom);
        page=metrics[0]>=40?1:0;
        long stamp=0;
        for(int i:metrics)stamp=Math.max(stamp,i>=40?(fresh?d.getLong("usageTime",0):0):(has(c,i)?d.getLong("t"+i,0):0));
        if(type==115||type==120||type==114||type==5)screenValue=displayTime();
        paint(type,Boards.title(type,names),metrics,time(stamp));
    }
 }
}
