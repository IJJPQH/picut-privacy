package com.fenghuajueli.lib_pictureselect.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Size;

import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * ===============================================
 * Create by kongbaige on 2021/7/29
 * Email 1531603384@qq.com
 * ===============================================
 * 获取缩略图工具类
 * contentResolver.loadThumbnail直接在主线程加载在部分手机上会发生anr，做一下优化
 */
public class LoadThumbnailUtils implements Runnable {

    private static volatile LoadThumbnailUtils instance;

    private LinkedBlockingQueue<SelectMediaEntity> taskQueue = new LinkedBlockingQueue<>();

    private Thread taskQueueThread;


    private Context application;
    private ContentResolver contentResolver;
    private Size imageSize;
    private Handler handler = new Handler();

    public static LoadThumbnailUtils getInstance() {
        if (instance == null) {
            synchronized (LoadThumbnailUtils.class) {
                if (instance == null) {
                    instance = new LoadThumbnailUtils();
                }
            }
        }
        return instance;
    }

    private List<LoadCallBack> loadCallBackList = new ArrayList<>();

    public void setApplication(Context application) {
        this.application = application;
    }

    private LoadThumbnailUtils() {
        if (taskQueueThread == null) {
            taskQueueThread = new Thread(this);
            taskQueueThread.start();
        }
    }


    public void addListener(LoadCallBack loadCallBack){
        loadCallBackList.add(loadCallBack);
    }

    /**
     * 开始获取缩略图
     *
     * @param selectMediaEntity
     */
    public void addToDecodeTask(SelectMediaEntity selectMediaEntity) {
        try {
            if (selectMediaEntity==null) {
                return;
            }
            if (taskQueue.contains(selectMediaEntity)) {
                return;
            }
            taskQueue.put(selectMediaEntity);
        } catch (InterruptedException e) {
            LogUtils.e("添加到队列失败：");
        }
    }

    public void removeListener(){
        if (loadCallBackList!=null) {
            loadCallBackList.clear();
        }
    }

    @Override
    public void run() {
        try {
            //子线程循环进行解析音频数据
            while (true) {
                try {
                    SelectMediaEntity selectMediaEntity = taskQueue.take();
                    if (contentResolver == null) {
                        contentResolver = application.getContentResolver();
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        if (imageSize == null) {
                            imageSize = new Size(300, 300);
                        }
                        Bitmap bitmap = contentResolver.loadThumbnail(Uri.parse(selectMediaEntity.getUri()), imageSize, null);
                        VideoCoverCacheUtils.getInstance().setBitmap(selectMediaEntity.getUri(), bitmap);
                        if (loadCallBackList!=null) {
                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    for (LoadCallBack loadCallBack : loadCallBackList) {
                                        loadCallBack.loadRefresh(selectMediaEntity);
                                    }
                                }
                            });
                        }
                    }
                } catch (Exception e) {
                    LogUtils.e("加载失败：" + e.toString());
                }
            }
        } catch (Exception e) {
            LogUtils.e("线程执行失败：" + e.toString());
        }
    }

    public interface LoadCallBack{

        void loadRefresh(SelectMediaEntity selectMediaEntity);
    }

}
