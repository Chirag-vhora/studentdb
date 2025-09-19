package com.example.project_1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "simpleContact.db";
    private static final int DB_VERSION = 1;
    public DBHelper(Context context) {
        super(context, DB_NAME  , null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE Contacts (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, phone TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS Contacts");
    }

    public void addContact(String name , String phone){
        ContentValues cv = new ContentValues();
        cv.put("name",name);
        cv.put("phone",phone);
        getWritableDatabase().insert("Contacts",null,cv);
    }

    public Cursor getAllContact(){
        return getReadableDatabase().rawQuery("SELECT * FROM Contacts",null);
    }

    public Cursor getContactByName(String name) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM Contacts WHERE name = ?", new String[]{name});
    }
}
