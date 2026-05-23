package com.ll.permission;

import androidx.fragment.app.FragmentActivity;

public class AllowPermissionUseCase {
    public static void useGalleryImages(FragmentActivity activity, String title, String rationale, String rationale2, String tag, String rationale3, Runnable onGranted) {
        if (onGranted != null) onGranted.run();
    }
    public static void useCamera(FragmentActivity activity, String title, String rationale, String rationale2, String tag, String rationale3, Runnable onGranted) {
        if (onGranted != null) onGranted.run();
    }
}
