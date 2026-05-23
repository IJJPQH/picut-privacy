package com.fenghuajueli.lib_pictureselect.utils;

import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.load.Options;
import com.bumptech.glide.load.model.ModelLoader;

public class CustomMediaLoader implements ModelLoader<Uri, Bitmap> {


    @Nullable
    @Override
    public LoadData<Bitmap> buildLoadData(@NonNull Uri uri, int width, int height, @NonNull Options options) {
        return null;
    }

    @Override
    public boolean handles(@NonNull Uri uri) {
        return false;
    }


}
