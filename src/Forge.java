package cz.krovak.widgetforge;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.View;

// Palety z Theme.kt v NewsForge a AudioForge.
final class Forge {
    static final String[] names={"Tmavý","Světlý","Mušle","Retro","Jantar","Neon","Podle systému"};
    static final int[][] colors={
        {0xff0D1014,0xff11151A,0xff161B21,0xff1C222A,0xff232A33,0xff262D36,0xffE8EBF0,0xff8A94A3,0xff14B8A6,0xff0EA5E9,0xff22C55E,0xffEF4444,0xff123A3A},
        {0xffF3F5F8,0xffFFFFFF,0xffFFFFFF,0xffF0F3F6,0xffE8EDF2,0xffDDE3EA,0xff141A22,0xff5F6B7A,0xff0D9488,0xff0284C7,0xff16A34A,0xffDC2626,0xffD5F0EC},
        {0xffF4F2F8,0xffECE9F4,0xffFFFFFF,0xffF4F1F9,0xffE8E3F2,0xffDDD7E8,0xff1C1E35,0xff6A6782,0xff3D4A8F,0xff7B5AA6,0xff17876A,0xffC0334F,0xffE1DDF3},
        {0xff1D1D2B,0xff232334,0xff29293D,0xff323249,0xff3B3B56,0xff45455F,0xffE6E6EF,0xff9C9CB6,0xff2EE62E,0xffC9A63A,0xff2EE62E,0xffEF4444,0xff1F4A2B},
        {0xff12100C,0xff17140F,0xff1F1B14,0xff28231A,0xff332C20,0xff3A3224,0xffF3EAD9,0xffA89A80,0xffF59E0B,0xffEA580C,0xff84CC16,0xffEF4444,0xff46320E},
        {0xff0E0A18,0xff130D21,0xff1A122C,0xff221839,0xff2D2049,0xff33254F,0xffF1EBFF,0xff9D8FC0,0xffEC4899,0xff8B5CF6,0xff22D3EE,0xffF43F5E,0xff471E49}
    };
    final int bg,side,surface,raised,border,text,dim,accent,second,sel,ink,readable;
    final boolean light;
    final int index;
    Forge(Context c,int mode){
        int night=c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        index=mode==6?(night==Configuration.UI_MODE_NIGHT_YES?0:1):mode;
        int[] p=colors[index];
        light=index==1||index==2;
        bg=p[0];side=p[1];surface=p[2];raised=p[3];border=p[5];text=p[6];dim=p[7];
        accent=p[8];second=p[9];sel=p[12];ink=Color.luminance(accent)>.18?Color.BLACK:Color.WHITE;
        readable=mix(accent,text,light?.32f:.16f);
    }
    static int mix(int a,int b,float f){
        int v=0xff000000;
        for(int s=0;s<24;s+=8)v|=Math.round(((a>>s)&255)*(1-f)+((b>>s)&255)*f)<<s;
        return v;
    }
    GradientDrawable background(){
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,index==2?
            new int[]{0xfff6f3fa,0xfff2f4f9,0xfff6f1f6}:new int[]{bg,bg});
    }
    static int widgetMode(SharedPreferences d,int id){
        return d.getInt("mode"+id,d.contains("light"+id)?(d.getBoolean("light"+id,false)?1:0):7);
    }
    static final class Icon extends View {
        final int kind,color;
        Icon(Context c,int k,int col){super(c);kind=k;color=col;}
        protected void onDraw(Canvas c){
            c.scale(getWidth()/24f,getHeight()/24f);
            Paint p=new Paint(1);p.setColor(color);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.9f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
            if(kind==0){
                Path a=new Path();a.moveTo(2,12);a.lineTo(7,12);a.lineTo(10,4);a.lineTo(14,20);a.lineTo(17,12);a.lineTo(22,12);c.drawPath(a,p);
            }else if(kind==1){
                c.drawArc(3,3,21,21,-90,-270,true,p);
                c.drawArc(6,0,24,18,-90,90,true,p);
            }else{
                for(int i=0;i<3;i++){float y=5+7*i,x=i==1?16:8;c.drawLine(3,y,x-3,y,p);c.drawCircle(x,y,2.4f,p);c.drawLine(x+3,y,21,y,p);}
            }
        }
    }
}
