package com.fenghuajueli.libbasecoreui.utils;

import android.os.Build;

public class BuildSdkUtils {


    public static boolean isAndroidQ(){
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }
}
