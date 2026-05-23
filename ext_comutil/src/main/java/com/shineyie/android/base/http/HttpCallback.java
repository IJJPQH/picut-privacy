package com.shineyie.android.base.http;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;
import java.io.InputStream;

import okhttp3.Call;
import okhttp3.Response;

/**
 * Created by dave on 2019/1/11.
 */

public abstract class HttpCallback<T> {

    protected abstract void onFailure(Call call, IOException e);

    protected abstract void onResponse(Call call, T obj);

    protected abstract T parseResponse(Response response);

    public void onError(Call call, IOException e) {
        onFailure(call, e);
    }

    public void onSuccess(Call call, Response response) {
        T obj = parseResponse(response);
        onResponse(call, obj);
    }

    public static abstract class HttpStringResponse extends HttpCallback<String> {

        @Override
        protected String parseResponse(Response response) {
            try {
                return response.body().string();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return null;
        }
    }

    public static abstract class HttpBitmapResponse extends HttpCallback<Bitmap> {

        @Override
        protected Bitmap parseResponse(Response response) {
            try {
                InputStream is = response.body().byteStream();
                return BitmapFactory.decodeStream(is);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

    }
}
