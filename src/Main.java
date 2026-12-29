package cz.krovak.widgetforge;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import static cz.krovak.widgetforge.Data.*;
public class Main extends Activity{
 LinearLayout box;ScrollView scroll;SharedPreferences d;int id,type=4;boolean config,light,privacy;
 int mint=0xff74efc2,white=0xfff5f8ff,muted=0xffaec2d9;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 public void onCreate(Bundle b){
 super.onCreate(b);d=prefs(this);Intent i=getIntent();config=AppWidgetManager.ACTION_APPWIDGET_CONFIGURE.equals(i.getAction());
 privacy=Intent.ACTION_VIEW_PERMISSION_USAGE.equals(i.getAction())||"androidx.health.ACTION_SHOW_PERMISSIONS_RATIONALE".equals(i.getAction());
 id=i.getIntExtra(config?AppWidgetManager.EXTRA_APPWIDGET_ID:"edit",0);
 boolean valid=false;for(int a:Tiles.ids(this))if(id==a)valid=true;
 if(!valid&&!config)id=0;
 if(config)setResult(RESULT_CANCELED);
 type=d.getInt("type"+id,4);light=d.getBoolean("light"+id,false);
 scroll=new ScrollView(this);scroll.setBackgroundColor(0xff0a111d);
 box=new LinearLayout(this);box.setOrientation(1);scroll.addView(box);
 scroll.setOnApplyWindowInsetsListener((v,in)->{android.graphics.Insets a=in.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());v.setPadding(a.left,a.top,a.right,a.bottom);return in;});
 box.setPadding(dp(18),dp(12),dp(18),dp(36));setContentView(scroll);show();
 }
 public void onResume(){super.onResume();if(!privacy)refresh();}
 public void onRequestPermissionsResult(int code,String[] p,int[] result){super.onRequestPermissionsResult(code,p,result);refresh();}
 void refresh(){queue.execute(()->{load(this,true);Tiles.all(this);runOnUiThread(()->{if(!isDestroyed()&&!isFinishing())show();});});}
 void add(View v,int height){LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,height);l.bottomMargin=dp(10);box.addView(v,l);}
 TextView text(String s,int size,int color){
 TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setLineSpacing(0,1.08f);if(size>=20)v.setTypeface(Typeface.DEFAULT_BOLD);add(v,-2);return v;
 }
 void button(String s,boolean primary,Runnable action){
 TextView v=text(s,16,primary?0xff092c26:white);v.setTypeface(Typeface.DEFAULT_BOLD);v.setPadding(dp(17),dp(14),dp(17),dp(14));
 GradientDrawable bg=new GradientDrawable();bg.setColor(primary?mint:0xff1d2b40);bg.setCornerRadius(dp(19));v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),bg,null));v.setOnClickListener(a->action.run());
 }
 void open(Intent intent){try{startActivity(intent);}catch(Exception e){Toast.makeText(this,"Tato volba není v telefonu dostupná.",1).show();}}
 void preview(int k,int height){
 int w=Math.max(130,(getResources().getConfiguration().screenWidthDp-36));
 Tiles.Card a=new Tiles.Card(this,k,w,height,light);
 ImageView v=new ImageView(this);v.setImageBitmap(a.bitmap);v.setContentDescription(a.desc);add(v,dp(height));
 }
 void select(String title,String[] choices,android.content.DialogInterface.OnClickListener f){new AlertDialog.Builder(this).setTitle(title).setItems(choices,f).show();}
 void show(){
 int pos=scroll.getScrollY();box.removeAllViews();
 text("WIDGETFORGE    /    "+new java.text.SimpleDateFormat("EEEE d. M.",new java.util.Locale("cs")).format(new java.util.Date()),14,mint);
 if(privacy){text("Soukromí",28,white);policy();return;}
 if(id!=0){
 text("Vzhled widgetu",29,white);preview(type,164);
 button("Obsah   ·   "+names[type]+"    ▾",false,()->select("Co zobrazit",names,(a,n)->{type=n;show();}));
 button(light?"Světlý motiv   ·   změnit":"Tmavý motiv   ·   změnit",false,()->{light=!light;show();});
 button(config?"Přidat na plochu":"Uložit změny",true,()->{
 d.edit().putInt("type"+id,type).putBoolean("light"+id,light).apply();Tiles.update(this,id);Refresh.schedule(this);
 setResult(RESULT_OK,new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,id));finish();});
 text("Velikost od 2 × 1 do 5 × 4 upravíš podržením widgetu na ploše. Na nejmenší kartě Zdraví se zobrazí kroky a tep.",14,muted);
 if(!config)button("Otevřít přehled",false,()->{startActivity(new Intent(this,Main.class));finish();});
 }else{
 text("Můj den",32,white);preview(4,180);
 int goal=d.getInt("goal",10000);
 button("Denní cíl   ·   "+goal+" kroků    ▾",false,()->select("Denní cíl",new String[]{"3 000","5 000","7 500","10 000","12 000","15 000"},(a,n)->{d.edit().putInt("goal",new int[]{3000,5000,7500,10000,12000,15000}[n]).apply();Tiles.all(this);show();}));
 text("Čas v aplikacích",22,white);preview(5,Math.min(450,45+40*Math.max(1,d.getInt("count",0))));
 text("Odhad od půlnoci podle aktivity v popředí. Při rozdělené obrazovce se může lišit od systémového přehledu.",14,muted);
 button("Obnovit údaje",true,()->{refresh();Toast.makeText(this,"Načítám údaje…",0).show();});
 text("Widgety na ploše",22,white);
 text("Podrž prázdné místo na ploše, vyber Widgety → WidgetForge a zvol obsah a motiv. Přidat můžeš více widgetů. Klepnutím na widget ho upravíš.",15,muted);
 }
 text("Připojení",23,white);
 int n=0;for(int i=0;i<4;i++)if(has(this,i))n++;
 button("Health Connect   ·   "+n+" ze 4",n==0,()->{
 java.util.ArrayList<String> req=new java.util.ArrayList<>();for(int i=0;i<4;i++)if(!has(this,i))req.add(permission(i));
 if(req.isEmpty())health();else requestPermissions(req.toArray(new String[0]),1);});
 button("Čtení na pozadí   ·   "+(has(this,4)?"povoleno":"nastavit"),false,()->{
 if(has(this,4)||!backgroundAvailable()){health();return;}
 requestPermissions(new String[]{permission(4)},2);});
 text("Pokud telefon nabízí čtení na pozadí, povol ho po připojení Health Connect. Bez něj se zdraví obnoví při otevření aplikace. Android může interval 15 minut prodloužit.",14,muted);
 button("Nastavení Health Connect",false,this::health);
 button("Využití aplikací   ·   "+(usage(this)?"povoleno":"povolit"),false,()->open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
 button("Huawei Health   ·   jak propojit",false,()->new AlertDialog.Builder(this).setTitle("Huawei Health přes Health Sync").setMessage("1. Synchronizuj hodinky v Huawei Health.\n\n2. V samostatné aplikaci Health Sync zvol zdroj Huawei Health a cíl Health Connect. Schval přístup a vyber dostupné údaje. Služba může být placená.\n\n3. Po synchronizaci ověř záznamy v Health Connect a povol WidgetForge jejich čtení.\n\nWidgety čtou všechny povolené zdroje, včetně přenesených dat Huawei.").setPositiveButton("Web Health Sync",(a,k)->open(new Intent(Intent.ACTION_VIEW,Uri.parse("https://healthsync.app/")))).setNegativeButton("Zavřít",null).show());
 policy();scroll.post(()->scroll.scrollTo(0,pos));
 }
 boolean backgroundAvailable(){try{getPackageManager().getPermissionInfo(permission(4),0);return true;}catch(Exception ex){return false;}}
 void health(){open(new Intent("android.health.connect.action.HEALTH_HOME_SETTINGS"));}
 void policy(){text("Data zůstávají v telefonu",19,mint);text("WidgetForge ukládá místně poslední hodnoty pro widgety a přehled času v aplikacích. Kroky a vzdálenost jsou za dnešek, tep a SpO₂ z posledních 7 dní. Pomlčka značí chybějící údaj. Na ploše mohou údaje vidět další lidé. Oprávnění lze odebrat v nastavení Androidu a uložená data smazat vymazáním úložiště aplikace. Aplikace nemá přístup k internetu.",15,muted);}
}
