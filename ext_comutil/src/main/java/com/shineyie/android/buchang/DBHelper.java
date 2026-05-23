package com.shineyie.android.buchang;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "Comutil";// 数据库名

    public static final String TB_BUCHANG = "buchang";// 表明名

    // 操作类型
    public static final int TYPE_ENTER_PAY_PAGE = 1;
    public static final int TYPE_ENTER_SIGNUP = 2;
    public static final int TYPE_PAY_CANCEL = 3;
    public static final int TYPE_PAY_CLICK = 4;
    public static final int TYPE_PAY_SUCCESS = 5;
    public static final int TYPE_SIGNUP_SUCCESS = 6;
    public static final int TYPE_FIRST_OPEN_APP = 7;
    public static final int TYPE_OPEN_APP = 8;

    public DBHelper(Context context, String name, SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 表buchang：id, type, msg_1, msg_2
        db.execSQL("CREATE TABLE " + TB_BUCHANG + " (id INTEGER PRIMARY KEY AUTOINCREMENT, type INTEGER, msg_1 VARCHAR(255), msg_2 VARCHAR(255))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 暂无
    }

    public static DBHelper create(Context context){
        return new DBHelper(context, DBHelper.DB_NAME, null, 1);
    }
}
