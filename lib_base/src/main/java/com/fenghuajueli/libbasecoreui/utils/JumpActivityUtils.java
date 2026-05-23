package com.fenghuajueli.libbasecoreui.utils;

import android.content.Context;
import android.content.Intent;

import com.fenghuajueli.libbasecoreui.ui.AboutUsActivity;

public class JumpActivityUtils {

    public static void goNormalActivity(Context context, Class classes) {
        Intent intent = new Intent(context, classes);
        context.startActivity(intent);
    }


    public static void goAboutUsActivity(Context context) {
        Intent intent = new Intent(context, AboutUsActivity.class);
        context.startActivity(intent);
    }

}
