package cz.krovak.widgetforge;
import java.io.*;
import java.util.Properties;

final class SettingsFile {
    static final String[] keys={"theme","goal","limit","start","sort","hidden","density","opacity","charts"};
    static final int[] defaults={0,10000,180,0,0,0,0,100,1};
    static final int[] min={0,1000,10,0,0,0,0,50,0}, max={6,100000,1440,1,2,31,1,100,1};
    static void write(OutputStream out,int[] values)throws IOException{
        Properties p=new Properties();
        p.setProperty("format","WidgetForge-1");
        for(int i=0;i<keys.length;i++)p.setProperty(keys[i],Integer.toString(values[i]));
        p.store(out,"WidgetForge");
    }
    static int[] read(InputStream input)throws IOException{
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        byte[] chunk=new byte[512];
        for(int n;(n=input.read(chunk))!=-1;){
            if(data.size()+n>8192)throw new IOException();
            data.write(chunk,0,n);
        }
        Properties p=new Properties();
        p.load(new ByteArrayInputStream(data.toByteArray()));
        if(!"WidgetForge-1".equals(p.getProperty("format")))throw new IOException();
        int[] v=new int[keys.length];
        for(int i=0;i<v.length;i++){
            try{v[i]=Integer.parseInt(p.getProperty(keys[i]));}catch(NumberFormatException e){throw new IOException(e);}
            if(v[i]<min[i]||v[i]>max[i])throw new IOException();
        }
        return v;
    }
}
