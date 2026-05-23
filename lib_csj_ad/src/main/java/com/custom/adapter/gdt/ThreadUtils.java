package com.custom.adapter.gdt;

import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadUtils {
    private static volatile ThreadPoolExecutor poolExecutor;
    public static Handler handler = new Handler(Looper.getMainLooper());

    private static void initThreadPool() {
        poolExecutor = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
    }

    public static void runOnThreadPool(Runnable var0) {
        if (poolExecutor == null) {
            initThreadPool();
        }

        poolExecutor.execute(var0);
    }

    public static void runOnUIThread(Runnable var0) {
        handler.post(var0);
    }

    public static <T> Future<T> runOnThreadPool(Callable<T> var0) {
        if (poolExecutor == null) {
            initThreadPool();
        }

        return poolExecutor.submit(var0);
    }
}
