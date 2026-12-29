package cz.krovak.widgetforge;
import java.io.*;
import java.util.Arrays;

public class SettingsTest {
    static void reject(byte[] data)throws Exception {
        try { SettingsFile.read(new ByteArrayInputStream(data));throw new AssertionError(); }
        catch(IOException expected){}
    }
    public static void main(String[] args)throws Exception{
        for(int i=0;i<7;i++){
            int[] values={i,7500,240,1,2,23,1,65,0};
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            SettingsFile.write(out,values);
            assert Arrays.equals(values,SettingsFile.read(new ByteArrayInputStream(out.toByteArray())));
            reject(out.toString("UTF-8").replace("goal=7500","goal=0").getBytes("UTF-8"));
            reject(out.toString("UTF-8").replace("WidgetForge-1","unknown").getBytes("UTF-8"));
        }
        reject(new byte[8193]);reject(new byte[0]);
        System.out.println("Settings OK");
    }
}
