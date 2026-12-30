package cz.krovak.widgetforge;

/** Shared renderer for launcher and the static, synthetic picker previews. Coordinates in dp. */
abstract class Panel {
    int w,h,fg,sub,accent,alt,track,fill;
    int cells;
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
        float pad=w<155?6:10;
        float width=w-pad*2;
        boolean header=h>=97 && w>=120;
        boolean footer=h>=150 && w>=138;
        float top=header?33:4,end=h-(footer?28:4);
        boolean combined=variant==20||variant==14;
        if(header&&!combined){
            text(title,pad,18,width-(w>200?62:0),16,fg,true);
            if(w>200&&!footer)text(stamp,w-pad-44,18,44,11,sub,false);
        }
        if(footer){
            text(stamp,pad+3,h-14,width-32,11,sub,false);
            if(drawRefresh){
            arc(w-pad-11,h-15,6,1.6f,-52,292,fg);
            box(w-pad-9,h-22,5,2,1,fg);
            box(w-pad-6,h-25,2,5,1,fg);
            }
        }
        if(combined){
            cells=2;
            if(h<85){
                float half=width*.47f;
                text("Obrazovka",pad,h*.28f,half,11,sub,false);
                text(displayTime(),pad,h*.66f,half,18,fg,true);
                box(pad+width*.5f,9,1,h-18,1,track);
                float left=pad+width*.55f;
                text(count()>0?app(0):"Aplikace",left,h*.28f,width*.45f,11,sub,false);
                text(count()>0?durationAt(0):"—",left,h*.66f,width*.45f,16,accent,true);
                return;
            }
            float head=Math.min(75,end*.42f);
            boolean wide=w>=210;
            text(wide?"Čas u obrazovky":"Obrazovka",pad,head*.27f,width*.74f,Math.min(14,head*.3f),sub,false);
            text(displayTime(),pad,head*.72f,width*(wide?.57f:1),Math.min(39,head*.59f),fg,true);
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
            list(pad,head+6,width,end-head-6);
            return;
        }
        boolean trend=variant>=11&&variant<=13||variant==16;
        if(trend && end-top>=76){
            float bh=Math.min(105,(end-top)*.48f);
            graph(bars(ids[0]),pad,end-bh,width,bh);
            end-=bh+3;
        }
        if(variant==18 && end-top>=138){
            float bh=(end-top)*.43f;
            list(pad,end-bh,width,bh);
            end-=bh+4;
        }
        if(!trend&&variant!=18&&ids.length>=3&&width>=175&&end-top>=85){
            float bh=Math.min(92,(end-top)*.48f);
            float start=pad;
            float rate=ratio(ids[0]);
            if(rate>=0&&bh>44){
                float r=bh*.34f;
                arc(pad+r+3,top+bh/2,r,4,-90,360,track);
                arc(pad+r+3,top+bh/2,r,4,-90,360*Math.min(1,rate),accent);
                start+=2*r+15;
            }
            float span=w-pad-start;
            text(label(ids[0]),start,top+bh*.23f,span,12,sub,false);
            text(value(ids[0]),start,top+bh*.66f,span*.63f,Math.min(42,bh*.65f),fg,true);
            text(note(ids[0]),start+span*.65f,top+bh*.65f,span*.35f,12,accent,false);
            top+=bh+1;
            box(pad,top,width,.7f,0,track);
            ids=java.util.Arrays.copyOfRange(ids,1,ids.length);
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
        float a=cw<72?2:6;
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
        boolean details=ch>=70;
        float fs=Math.min(13,Math.min(ch*.25f,Math.max(10,cw*.14f)));
        text(label(id),left,y+ch*(details?.22f:.285f),space,fs,sub,false);
        text(value(id),left,y+ch*(details?.51f:.68f),space,Math.min(40,Math.min(ch*.43f,cw*.32f)),k==0?accent:fg,true);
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
    String displayTime(){return "2 h 36 min";}
    void icon(int i,float x,float y,float size){
        int[] shades={0xFF6950BC,0xFF0D9589,0xFF2475BF,0xFFDC6545,0xFFB5597A};
        box(x,y,size,size,size*.32f,shades[i%5]);
        String s=app(i);
        text(s.isEmpty()?"·":s.substring(0,1),x+size*.29f,y+size*.5f,size*.65f,size*.55f,0xffffffff,true);
    }
    void list(float x,float y,float width,float height){
        int n=Math.min(count(),Math.max(1,(int)(height/29)));
        if(n==0){text(note(40),x,y+height/2,width,14,sub,true);return;}
        float step=Math.min(60,height/n);
        for(int i=0;i<n;i++){
            float mid=y+step*(i+.5f),size=Math.min(36,step*.78f);
            float offset=width>132?size+9:0;
            if(offset>0)icon(i,x,mid-size/2,size);
            float right=width*.72f;
            boolean bars=width>=210;
            text(app(i),x+offset,mid,(bars?width*.50f:width*.61f)-offset-3,16,fg,false);
            if(bars){
                float span=width*.18f;
                box(x+width*.51f,mid-2,span,4,2,track);
                box(x+width*.51f,mid-2,span*fraction(i),4,2,i==0?accent:alt);
            }else right=width*.63f;
            text(durationAt(i),x+right,mid,width-right,15,fg,true);
        }
    }
}
