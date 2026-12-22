package com.fanni.maintenance;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class Db extends SQLiteOpenHelper {
    public Db(Context c) { super(c, "fanni.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase d) {
        d.execSQL("CREATE TABLE customers(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,details TEXT)");
        d.execSQL("CREATE TABLE repairs(id INTEGER PRIMARY KEY AUTOINCREMENT,customer_id INTEGER,device TEXT,fault TEXT,notes TEXT,status TEXT,cost TEXT,appointment INTEGER DEFAULT 0)");
    }
    @Override public void onUpgrade(SQLiteDatabase d,int oldV,int newV) {}
    public Cursor customers() { return getReadableDatabase().rawQuery("SELECT id,name,phone,details FROM customers ORDER BY id DESC",null); }
    public long addCustomer(String n,String p,String x) {
        ContentValues v=new ContentValues(); v.put("name",n);v.put("phone",p);v.put("details",x);
        return getWritableDatabase().insert("customers",null,v);
    }
    public Cursor repairs() {
        return getReadableDatabase().rawQuery("SELECT r.id,c.name,r.device,r.fault,r.notes,r.status,r.cost,r.appointment FROM repairs r LEFT JOIN customers c ON c.id=r.customer_id ORDER BY r.id DESC",null);
    }
    public long addRepair(long cid,String device,String fault,String notes,String status,String cost) {
        ContentValues v=new ContentValues();v.put("customer_id",cid);v.put("device",device);v.put("fault",fault);v.put("notes",notes);v.put("status",status);v.put("cost",cost);
        return getWritableDatabase().insert("repairs",null,v);
    }
    public void setAppointment(long id,long time) {
        ContentValues v=new ContentValues();v.put("appointment",time);
        getWritableDatabase().update("repairs",v,"id=?",new String[]{String.valueOf(id)});
    }
    public void deleteRepair(long id) { getWritableDatabase().delete("repairs","id=?",new String[]{String.valueOf(id)}); }
    public void deleteCustomer(long id) { getWritableDatabase().delete("customers","id=?",new String[]{String.valueOf(id)}); }
}
