package com.shineyie.android.buchang;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.List;

public class BeanDao {

    private SQLiteDatabase db;

    public BeanDao(SQLiteDatabase db) {
        this.db = db;
    }

    public long insert(Bean bean) {
        ContentValues values = new ContentValues();
        values.put("type", bean.type);
        if (!TextUtils.isEmpty(bean.msg_1)) {
            values.put("msg_1", bean.msg_1);
        }
        if (!TextUtils.isEmpty(bean.msg_2)) {
            values.put("msg_2", bean.msg_2);
        }
        return db.insert(DBHelper.TB_BUCHANG, null, values);
    }

    public List<Bean> queryAll() {
        List<Bean> ret = new ArrayList<>();
        Cursor cursor = db.query(DBHelper.TB_BUCHANG, null, null, null, null, null, null);
        while ((cursor.moveToNext())) {
            Bean bean = new Bean();
            bean.id = cursor.getInt(cursor.getColumnIndex("id"));
            bean.type = cursor.getInt(cursor.getColumnIndex("type"));
            try {
                bean.msg_1 = cursor.getString(cursor.getColumnIndex("msg_1"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            try {
                bean.msg_2 = cursor.getString(cursor.getColumnIndex("msg_2"));
            } catch (Exception e) {
                e.printStackTrace();
            }
            ret.add(bean);
        }
        cursor.close();
        return ret;
    }

    public int delete(Bean bean) {
        return db.delete(DBHelper.TB_BUCHANG, "id = ?", new String[]{String.valueOf(bean.id)});
    }
}
