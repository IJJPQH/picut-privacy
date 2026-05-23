package com.shineyie.android.statistic;

import android.content.Context;

import com.shineyie.android.base.PrefHelper;

class StatisticPrefHelper extends PrefHelper {

    private static final String PREF_NAME = "statis";
    private static StatisticPrefHelper instance;

    private StatisticPrefHelper(Context context) {
        super(context, PREF_NAME);
    }

    public synchronized static StatisticPrefHelper getInstance(Context context) {
        if (instance == null) {
            instance = new StatisticPrefHelper(context);
        }
        return instance;
    }

    public String getAccessKey() {
        return getString(Key.ACCESS_KEY, true);
    }

    public void saveAccessKey(String accessKey) {
        saveString(Key.ACCESS_KEY, accessKey, true);
    }

    public String getSecretKey() {
        return getString(Key.SECRET_KEY, true);
    }

    public void saveSecretKey(String secretKey) {
        saveString(Key.SECRET_KEY, secretKey, true);
    }

    public boolean firstOpenApp() {
        return getBoolean(Key.FIRST_OPEN_APP, true);
    }

    public void setFirstOpenApp(boolean value) {
        saveBoolean(Key.FIRST_OPEN_APP, value);
    }

    private interface Key {

        String ACCESS_KEY = "access_key";

        String SECRET_KEY = "secret_key";

        String FIRST_OPEN_APP = "first_open_app";

    }

}
