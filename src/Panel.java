package cz.krovak.widgetforge;

/** Shared renderer for launcher and the static, synthetic picker previews. Coordinates in dp. */
abstract class Panel {
    int w,h,fg,sub,accent,alt,track,fill;
    int cells;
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
        float pad=w<155?6:10;
        float width=w-pad*2;
        boolean header=h>=97 && w>=120;
        boolean footer=h>=150 && w>=138;
        float top=header?33:4,end=h-(footer?28:4);
        if(header){
            box(pad,11,4,13,2,accent);
            text(title,pad+10,17,width-35,15,fg,true);
            box(w-pad-19,8,19,19,6,accent);
            text("W",w-pad-15,17,13,11,fill,true);
        }
        if(footer){
            text(stamp,pad+3,h-14,width-32,11,sub,false);
            if(drawRefresh){
            arc(w-pad-11,h-15,6,1.6f,-52,292,fg);
            box(w-pad-9,h-22,5,2,1,fg);
            box(w-pad-6,h-25,2,5,1,fg);
            }
        }
        if(variant==14){
            list(pad,top,width,end-top);
            return;
        }
        boolean trend=variant>=11&&variant<=13||variant==16;
        if(trend && end-top>=84){
            float bh=Math.min(105,(end-top)*.48f);
            graph(bars(ids[0]),pad,end-bh,width,bh);
            end-=bh+3;
        }
        if(variant==18 && end-top>=138){
            float bh=(end-top)*.43f;
            list(pad,end-bh,width,bh);
            end-=bh+4;
        }
        float room=end-top;
        int cols=Math.max(2,Math.min(4,(int)(width/82)));
        int rows=Math.max(1,(int)(room/46));
        if(room<82 && width>=190 && width<260)cols=3;
        if(room>=83&&room<92)rows=2;
        int n=Math.min(ids.length,cols*rows);
        cols=Math.min(cols,n);
        if(n==4&&cols==3&&rows>=2)cols=2;
        int lines=(n+cols-1)/cols;
        float ch=room/lines;
        cells=n;
        for(int k=0;k<n;k++){
            int row=k/cols,col=k%cols;
            int local=Math.min(cols,n-row*cols);
            float cw=width/local;
            cell(ids[k],pad+col*cw,top+row*ch,cw,ch,k);
        }
    }
    void cell(int id,float x,float y,float cw,float ch,int k){
        int tint=k%2==0?accent:alt;
        float a=cw<72?3:7;
        float left=x+a,space=cw-2*a;
        box(x+1.5f,y+1.5f,cw-3,ch-3,Math.min(13,ch/4),fill);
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
        boolean details=ch>=70;
        float fs=Math.min(15,Math.min(ch*.25f,Math.max(10,cw*.14f)));
        text(label(id),left,y+ch*(details?.22f:.285f),space,fs,tint,true);
        text(value(id),left,y+ch*(details?.51f:.68f),space,Math.min(42,Math.min(ch*.36f,cw*.29f)),fg,true);
        if(details)text(note(id),left,y+ch*.78f,space,Math.min(13,ch*.15f),sub,false);
        if(rate>=0&&!ring&&ch>=54){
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
    void list(float x,float y,float width,float height){
        int n=Math.min(count(),Math.max(1,(int)(height/31)));
        if(n==0){text(note(40),x,y+height/2,width,14,sub,true);return;}
        float step=Math.min(60,height/n);
        for(int i=0;i<n;i++){
            int color=i%2==0?accent:alt;
            float mid=y+step*(i+.4f),offset=width>172?27:0;
            if(offset>0){
                box(x,mid-10,21,21,7,fill);
                text(""+(i+1),x+6,mid,14,12,color,true);
            }
            text(app(i),x+offset,mid,width*.61f-offset-4,14,fg,true);
            text(durationAt(i),x+width*.62f,mid,width*.38f,13,color,true);
            box(x+offset,mid+step*.36f,width-offset,3,2,track);
            box(x+offset,mid+step*.36f,(width-offset)*fraction(i),3,2,color);
        }
    }
}
