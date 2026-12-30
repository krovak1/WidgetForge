package cz.krovak.widgetforge;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.*;
import javax.imageio.ImageIO;
import java.io.File;
public class Preview extends Panel {
    Graphics2D g;
    void box(float x,float y,float a,float b,float r,int color){g.setColor(new Color(color));g.fill(new RoundRectangle2D.Float(x,y,a,b,r*2,r*2));}
    void arc(float x,float y,float r,float stroke,float start,float sweep,int color){
        g.setColor(new Color(color));g.setStroke(new BasicStroke(stroke));g.draw(new Arc2D.Float(x-r,y-r,2*r,2*r,-start,-sweep,Arc2D.OPEN));
    }
    void text(String s,float x,float y,float width,float size,int color,boolean bold){
        assert x>=0&&x<w&&y>=0&&y<h&&width>0:s;
        g.setColor(new Color(color));Font font=new Font("SansSerif",bold?1:0,12).deriveFont(size);
        float measured=(float)font.getStringBounds(s,g.getFontRenderContext()).getWidth();
        if(measured>width)font=font.deriveFont(size*width/measured);
        g.setFont(font);g.drawString(s,x,y+font.getSize2D()*.34f);
    }
    String label(int i){return "Kroky|Tep|SpO₂|Vzdálenost|||Spánek|Trénink|Aktivní kcal|Výdej|Patra|Stoupání|Klidový tep|HRV|Dýchání|VO₂ max|Tlak|Glykémie|Teplota|Hmotnost|Výška|Tuk|Beztuková hmota|Voda|Kostní hmota|Pití|Energie|Bílkoviny|Sacharidy|Tuky|Vláknina|Cukry|Ø tep|Min. tep|Max. tep||||||Telefon|Odemknutí|Otevření|Aplikace|Limit|Nejdelší úsek".split("[|]")[i];}
    String value(int i){return "7 453|72|98 %|5,8 km|||7 h 42|36 min|415|1880|12|81|61|49|15|42|119/78|5,1|36,6 °C|76 kg|179|18 %|62|44|3|1,8 l|1520|85|156|44|22|38|74|54|119||||||2 h 15|26|63|12|3 h|28 min".split("[|]")[i];}
    String note(int i){return i==0?"Cíl 10 000":"Dnes";}
    float ratio(int i){return i==0||i==40?.75f:-1;}
    float[] bars(int i){return i==40?new float[]{1,0,0,0,0,0,2,8,7,5,7,3,7,4,3,10,8,6,9,2,0,0,0,0}:new float[]{5,6,3,8,6,9,7};}
    int count(){return 12;}
    String app(int i){return new String[]{"AudioForge","NewsForge","Mapy","Fotky","Kalendář","Pošta","Zprávy","Galerie","Hodiny","Telefon","Kontakty","Počasí"}[i];}
    String durationAt(int i){return (24-i*2)+" min";}
    float fraction(int i){return 1-i/12f;}
    void draw(int i,int width,int height,String path)throws Exception{
        w=width;h=height;
        BufferedImage image=new BufferedImage(w*2,h*2,BufferedImage.TYPE_INT_ARGB);
        g=image.createGraphics();g.scale(2,2);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        fg=0xf5f8ff;sub=0xb3bfd5;fill=0x161b21;track=0x364755;accent=0x53dbc5;alt=0x61bfff;
        g.setPaint(new GradientPaint(0,0,new Color(0x173138),w,h,new Color(0x0d1014)));g.fillRoundRect(0,0,w,h,38,38);
        paint(100+i,Boards.titles[i],Boards.sets[i],"18:42");
        assert cells>=2||i==14;
        g.dispose();if(path!=null)ImageIO.write(image,"png",new File(path));
    }
    public static void main(String[] args)throws Exception{
        for(int i=0;i<21;i++){
            for(int w=2;w<=5;w++)for(int h=1;h<=4;h++)new Preview().draw(i,70*w-12,70*h-16,null);
            new Preview().draw(i,70*Boards.widths[i]-12,70*Boards.heights[i]-16,"res/drawable-nodpi/sample"+i+".png");
        }
        Preview day=new Preview(), phone=new Preview();
        day.draw(0,196,89,"out/health.png");
        phone.draw(20,410,185,"out/phone.png");
        assert day.cells>=4 && phone.appRows>=8;
        System.out.println("336 layouts OK, health="+day.cells+", phone="+phone.appRows);
        for(int i=0;i<21;i++)for(int h=38;h<=310;h+=11){
            Preview v=new Preview();
            v.draw(i,196,h,null);
            float last=0;
            for(float cut:v.cuts){assert cut-last>=10;last=cut;}
            assert v.h-last>=10;
        }
        System.out.println("525 resize checks OK");
    }
}
