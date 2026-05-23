package com.fenghuajueli.libbasecoreui.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class MmkvUtils {
    private static SharedPreferences sp;
    public static void init(Context ctx) { sp = ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE); }
    public static String decodeString(String k, String d) { return sp != null ? sp.getString(k, d) : d; }
    public static void encode(String k, String v) { if (sp != null) sp.edit().putString(k, v).apply(); }
    public static boolean decodeBool(String k, boolean d) { return sp != null ? sp.getBoolean(k, d) : d; }
    public static void encode(String k, boolean v) { if (sp != null) sp.edit().putBoolean(k, v).apply(); }
    public static int decodeInt(String k, int d) { return sp != null ? sp.getInt(k, d) : d; }
    public static void encode(String k, int v) { if (sp != null) sp.edit().putInt(k, v).apply(); }
    public static long decodeLong(String k, long d) { return sp != null ? sp.getLong(k, d) : d; }
    public static void encode(String k, long v) { if (sp != null) sp.edit().putLong(k, v).apply(); }
}
