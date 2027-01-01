package com.example.invnetoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;


public class InventoryDatabase extends SQLiteOpenHelper {
    private ArrayList<InventoryList> service;

    public InventoryDatabase(Context context){
        super(context, "inventory.db", null, 2);

    }

    @Override
    public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE inventory(_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, materialId TEXT, quantity INTEGER)");
        db.execSQL("CREATE TABLE users(userName TEXT PRIMARY KEY NOT NULL, password_hash TEXT NOT NULL)");
    }

    @Override

    public void onUpgrade(SQLiteDatabase db, int oldV, int newV){
        // Add the ID column without deleting saved data.
        if(oldV < 2){
            db.execSQL("ALTER TABLE inventory ADD COLUMN materialId TEXT");
        }

    }
    public long addItem(String name, String materialId, int quantity){
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("materialId", materialId);
        values.put("quantity", quantity);
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("inventory", null, values);
    }
    public boolean updateItem(long rowId, String name, String materialId, int quantity){
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("materialId", materialId);
        values.put("quantity", quantity);

        int count = getWritableDatabase().update("inventory", values, "_id = ?",
                new String[]{Long.toString(rowId)});
        return count > 0;
    }
    public long addAccount(String userName, String passwordHash){
        ContentValues values = new ContentValues();
        values.put("userName", userName);
        values.put("password_hash", passwordHash);
        SQLiteDatabase db = getWritableDatabase();
        return db.insert("users", null, values);
    }

    public String getPasswordHash(String userName){
        String sql = "SELECT password_hash FROM users WHERE userName = ?";
        String[] args = {userName};
        try(Cursor result = getReadableDatabase().rawQuery(sql, args)){
            if(result.moveToFirst()){
                return result.getString(0);
            }
            return null;
        }


    }
    public ArrayList<InventoryList> getInventory(){
        String sql = "SELECT _id, name, materialId, quantity FROM inventory";
        service = new ArrayList<InventoryList>();
        try(Cursor rows = getReadableDatabase().rawQuery(sql, null)){
            while(rows.moveToNext()){
                InventoryList item = new InventoryList(rows.getLong(0),rows.getString(1),rows.getString(2)
                        ,rows.getInt(3));
                service.add(item);

            }
        }
        return service;
    }

    public boolean deleteItem(long id){
        int count = getWritableDatabase().delete("inventory", "_id = ?",
                new String[]{Long.toString(id)});
        return count > 0;
    }
    public int clearAllItems(){
        return getWritableDatabase().delete("inventory", null, null);
    }
}
