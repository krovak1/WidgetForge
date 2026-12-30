package cz.krovak.widgetforge;
import android.app.*;
import java.io.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.time.LocalDate;
import java.util.*;
import static cz.krovak.widgetforge.Data.names;
import static cz.krovak.widgetforge.Data.*;
public class Main extends Activity{
 LinearLayout box;ScrollView scroll;SharedPreferences d;int id,type=4;boolean config,privacy;
 int mint=0xff74efc2,white=0xfff5f8ff,muted=0xffaec2d9;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle b){
 super.onCreate(b);d=prefs(this);Intent i=getIntent();config=AppWidgetManager.ACTION_APPWIDGET_CONFIGURE.equals(i.getAction());
 privacy=Intent.ACTION_VIEW_PERMISSION_USAGE.equals(i.getAction())||"androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE".equals(i.getAction());
 id=i.getIntExtra(config?AppWidgetManager.EXTRA_APPWIDGET_ID:"edit",0);
 boolean valid=false;for(int a:Tiles.ids(this))if(id==a)valid=true;
 if(!valid&&!config)id=0;
 if(config)setResult(RESULT_CANCELED);
 type=id==0?4:Tiles.type(this,id);mix=d.getString("mix"+id,"");mode=Forge.widgetMode(d,id);tab=i.getIntExtra("widgetPage",d.getInt("start",0))==1?1:0;sort=d.getInt("sort",0);if(b!=null){mix=b.getString("mix",mix);tab=b.getInt("tab",tab);type=b.getInt("type",type);mode=b.getInt("mode",mode);day=b.getInt("day",6);}
 scroll=new ScrollView(this);scroll.setBackgroundColor(0xff0a111d);
 box=new LinearLayout(this);box.setOrientation(1);scroll.addView(box);
 android.view.View.OnApplyWindowInsetsListener insets=(v,in)->{android.graphics.Insets a=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);return in;};
 root=new LinearLayout(this);root.setOrientation(1);
 root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 nav=new LinearLayout(this);root.addView(nav,-1,-2);root.setOnApplyWindowInsetsListener(insets);setContentView(root);show();
 }
 public void onResume(){super.onResume();if(!privacy){refresh();};}
 public void onRequestPermissionsResult(int code,String[] p,int[] result){super.onRequestPermissionsResult(code,p,result);refresh();}
 boolean busy; void refresh(){if(busy){show();return;}busy=true;show();queue.execute(()->{load(this,true);Tiles.all(this);runOnUiThread(()->{busy=false;if(!isDestroyed()&&!isFinishing())show();});});}
 void add(View v,int height){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,height);l.bottomMargin=dp(compact?5:10);box.addView(v,l);}
 TextView text(String s,int size,int color){
 TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.08f);if(size>=20)v.setTypeface(Typeface.DEFAULT_BOLD);add(v,-2);return v;
 }
 void button(String s,boolean primary,Runnable action){
 TextView v=text(s,16,primary?palette.ink:white);v.setTypeface(Typeface.DEFAULT_BOLD);v.setPadding(dp(16),dp(compact?9:14),dp(16),dp(compact?9:14));
 GradientDrawable bg=new GradientDrawable();bg.setColor(primary?palette.accent:palette.surface);bg.setCornerRadius(dp(14));v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),bg,null));v.setOnClickListener(a->action.run());
 }
 void open(Intent intent){try{startActivity(intent);}catch(Exception e){Toast.makeText(this,"Tato volba není v telefonu dostupná.",1).show();}}
 String mix="";
 int previewSize=1;
 void custom(){
    ArrayList<Integer> available=new ArrayList<>();
    for(int i=0;i<names.length;i++)if(i!=4&&i!=5)available.add(i);
    for(int i=40;i<=45;i++)available.add(i);
    ArrayList<Integer> chosen=new ArrayList<>();
    for(int i:Boards.metrics(119,mix))chosen.add(i);
    String[] items=new String[available.size()];boolean[] checked=new boolean[items.length];
    for(int j=0;j<items.length;j++){items[j]=Tiles.metricName(available.get(j));checked[j]=chosen.contains(available.get(j));}
    dialogBuilder().setTitle("Vyber 2 až 8 údajů").setMultiChoiceItems(items,checked,(a,j,on)->{
        Integer item=available.get(j);if(on)chosen.add(item);else chosen.remove(item);
    }).setPositiveButton("Použít",(a,j)->{
        if(chosen.size()<2||chosen.size()>8){notice("Zvol 2 až 8 údajů.");return;}
        mix=android.text.TextUtils.join(",",chosen);type=119;show();
    }).setNegativeButton("Zrušit",null).show();
 }
 void preview(int k,int height){
 int w=Math.max(130,(getResources().getConfiguration().screenWidthDp-36));
 if(previewSize==0){w=134;height=60;}else if(previewSize==2)height=262;else w=Math.min(w,240);
 Tiles.Card a=new Tiles.Card(this,k,w,height,mode,mix,360000,true);
 ImageView v=new ImageView(this);v.setImageBitmap(a.bitmap);v.setContentDescription(a.desc);add(v,dp(height));
 }
 void select(String title,String[] choices,android.content.DialogInterface.OnClickListener f){dialogBuilder().setTitle(title).setItems(choices,f).show();}
 void show(){
 int pos=scroll.getScrollY();box.removeAllViews();applyTheme();
 header();
 if(privacy){text("Soukromí",28,white);policy();return;}
 if(id!=0){
 text("Vzhled widgetu",26,white);
 segments(new String[]{"2 × 1","3 × 2","5 × 4"},previewSize,n->{previewSize=n;show();});
 preview(type,124);
 button("Obsah   ·   "+Boards.title(type,names)+"    ▾",false,()->select("Sestavy",Boards.titles,(a,n)->{type=100+n;show();}));
 if(type==119)button("Vybrat vlastní údaje",false,this::custom);
 button("Jednotlivý ukazatel",false,()->select("Ukazatel",names,(a,n)->{type=n;show();}));
 button("Motiv   ·   "+(mode==7?"Jako aplikace":Forge.names[mode])+"   ▾",false,()->select("Motiv widgetu",new String[]{"Tmavý","Světlý","Mušle","Retro","Jantar","Neon","Podle systému","Jako aplikace"},(a,n)->{mode=n;show();}));
 button(config?"Přidat na plochu":"Uložit změny",true,()->{
 d.edit().putInt("type"+id,type).putString("mix"+id,mix).putInt("mode"+id,mode).apply();Tiles.update(this,id);Refresh.schedule(this);Refresh.now(this);
 setResult(RESULT_OK,new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish();});
 text("Velikost od 2 × 1 do 5 × 4 upravíš podržením widgetu na ploše. Na nejmenší kartě Zdraví se zobrazí kroky a tep.",14,muted);
 if(!config)button("Otevřít přehled",false,()->{startActivity(new Intent(this,Main.class));finish();});
 }else{
    tabs();
    if(tab==0)healthPage();else if(tab==1)usagePage();else settings();
 }
 if(tab!=2)button(busy?"Načítám…":"↻   Obnovit přehled",false,this::refresh);
 if(tab==2||id!=0){
    button("Přístup ke statistikám využití",false,()->open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
    text("Zdroje a přístup",22,white);
    text("Spánek se počítá od půlnoci. Část před půlnocí patří do předchozího dne. Pomlčka znamená chybějící údaje.",14,muted);
    button("Vybrat údaje z Health Connect",false,()->choose(-1));
    button("Čtení na pozadí   ·   "+(has(this,BG)?"povoleno":"nastavit"),false,()->{
        if(has(this,BG)||!backgroundAvailable()){health();return;}
        requestPermissions(new String[]{permission(BG)},2);
    });
    text("Při přidání widgetu plánuje Android obnovu po 15 minutách. Bez oprávnění na pozadí se zdraví obnoví při otevření aplikace.",14,muted);
    button("Spravovat Health Connect",false,this::health);
 button("Huawei Health   ·   jak propojit",false,()->dialogBuilder().setTitle("Huawei Health přes Health Sync").setMessage("1. Synchronizuj hodinky v Huawei Health.\n\n2. V samostatné aplikaci Health Sync zvol zdroj Huawei Health a cíl Health Connect. Schval přístup a vyber dostupné údaje. Služba může být placená.\n\n3. Po synchronizaci ověř záznamy v Health Connect a povol WidgetForge jejich čtení.\n\nWidgety čtou všechny povolené zdroje, včetně přenesených dat Huawei.").setPositiveButton("Web Health Sync",(a,k)->open(new Intent(Intent.ACTION_VIEW,Uri.parse("https://healthsync.app/")))).setNegativeButton("Zavřít",null).show());
    for(String pkg:new String[]{"com.huawei.health","nl.appyhapps.healthsync"}){
        Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
        if(launch!=null)button(pkg.startsWith("com.")?"Otevřít Huawei Health":"Otevřít Health Sync",false,()->open(launch));
    }
 }
 if(tab==2){
 text("Widgety",21,white);
 AppWidgetManager manager=AppWidgetManager.getInstance(this);
 if(manager.isRequestPinAppWidgetSupported())button("＋   Přidat widget na plochu",true,()->{
    select("Přidat widget",Boards.titles,(a,n)->{if(!manager.requestPinAppWidget(new ComponentName(this,Tiles.providers[n]),null,null))notice("Přidej widget podržením plochy.");});
 });
 text("Podrž plochu a vyber Widgety → WidgetForge. Přidej více karet a měň jejich velikost. Klepnutím otevřeš přehled. Pro úpravu widget podrž a klepni na ozubené kolečko.",14,muted);
 policy();}scroll.post(()->scroll.scrollTo(0,pos));
 }
 boolean backgroundAvailable(){try{getPackageManager().getPermissionInfo(permission(BG),0);return true;}catch(Exception ex){return false;}}
 void health(){open(new Intent("android.health.connect.action.HEALTH_HOME_SETTINGS"));}
 void policy(){
    text("Soukromí",20,mint);
    text("WidgetForge čte pouze povolené kategorie pro grafy a widgety. Poslední hodnoty a dnešní žebříček ukládá v telefonu. Týdenní detail drží v paměti. Aplikace nemá oprávnění k internetu. Na ploše mohou údaje vidět další lidé. Přístup lze odebrat v nastavení Androidu a uložené údaje smazat vymazáním úložiště aplikace.",14,muted);
 }
 int tab=0,day=6,sort=0;
 int gold=0xffffca84,lilac=0xffbeaaff;
 final String[] titles={"Pohyb a spánek","Srdce a dýchání","Měření","Tělesné složení","Strava a pití"};
 final int[][] groups={{0,3,6,7,8,9,10,11},{1,2,12,13,14,15,32,33,34},{16,17,18},{19,20,21,22,23,24},{25,26,27,28,29,30,31}};
 final int[] accents={0xff74efc2,0xffff94ab,0xff85c9ff,0xffcbb0ff,0xffffcb87};
 void choose(int group){
    LinkedHashMap<String,String> opts=new LinkedHashMap<>();
    for(int j=0;j<groups.length;j++)if(group<0||group==j)
        for(int i:groups[j])if(!has(this,i))opts.putIfAbsent(permission(i),i==26?"Výživa a živiny":names[i]);
    if(opts.isEmpty()){health();return;}
    boolean[] chosen=new boolean[opts.size()];
    dialogBuilder().setTitle("Co chceš sledovat?")
        .setMultiChoiceItems(opts.values().toArray(new String[0]),chosen,(a,k,on)->chosen[k]=on)
        .setPositiveButton("Povolit vybrané",(a,b)->{
            ArrayList<String> req=new ArrayList<>();int j=0;
            for(String key:opts.keySet())if(chosen[j++])req.add(key);
            if(!req.isEmpty())requestPermissions(req.toArray(new String[0]),1);
        }).setNegativeButton("Zavřít",null).show();
 }
 GradientDrawable bg(int color,int radius){
    GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
 }
 TextView tag(String s,int size,int color){
    TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setGravity(Gravity.CENTER);
    return t;
 }
 void segments(String[] options,int current,java.util.function.IntConsumer change){
    LinearLayout l=new LinearLayout(this);l.setBackground(bg(palette.raised,24));l.setPadding(dp(4),dp(4),dp(4),dp(4));
    for(int i=0;i<options.length;i++){
        int n=i;TextView t=tag(options[i],options.length==2?17:14,i==current?palette.ink:muted);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        if(i==current)t.setBackground(bg(palette.accent,16));
        t.setOnClickListener(v->change.accept(n));
        l.addView(t,new LinearLayout.LayoutParams(0,dp(48),1));
    }
    add(l,-2);
 }
 void tabs(){navigation();}
 String date(int index){return LocalDate.now().minusDays(6-index).format(java.time.format.DateTimeFormatter.ofPattern("EEE d. M.",new Locale("cs")));}
 void hero(String title,String value,String caption,int color,double fraction,Runnable action){
    LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);l.setPadding(dp(18),dp(19),dp(15),dp(19));
    GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{palette.sel,palette.surface});
    bg.setCornerRadius(dp(26));l.setBackground(bg);
    LinearLayout col=new LinearLayout(this);col.setOrientation(1);
    TextView a=tag(title,14,color),b=tag(value,30,white),f=tag(caption,14,muted);
    b.setTypeface(Typeface.DEFAULT_BOLD);b.setPadding(0,dp(5),0,dp(5));
    for(TextView t:new TextView[]{a,b,f}){t.setGravity(Gravity.START);col.addView(t);}
    l.addView(col,new LinearLayout.LayoutParams(0,-2,1));
    View ring=new View(this){
        protected void onDraw(Canvas c){
            float w=getWidth(),p=dp(6);
            Paint pen=new Paint(1);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(dp(9));pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setColor(palette.border);c.drawCircle(w/2,w/2,w/2-p,pen);
            pen.setColor(color);c.drawArc(p,p,w-p,w-p,-90,(float)(360*Math.min(1,Math.max(0,fraction))),false,pen);
            pen.setStyle(Paint.Style.FILL);pen.setTextSize(dp(16));pen.setTextAlign(Paint.Align.CENTER);pen.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(fraction<0?"—":Math.round(fraction*100)+" %",w/2,w/2+dp(5),pen);
        }
    };
    ring.setContentDescription(fraction<0?"Bez dat":Math.round(fraction*100)+" %");
    l.addView(ring,dp(86),dp(86));l.setOnClickListener(v->action.run());add(l,-2);
 }
 View chart(double[] vals,int color,int selected,boolean interactive){
    View v=new View(this){
        protected void onDraw(Canvas c){
            float slot=getWidth()/(float)vals.length,base=getHeight()-dp(25),max=1;
            for(double d:vals)max=Math.max(max,(float)d);
            Paint p=new Paint(1);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(11));
            for(int i=0;i<vals.length;i++){
                float mid=slot*(i+.5f),half=slot*.31f;
                p.setColor(palette.raised);c.drawRoundRect(mid-half,dp(9),mid+half,base,half,half,p);
                p.setColor(selected<0||selected==i?color:Forge.mix(palette.border,palette.dim,.55f));
                if(vals[i]>0)c.drawRoundRect(mid-half,base-Math.max(dp(4),(base-dp(10))*(float)(vals[i]/max)),mid+half,base,half,half,p);
                p.setColor(selected==i?color:muted);
                if(vals.length==7||i%4==0)c.drawText(vals.length==7?date(i).split(" ")[0]:""+i,mid,getHeight()-dp(7),p);
            }
        }
        public boolean onTouchEvent(android.view.MotionEvent e){
            if(!interactive)return false;
            if(e.getAction()==android.view.MotionEvent.ACTION_UP){
                day=Math.max(0,Math.min(6,(int)(7*e.getX()/getWidth())));performClick();show();
            }
            return true;
        }
    };
    v.setBackground(bg(palette.surface,18));return v;
 }
 void healthPage(){
    int goal=d.getInt("goal",10000);
    Series steps=has(this,0)?history[0]:null;
    boolean ok=steps!=null&&steps.times[6]>0&&steps.today.equals(LocalDate.now());
    hero("KROKY  /  DNES",ok?steps.labels[6]:"—","Cíl  "+goal+"   ·   upravit",mint,ok?steps.values[6]/goal:-1,
        ()->select("Denní cíl",new String[]{"3 000","5 000","7 500","10 000","12 000","15 000"},(a,n)->{d.edit().putInt("goal",new int[]{3000,5000,7500,10000,12000,15000}[n]).apply();Tiles.all(this);show();}));
    if(d.getInt("charts",1)==1&&steps!=null&&steps.today.equals(LocalDate.now())){add(chart(steps.values,mint,6,false),dp(114));}
    else if(!has(this,0))button("Propojit Health Connect",true,()->choose(-1));
    text(busy?"Načítám měření…":"Klepnutím na údaj otevřeš posledních 7 dní.",14,muted);
    for(int g=0;g<groups.length;g++){
        if((d.getInt("hidden",0)&(1<<g))!=0)continue;
        int group=g;int color=accents[g];
        text(titles[g],21,color);boolean missing=false;LinearLayout row=null;
        for(int i:groups[g]){
            if(!has(this,i)){missing=true;continue;}
            if(row==null||row.getChildCount()==2){row=new LinearLayout(this);add(row,-2);}
            Series s=history[i];int j=s==null?6:s.last();
            boolean present=s!=null&&s.times[j]>0&&s.today.equals(LocalDate.now());
            LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(12),dp(compact?7:13),dp(10),dp(compact?7:13));tile.setBackground(bg(palette.surface,18));
            String value=present?s.labels[j]:"—";
            if(present&&(i==6||i==7))value=duration(Math.round(s.values[j]*60000));
            TextView big=tag(value,22,white);big.setTypeface(Typeface.DEFAULT_BOLD);
            String note=d.getBoolean("err"+i,false)?"Chyba obnovy":!present?"Bez dat":daily(i)?"Dnes":time(s.times[j]);
            for(TextView t:new TextView[]{tag(names[i],14,color),big,tag((i==6||i==7?"":units[i]+"  ·  ")+note,12,muted)}){
                t.setGravity(Gravity.START);tile.addView(t);
            }
            tile.setOnClickListener(v->detail(i,color));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);lp.setMargins(dp(3),0,dp(3),0);row.addView(tile,lp);
        }
        if(missing)button("＋   Vybrat údaje",false,()->choose(group));
    }
 }
 void detail(int i,int color){
    Series s=history[i];
    if(s==null||!has(this,i)||!s.today.equals(LocalDate.now())){Toast.makeText(this,"Zkontroluj oprávnění a obnov údaje.",0).show();return;}
    LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(8),dp(20),dp(12));
    l.addView(chart(s.values,color,-1,false),-1,dp(135));
    StringBuilder body=new StringBuilder();Set<String> sources=new LinkedHashSet<>();
    for(int j=6;j>=0;j--){
        body.append(date(j)).append("     ").append(s.labels[j]);
        if(s.times[j]>0){
            body.append(" ").append(units[i]);
            if(!daily(i))body.append("   ·   ").append(time(s.times[j]));
            if(!s.origins[j].isEmpty())sources.add(s.origins[j]);
        }
        body.append("\n");
    }
    body.append(daily(i)?"\nDenní hodnoty podle kalendářního dne.":"\nPoslední dostupné měření každého dne.");
    if(i==16)body.append(" Graf ukazuje systolický tlak.");
    if(!sources.isEmpty())body.append("\n\nZdroj dat\n").append(String.join("\n",sources));
    TextView t=tag(body.toString(),15,white);t.setGravity(Gravity.START);t.setLineSpacing(dp(4),1);l.addView(t);
    dialog(names[i],l);
 }
 void dialog(String name,View content){
    ScrollView sc=new ScrollView(this);sc.addView(content);
    dialogBuilder().setTitle(name).setView(sc).setPositiveButton("Zavřít",null).show();
 }
 double[] hours(long[] ms){
    double[] data=new double[24];for(int i=0;i<24;i++)data[i]=ms[i]/60000.0;return data;
 }
 int peak(long[] ms){int p=0;for(int i=1;i<24;i++)if(ms[i]>ms[p])p=i;return p;}
 void usagePage(){
    Usage.Day[] week=Usage.week;
    if(!usage(this)){
        text("Čas v aplikacích",26,white);
        text("Povol přístup ke statistikám využití. Uvidíš denní přehled, aktivitu po hodinách i detail aplikací.",16,muted);
        button("Povolit využití",true,()->open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));return;
    }
    if(week==null||d.getLong("usageTime",0)<midnight()){text(busy?"Načítám statistiky…":"Údaje nejsou dostupné. Zkus obnovu.",16,muted);return;}
    Usage.Day selected=week[day];
    long limit=d.getInt("limit",180)*60000L;
    hero(day==6?"DNES  /  APLIKACE":date(day),selected.total==0?"—":duration(selected.total),
        "Limit  "+duration(limit)+"   ·   upravit",gold,selected.total==0?-1:(double)selected.total/limit,
        ()->select("Orientační limit bez blokování",new String[]{"30 min","1 h","1 h 30 min","2 h","3 h","4 h","5 h","6 h"},(a,n)->{
            d.edit().putInt("limit",new int[]{30,60,90,120,180,240,300,360}[n]).apply();show();}));
    double[] series=new double[7];
    for(int j=0;j<7;j++)series[j]=week[j].total/60000.0;
    add(chart(series,gold,day,true),dp(115));
    button("Vybrat den   ·   "+date(day)+"    ▾",false,()->{
        String[] list=new String[7];for(int j=0;j<7;j++)list[j]=date(j)+"   ·   "+(week[j].total==0?"—":duration(week[j].total));
        select("Posledních 7 dní",list,(a,n)->{day=n;show();});
    });
    if(selected.total>0){
        text(selected.visits+" otevření    ·    "+selected.unlocks+" odemknutí    ·    "+selected.apps.size()+" aplikací",15,gold);
        if(d.getInt("charts",1)==1){text("Aktivita po hodinách",21,white);
        add(chart(hours(selected.hours),lilac,-1,false),dp(115));
        int hour=peak(selected.hours);
        text("Nejvíc času od "+hour+":00   ·   "+duration(selected.hours[hour]),15,muted);
        } text("Kategorie",21,white);
        List<String> categories=new ArrayList<>(selected.groups.keySet());
        categories.sort((a,b)->Long.compare(selected.groups.get(b),selected.groups.get(a)));
        for(String cat:categories){
            long v=selected.groups.get(cat);
            text(cat+"    ·    "+duration(v)+"    ·    "+Math.round(v*100.0/selected.total)+" %",15,muted);
        }
        text("Aplikace",21,white);
        segments(new String[]{"Čas","Otevření","Název"},sort,n->{sort=n;d.edit().putInt("sort",n).apply();show();});
        ArrayList<Usage.App> list=new ArrayList<>(selected.apps);
        if(sort==1)list.sort((a,b)->Integer.compare(b.stats.visits,a.stats.visits));
        if(sort==2)list.sort((a,b)->a.label.compareToIgnoreCase(b.label));
        for(Usage.App a:list){
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(13),dp(11),dp(13),dp(11));row.setBackground(bg(palette.surface,17));
            ImageView icon=new ImageView(this);
            try{icon.setImageDrawable(getPackageManager().getApplicationIcon(a.key));}catch(Exception ignored){}
            row.addView(icon,dp(34),dp(34));
            LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.setPadding(dp(12),0,dp(8),0);
            TextView title=tag(a.label,16,white);title.setGravity(Gravity.START);title.setTypeface(Typeface.DEFAULT_BOLD);info.addView(title);
            TextView visits=tag(a.stats.visits+" otevření",13,muted);visits.setGravity(Gravity.START);info.addView(visits);
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(tag(duration(a.stats.total),15,gold));
            row.setOnClickListener(v->appDetail(week,a));add(row,-2);
        }
    }else text("Pro tento den nejsou dostupné záznamy.",16,muted);
    text("Odhad pro spustitelné aplikace podle událostí v popředí. Přechody mezi obrazovkami mohou přidat otevření. Android může uchovávat kratší historii. Limit aplikace neblokuje.",14,muted);
    button("Spravovat přístup",false,()->open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
 }
 void appDetail(Usage.Day[] week,Usage.App a){
    LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(20),dp(14),dp(20),dp(14));
    l.addView(tag(date(day)+"    ·    "+a.category,15,gold));
    l.addView(tag(duration(a.stats.total)+"   ·   "+a.stats.visits+" otevření",18,white));
    l.addView(tag("Nejdelší úsek   "+duration(a.stats.longest),15,muted));
    l.addView(chart(hours(a.stats.hours),lilac,-1,false),-1,dp(110));
    double[] data=new double[7];long sum=0;
    for(int j=0;j<7;j++)for(Usage.App x:week[j].apps)if(a.key.equals(x.key)){data[j]=x.stats.total/60000.0;sum+=x.stats.total;}
    l.addView(tag("Za dostupné dny   ·   "+duration(sum),16,white));
    l.addView(chart(data,gold,day,false),-1,dp(125));
    for(int j=6;j>=0;j--)l.addView(tag(date(j)+"    "+(data[j]>0?duration(Math.round(data[j]*60000)):"—"),15,muted));
    dialog(a.label,l);
 }
 LinearLayout root,nav;
 Forge palette;
 boolean compact;
 int mode;
 protected void onSaveInstanceState(Bundle b){
    super.onSaveInstanceState(b);b.putString("mix",mix);b.putInt("tab",tab);b.putInt("mode",mode);b.putInt("type",type);b.putInt("day",day);
 }
 AlertDialog.Builder dialogBuilder(){
    return new AlertDialog.Builder(this,palette.light?android.R.style.Theme_Material_Light_Dialog_Alert:android.R.style.Theme_Material_Dialog_Alert);
 }
 void applyTheme(){
    palette=new Forge(this,d.getInt("theme",0));
    white=palette.text;muted=palette.dim;mint=palette.readable;
    gold=Forge.mix(palette.second,white,.28f);lilac=gold;
    for(int i=0;i<5;i++)accents[i]=i%2==0?mint:gold;
    root.setBackgroundColor(palette.side);scroll.setBackground(palette.background());
    compact=d.getInt("density",0)==1;
    int pad=dp(compact?12:17);box.setPadding(pad,dp(9),pad,dp(18));
    WindowInsetsController controls=getWindow().getInsetsController();
    int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
    if(controls!=null)controls.setSystemBarsAppearance(palette.light?flags:0,flags);
 }
 void header(){
    LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);
    GradientDrawable mark=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{palette.accent,palette.second});
    mark.setCornerRadius(dp(13));
    FrameLayout badge=new FrameLayout(this);badge.setBackground(mark);
    badge.addView(new Forge.Icon(this,0,palette.ink),new FrameLayout.LayoutParams(dp(29),dp(29),Gravity.CENTER));
    l.addView(badge,dp(42),dp(42));
    LinearLayout title=new LinearLayout(this);title.setOrientation(1);title.setPadding(dp(12),0,0,0);
    android.text.SpannableString logo=new android.text.SpannableString("WidgetForge");
    logo.setSpan(new android.text.style.ForegroundColorSpan(mint),6,11,0);
    TextView brand=tag("",21,white);brand.setText(logo);brand.setTypeface(Typeface.DEFAULT_BOLD);title.addView(brand);
    title.addView(tag(new java.text.SimpleDateFormat("EEEE d. MMMM",new Locale("cs")).format(new Date()),13,muted));
    l.addView(title,new LinearLayout.LayoutParams(0,-2,1));
    if(!privacy&&id==0){
        TextView quick=tag("◐",26,mint);quick.setBackground(bg(palette.sel,24));quick.setContentDescription("Přepnout motiv");
        quick.setOnClickListener(v->chooseTheme());l.addView(quick,dp(46),dp(46));
    }
    add(l,dp(60));
 }
 void navigation(){
    nav.removeAllViews();nav.setBackgroundColor(palette.side);nav.setPadding(dp(6),dp(6),dp(6),dp(6));
    String[] items={"Zdraví","Využití","Nastavení"};
    for(int i=0;i<3;i++){
        int n=i,col=tab==i?mint:muted;
        LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setGravity(Gravity.CENTER);
        if(tab==i)l.setBackground(bg(palette.sel,16));
        l.setSelected(i==tab);
        l.addView(new Forge.Icon(this,i,col),dp(25),dp(25));
        TextView t=tag(items[i],13,col);t.setTypeface(Typeface.DEFAULT_BOLD);l.addView(t);
        l.setOnClickListener(v->{tab=n;scroll.scrollTo(0,0);show();});
        nav.addView(l,new LinearLayout.LayoutParams(0,dp(58),1));
    }
 }
 void change(String key,int v){
    d.edit().putInt(key,v).apply();show();
    if(key.equals("theme")||key.equals("opacity"))Tiles.all(this);
 }
 void chooseTheme(){select("Motiv aplikace",Forge.names,(a,n)->change("theme",n));}
 void settings(){
    text("Nastavení",27,white);
    text("Motiv  ·  "+Forge.names[d.getInt("theme",0)],16,mint);
    for(int r=0;r<2;r++){
        LinearLayout line=new LinearLayout(this);
        for(int j=0;j<3;j++){
            int n=3*r+j;Forge p=new Forge(this,n);
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(Gravity.CENTER);
            GradientDrawable panel=bg(p.surface,15);boolean chosen=d.getInt("theme",0)==n;
            panel.setStroke(dp(chosen?2:1),chosen?p.accent:p.border);card.setBackground(panel);
            View strip=new View(this);
            GradientDrawable brush=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{p.accent,p.second});
            brush.setCornerRadius(dp(5));strip.setBackground(brush);card.addView(strip,dp(54),dp(9));
            TextView label=tag((chosen?"✓ ":"")+Forge.names[n],14,p.text);label.setPadding(0,dp(7),0,0);card.addView(label);
            card.setOnClickListener(v->change("theme",n));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(70),1);lp.setMargins(dp(3),0,dp(3),0);line.addView(card,lp);
        }
        add(line,-2);
    }
    button("Podle systému"+(d.getInt("theme",0)==6?"    ✓":""),false,()->change("theme",6));
    text("Rozložení",21,white);
    button("Po spuštění   ·   "+(d.getInt("start",0)==0?"Zdraví":"Využití"),false,()->select("Úvodní karta",new String[]{"Zdraví","Využití"},(a,n)->change("start",n)));
    button("Kompaktní zobrazení   ·   "+(compact?"ano":"ne"),false,()->change("density",compact?0:1));
    button("Grafy v přehledu   ·   "+(d.getInt("charts",1)==1?"ano":"ne"),false,()->change("charts",1-d.getInt("charts",1)));
    button("Skupiny na kartě Zdraví",false,()->{
        boolean[] enabled=new boolean[5];
        for(int i=0;i<5;i++)enabled[i]=(d.getInt("hidden",0)&(1<<i))==0;
        dialogBuilder().setTitle("Zobrazit skupiny").setMultiChoiceItems(titles,enabled,(a,n,on)->enabled[n]=on)
            .setPositiveButton("Uložit",(a,b)->{int mask=0;for(int i=0;i<5;i++)if(!enabled[i])mask|=1<<i;change("hidden",mask);}).setNegativeButton("Zrušit",null).show();
    });
    button("Krytí widgetů   ·   "+d.getInt("opacity",100)+" %",false,()->select("Krytí pozadí",new String[]{"50 %","65 %","80 %","90 %","100 %"},(a,n)->change("opacity",new int[]{50,65,80,90,100}[n])));
    text("Záloha a obnova",21,white);
    text("Uloží se vzhled, cíle, limit, řazení a viditelnost skupin. Měření, historie aplikací, přístupy a umístění widgetů zůstávají v telefonu.",14,muted);
    button("Uložit novou zálohu",true,()->filePicker(true));
    if(d.contains("backupDocument")){
        button("Aktualizovat poslední zálohu",false,()->{
            Uri destination=Uri.parse(d.getString("backupDocument",""));
            dialogBuilder().setTitle("Přepsat poslední zálohu?").setMessage("Původní nastavení v souboru zvoleném přes správce souborů nahradí aktuální předvolby.").setPositiveButton("Přepsat",(a,n)->transfer(destination,81)).setNegativeButton("Zrušit",null).show();
        });
        button("Odpojit soubor zálohy",false,()->{disconnect();show();});
    }
    button("Sdílet do pCloudu nebo OneDrivu",false,this::shareBackup);
    button("Obnovit ze souboru",false,()->filePicker(false));
    text("Ve sdílení vyber nainstalovaný cloud. Uložíš-li zálohu přes správce souborů, můžeš ji u podporovaných úložišť později přepsat. Pokud ve výběru souborů chybí, před obnovou stáhni zálohu do telefonu.",14,muted);
 }
 void filePicker(boolean save){
    Intent i=new Intent(save?Intent.ACTION_CREATE_DOCUMENT:Intent.ACTION_OPEN_DOCUMENT);
    i.addCategory(Intent.CATEGORY_OPENABLE).setType(save?"application/octet-stream":"*/*");
    if(save)i.putExtra(Intent.EXTRA_TITLE,Backup.NAME).addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
    try{startActivityForResult(i,save?81:82);}catch(ActivityNotFoundException e){notice("Chybí správce souborů.");}
 }
 void notice(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
 void shareBackup(){
    try(OutputStream out=new FileOutputStream(new File(getCacheDir(),Backup.NAME))){
        SettingsFile.write(out,Backup.values(d));
    }catch(IOException e){notice("Zálohu nelze vytvořit.");return;}
    Intent send=new Intent(Intent.ACTION_SEND).setType("application/octet-stream").putExtra(Intent.EXTRA_STREAM,Backup.URI);
    send.setClipData(ClipData.newRawUri(Backup.NAME,Backup.URI));send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    open(Intent.createChooser(send,"Uložit zálohu do…"));
 }
 protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if((request!=81&&request!=82)||result!=RESULT_OK||data==null||data.getData()==null)return;
    Uri uri=data.getData();
    if(!"content".equals(uri.getScheme()))return;
    transfer(uri,request);
 }
 void disconnect(){
    String old=d.getString("backupDocument",null);
    if(old!=null)try{getContentResolver().releasePersistableUriPermission(Uri.parse(old),Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){}
    d.edit().remove("backupDocument").apply();
 }
 void transfer(Uri uri,int request){
    new Thread(()->{
        try{
            if(request==81){
                try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){SettingsFile.write(out,Backup.values(d));}
                runOnUiThread(()->{
                    if(!uri.toString().equals(d.getString("backupDocument",null))){
                        disconnect();
                        try{
                            getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                            d.edit().putString("backupDocument",uri.toString()).apply();
                        }catch(SecurityException ignored){}
                    }
                    if(!isFinishing()&&!isDestroyed()){show();notice("Záloha uložena.");}
                });
            }else{
                int[] v;
                try(InputStream in=getContentResolver().openInputStream(uri)){v=SettingsFile.read(in);}
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed())return;
                    dialogBuilder().setTitle("Obnovit nastavení?").setMessage("Motiv "+Forge.names[v[0]]+" • "+v[1]+" kroků • limit "+v[2]+" min\nAktuální předvolby se přepíšou.")
                        .setNegativeButton("Zrušit",null).setPositiveButton("Obnovit",(a,k)->{Backup.apply(d,v);sort=v[4];show();Tiles.all(this);notice("Nastavení obnoveno.");}).show();
                });
            }
        }catch(Exception e){runOnUiThread(()->notice(request==81?"Uložení se nezdařilo.":"Zálohu nelze načíst. Nastavení se nezměnilo."));}
    }).start();
 }
}
