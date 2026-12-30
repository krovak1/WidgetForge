package cz.krovak.widgetforge;

/** Shared renderer for launcher and the static, synthetic picker previews. Coordinates in dp. */
abstract class Panel {
    int w,h,fg,sub,accent,alt,track,fill;
    int cells,appRows;
    final java.util.TreeSet<Float> cuts=new java.util.TreeSet<>();
    void split(float y){if(y>=12&&y<=h-12)cuts.add(y);}
    // Keep the main reading and user-defined sequence stable. Promote available secondary readings.
    int[] prioritize(int[] source,int variant){
        if(variant==19||source.length<3)return source;
        int[] out=source.clone();
        int at=1;
        for(int pass=0;pass<2;pass++)for(int j=1;j<source.length;j++){
            boolean missing="—".equals(value(source[j]));
            if(missing==(pass==1))out[at++]=source[j];
        }
        return out;
    }
    String screenValue;
    boolean drawRefresh=true;
    abstract void box(float x,float y,float width,float height,float r,int color);
    abstract void arc(float x,float y,float radius,float stroke,float start,float sweep,int color);
    abstract void text(String s,float x,float y,float width,float size,int color,boolean bold);
    abstract String label(int i);
    abstract String value(int i);
    abstract String note(int i);
    abstract float ratio(int i);
    abstract float[] bars(int i);
    abstract int count();
    abstract String app(int i);
    abstract String durationAt(int i);
    abstract float fraction(int i);

    void paint(int type,String title,int[] ids,String stamp){
        int variant=type==5?14:type==4?0:type-100;
        float pad=w<155?6:9;
        float width=w-pad*2;
        boolean header=h>=120 && w>=120;
        boolean footer=h>=150 && w>=138;
        float top=header?24:3,end=h-(footer?22:3);
        boolean combined=variant==20||variant==14;
        if(header&&!combined){
            text(title,pad,14,width-(w>200?62:0),14,fg,true);
            split(top);
            if(w>200&&!footer)text(stamp,w-pad-44,14,44,11,sub,false);
        }
        if(footer){
            split(end);
            String summary=stamp;
            if(combined&&count()>0&&width>=222)summary+="   •   "+value(43)+" aplikací   •   "+value(42)+" otevření";
            text(summary,pad+3,h-12,width-38,11,sub,false);
            if(drawRefresh){
            arc(w-pad-11,h-15,6,1.6f,-52,292,fg);
            box(w-pad-9,h-22,5,2,1,fg);
            box(w-pad-6,h-25,2,5,1,fg);
            }
        }
        if(combined){
            cells=2;
            if(h<66){
                float half=width*.47f;
                text("Obrazovka",pad,h*.28f,half,11,sub,false);
                text(displayTime(),pad,h*.66f,half,18,fg,true);
                box(pad+width*.5f,9,1,h-18,1,track);
                float left=pad+width*.55f;
                text(count()>0?app(0):"Aplikace",left,h*.28f,width*.45f,11,sub,false);
                text(count()>0?durationAt(0):"—",left,h*.66f,width*.45f,16,accent,true);
                return;
            }
            float head=Math.min(48,end*.38f);
            boolean wide=w>=210;
            text(wide?"Čas u obrazovky":"Obrazovka",pad,head*.27f,width*.74f,Math.min(14,head*.3f),sub,false);
            text(displayTime(),pad,head*.72f,width*(wide?.57f:1),Math.min(29,head*.55f),fg,true);
            if(wide){
                float x=pad+width*.63f;
                text(value(41)+" odemknutí",x,head*.27f,width*.37f,11,accent,false);
                float[] stats=bars(40);
                float peak=1;for(float v:stats)peak=Math.max(peak,v);
                float slot=width*.37f/stats.length;
                for(int j=0;j<stats.length;j++){
                    float bh=2+head*.36f*stats[j]/peak;
                    box(x+j*slot,head*.87f-bh,slot*.68f,bh,1,stats[j]>0?alt:track);
                }
            }
            box(pad,head+3,width,.7f,0,track);
            split(head+4);
            list(pad,head+4,width,end-head-4);
            return;
        }
        ids=prioritize(ids,variant);
        boolean trend=variant>=11&&variant<=13||variant==16;
        if(trend && end-top>=72){
            float bh=Math.min(95,Math.max(33,(end-top)*.4f));
            split(end-bh);
            graph(bars(ids[0]),pad,end-bh,width,bh);
            end-=bh+3;
        }
        if(variant==18 && end-top>=101){
            float bh=(end-top)*.45f;
            split(end-bh);
            list(pad,end-bh,width,bh);
            end-=bh+4;
        }
        float room=end-top;
        int cols=Math.max(2,Math.min(5,(int)(width/65)));
        int rows=Math.max(1,(int)(room/36));
        if(cols==2&&width>=172&&room<72)cols=3;
        // A wide, shallow widget can show two ranks of readings without a title row.
        if(ids.length<=rows*cols&&rows>1){
            int minCols=(ids.length+rows-1)/rows;
            cols=Math.min(cols,Math.max(minCols,Math.min(cols,(ids.length+1)/2)));
        }
        int n=Math.min(ids.length,cols*rows);
        cols=Math.min(cols,n);
        if(n==4&&cols==3&&rows>=2)cols=2;
        int lines=(n+cols-1)/cols;
        float ch=room/lines;
        cells=n;
        for(int k=0;k<n;k++){
            int row=k/cols,col=k%cols;
            if(row>0&&col==0)split(top+row*ch);
            int local=Math.min(cols,n-row*cols);
            float cw=width/local;
            cell(ids[k],pad+col*cw,top+row*ch,cw,ch,k);
        }
    }
    void cell(int id,float x,float y,float cw,float ch,int k){
        int tint=k%2==0?accent:alt;
        float a=cw<72?2:4;
        float left=x+a,space=cw-2*a;
        if(x>w*.2f)box(x,y+ch*.17f,.7f,ch*.66f,.4f,track);
        float rate=ratio(id);
        boolean ring=rate>=0&&cw>136&&ch>=68;
        if(ring){
            float r=Math.min(26,Math.min(ch*.29f,cw*.13f));
            float cx=x+cw-r-11,cy=y+ch/2;
            arc(cx,cy,r,4,-90,360,track);
            arc(cx,cy,r,4,-90,Math.min(1,rate)*360,tint);
            text(Math.round(rate*100)+"%",cx-r+4,cy,2*r-6,11,fg,true);
            space-=2*r+12;
        }
        boolean details=ch>=59;
        float fs=Math.min(13,Math.min(ch*.25f,Math.max(10,cw*.14f)));
        text(label(id),left,y+ch*(details?.22f:.285f),space,fs,sub,false);
        text(value(id),left,y+ch*(details?.51f:.68f),space,Math.min(35,Math.min(ch*(details?.35f:.41f),cw*.31f)),k==0?accent:fg,true);
        if(details)text(note(id),left,y+ch*.78f,space,Math.min(13,ch*.15f),sub,false);
        if(rate>=0&&!ring&&ch>=50){
            box(left,y+ch-6,space,2,1,track);
            box(left,y+ch-6,space*Math.min(1,rate),2,1,tint);
        }
    }
    void graph(float[] data,float x,float y,float width,float height){
        float max=1;
        for(float v:data)max=Math.max(max,v);
        float slot=width/data.length;
        String[] days={"Po","Út","St","Čt","Pá","So","Ne"};
        int first=java.time.LocalDate.now().getDayOfWeek().getValue()%7;
        for(int j=0;j<data.length;j++){
            float mid=x+slot*(j+.5f),bw=Math.min(20,slot*.62f),space=height-18;
            box(mid-bw/2,y+2,bw,space,bw/3,track);
            float v=space*data[j]/max;
            if(v>0)box(mid-bw/2,y+2+space-v,bw,v,bw/3,j==data.length-1?alt:accent);
            if(data.length==7||j%4==0)
                text(data.length==7?days[(first+j)%7]:""+j,mid-5,y+height-7,16,10,sub,false);
        }
    }
    String displayTime(){return "2 h 36 min";}
    void icon(int i,float x,float y,float size){
        int[] shades={0xFF6950BC,0xFF0D9589,0xFF2475BF,0xFFDC6545,0xFFB5597A};
        box(x,y,size,size,size*.32f,shades[i%5]);
        String s=app(i);
        text(s.isEmpty()?"·":s.substring(0,1),x+size*.29f,y+size*.5f,size*.65f,size*.55f,0xffffffff,true);
    }
    void list(float x,float y,float width,float height){
        int capacity=Math.max(1,(int)(height/24));
        int columns=width>=328 && count()>capacity?2:1;
        int n=Math.min(count(),capacity*columns);
        appRows=n;
        if(n==0){text(note(40),x,y+height/2,width,14,sub,true);return;}
        int rows=(n+columns-1)/columns;
        float step=height/rows;
        float colWidth=(width-(columns-1)*14)/columns;
        for(int i=0;i<n;i++){
            int row=i%rows;
            if(row>0)split(y+step*row);
            float left=x+(i/rows)*(colWidth+14);
            float mid=y+step*(row+.5f),size=Math.min(31,step*.76f);
            float offset=colWidth>132?size+6:0;
            if(offset>0)icon(i,left,mid-size/2,size);
            float right=colWidth-Math.min(69,colWidth*.37f);
            boolean bars=colWidth>=210;
            float reserve=bars?colWidth*.24f:0;
            text(app(i),left+offset,mid,right-reserve-offset-4,Math.min(16,step*.56f),fg,false);
            if(bars){
                float span=reserve-12;
                box(left+right-reserve,mid-2,span,4,2,track);
                box(left+right-reserve,mid-2,span*fraction(i),4,2,i==0?accent:alt);
            }
            text(durationAt(i),left+right,mid,colWidth-right,Math.min(14,step*.54f),fg,true);
        }
    }
}
