package com.shineyie.android.base;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Base64;

public class PrefHelper {

    private SharedPreferences mPref;
    private SharedPreferences.Editor mEditor;

    public PrefHelper(Context context, String prefName) {
        mPref = context.getSharedPreferences(prefName, Context.MODE_PRIVATE);
        mEditor = mPref.edit();
    }

    public PrefHelper(SharedPreferences sharedPreferences) {
        mPref = sharedPreferences;
        mEditor = mPref.edit();
    }

    protected static String encode(String value) {
        if (TextUtils.isEmpty(value)) {
            return value;
        }
        return Base64.encodeToString(value.getBytes(), Base64.DEFAULT);
    }

    protected static String decode(String value) {
        if (TextUtils.isEmpty(value)) {
            return value;
        }
        byte[] datas = Base64.decode(value, Base64.DEFAULT);
        return new String(datas);
    }

    public void saveString(String key, String value, boolean encode) {
        if (encode) {
            value = encode(value);
        }
        mEditor.putString(key, value);
        mEditor.apply();
    }

    public void saveString(String key, String value) {
        saveString(key, value, false);
    }

    public String getString(String key, boolean decode) {
        String value = mPref.getString(key, null);
        if (decode) {
            value = decode(value);
        }
        return value;
    }

    public String getString(String key) {
        return getString(key, false);
    }

    public void saveBoolean(String key, boolean value) {
        mEditor.putBoolean(key, value);
        mEditor.apply();
    }

    public boolean getBoolean(String key, boolean defValue) {
        return mPref.getBoolean(key, defValue);
    }
}
