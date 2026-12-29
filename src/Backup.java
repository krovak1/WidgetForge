package cz.krovak.widgetforge;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

public class Backup extends ContentProvider {
    static final String NAME="WidgetForge-nastaveni.properties";
    static final Uri URI=Uri.parse("content://cz.krovak.widgetforge.backup/"+NAME);
    static int[] values(SharedPreferences d){
        int[] v=SettingsFile.defaults.clone();
        for(int i=0;i<v.length;i++)v[i]=d.getInt(SettingsFile.keys[i],v[i]);
        return v;
    }
    static void apply(SharedPreferences d,int[] v){
        SharedPreferences.Editor e=d.edit();
        for(int i=0;i<v.length;i++)e.putInt(SettingsFile.keys[i],v[i]);
        e.apply();
    }
    public boolean onCreate(){return true;}
    public String getType(Uri uri){return "application/octet-stream";}
    public Cursor query(Uri uri,String[] fields,String filter,String[] args,String order){
        if(!URI.equals(uri))return null;
        if(fields==null)fields=new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE};
        MatrixCursor c=new MatrixCursor(fields);
        MatrixCursor.RowBuilder row=c.newRow();
        for(String f:fields){
            if(OpenableColumns.DISPLAY_NAME.equals(f))row.add(NAME);
            else if(OpenableColumns.SIZE.equals(f))row.add(new File(getContext().getCacheDir(),NAME).length());
            else row.add(null);
        }
        return c;
    }
    public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{
        if(!URI.equals(uri)||!"r".equals(mode))throw new FileNotFoundException();
        return ParcelFileDescriptor.open(new File(getContext().getCacheDir(),NAME),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
    public int delete(Uri u,String f,String[] a){throw new UnsupportedOperationException();}
    public int update(Uri u,ContentValues v,String f,String[] a){throw new UnsupportedOperationException();}
}
