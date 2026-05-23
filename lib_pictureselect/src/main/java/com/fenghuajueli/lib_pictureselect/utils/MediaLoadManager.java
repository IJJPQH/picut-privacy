package com.fenghuajueli.lib_pictureselect.utils;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.text.TextUtils;

import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.constants.MediaType;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 加载媒体文件的管理类
 */
public class MediaLoadManager {

    private static final String NOT_GIF_UNKNOWN = "!='image/*'";
    private static final String NOT_GIF = "!='image/gif' AND " + MediaStore.MediaColumns.MIME_TYPE + NOT_GIF_UNKNOWN;
    private static final String HAVE_GIF = MediaStore.MediaColumns.MIME_TYPE + NOT_GIF_UNKNOWN;

    private static final String GIF_SEL = MediaStore.MediaColumns.MIME_TYPE + "=='image/gif'";

    private static String[] Q_PROJECTION = new String[]{
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DURATION,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.WIDTH,
            MediaStore.Files.FileColumns.HEIGHT,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATE_ADDED,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.BUCKET_ID,
            MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
            MediaStore.Files.FileColumns.RELATIVE_PATH
    };

    private static String[] PROJECTION = new String[]{
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.DURATION,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.WIDTH,
            MediaStore.Files.FileColumns.HEIGHT,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DATE_ADDED,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.BUCKET_ID,
            MediaStore.Files.FileColumns.BUCKET_DISPLAY_NAME,
    };

    /**
     * Get pictures or videos
     */
    private static final String[] SELECTION_ALL_ARGS = {
            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE),
            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO),
    };


    private static final String[] SELECTION_VIDEO_ARGS = {
            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO)
    };


    private static final String[] SELECTION_IMAGE_ARGS = {
            String.valueOf(MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE)
    };

    /**
     * All mode conditions
     * 图片排除掉gif
     *
     * @return
     */
    private static String getSelectionArgsForAllMediaCondition(PhotoConfig.Mode mode) {
        if (mode == PhotoConfig.Mode.PHOTO) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " +
                    MediaStore.MediaColumns.MIME_TYPE + NOT_GIF + ") AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        if (mode == PhotoConfig.Mode.GIF) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " +
                    GIF_SEL + ") AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        if (mode == PhotoConfig.Mode.VIDEO) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + MediaStore.Video.VideoColumns.DURATION + ">=500 ) " + " AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        return "(" + "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + MediaStore.MediaColumns.MIME_TYPE + NOT_GIF + ")"
                + " OR  (" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + MediaStore.Video.VideoColumns.DURATION + ">=500 ) " + ")"
                + " AND " + MediaStore.MediaColumns.SIZE + ">0";
    }


    private static String[] getSelectionArgs(PhotoConfig.Mode mode) {
        if (mode == PhotoConfig.Mode.PHOTO) {
            return SELECTION_IMAGE_ARGS;
        }
        if (mode == PhotoConfig.Mode.GIF) {
            return SELECTION_IMAGE_ARGS;
        }
        if (mode == PhotoConfig.Mode.VIDEO) {
            return SELECTION_VIDEO_ARGS;
        }
        return SELECTION_ALL_ARGS;
    }

    private static boolean isAndroidQ() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    public static List<SelectMediaEntity> loadAllMediaData(Context context, PhotoConfig.Mode mode) {
        return loadAllMediaData(context, false, mode);
    }


    /**
     * 加载所有的媒体数据
     *
     * @param context
     * @param hasGif  图片是否包含gif
     * @param mode
     * @return
     */
    public static List<SelectMediaEntity> loadAllMediaData(Context context, boolean hasGif, PhotoConfig.Mode mode) {
        List<SelectMediaEntity> selectMediaEntities = new ArrayList<>();
        Cursor cursor = null;
        try {
            ContentResolver cr = context.getContentResolver();
            Uri uri = MediaStore.Files.getContentUri("external");
            String sortOrder = MediaStore.Files.FileColumns._ID + " DESC";
            String selection = hasGif ? getSelectionArgsForAllMediaConditionContainsGif(mode) : getSelectionArgsForAllMediaCondition(mode);
            cursor = cr.query(uri, isAndroidQ() ? Q_PROJECTION : PROJECTION, selection, getSelectionArgs(mode), sortOrder);
            if (cursor != null) {
                int data_path_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[0]);
                int duration_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[1]);
                int nameIndex = cursor.getColumnIndexOrThrow(Q_PROJECTION[2]);
                int mime_type_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[3]);
                int width_Index = cursor.getColumnIndexOrThrow(Q_PROJECTION[4]);
                int height_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[5]);
                int size_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[6]);
                int id_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[7]);
                int addTimeIndex = cursor.getColumnIndexOrThrow(Q_PROJECTION[8]);
                int modifyTimeIndex = cursor.getColumnIndexOrThrow(Q_PROJECTION[9]);
                int bucketIdIndex = cursor.getColumnIndexOrThrow(Q_PROJECTION[10]);
                int titleIndex = cursor.getColumnIndexOrThrow(Q_PROJECTION[11]);
                int relative_path_index = -1;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    relative_path_index = cursor.getColumnIndexOrThrow(Q_PROJECTION[12]);
                }
                while (cursor.moveToNext()) {
                    try {
                        String filePath = cursor.getString(data_path_index);
                        String fileName = cursor.getString(nameIndex);
                        long duration = cursor.getLong(duration_index);
                        String relativePath = filePath;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            if (relative_path_index != -1) {
                                relativePath = cursor.getString(relative_path_index);
                            }
                        }
                        String mimeType = cursor.getString(mime_type_index);
                        int width = cursor.getInt(width_Index);
                        int height = cursor.getInt(height_index);
                        long size = cursor.getInt(size_index);
                        int id = cursor.getInt(id_index);
                        long addTime = cursor.getLong(addTimeIndex);
                        long modifyTime = cursor.getLong(modifyTimeIndex);
                        String albumName = "未知";
                        if (titleIndex != -1) {
                            albumName = cursor.getString(titleIndex);
                            if (TextUtils.isEmpty(albumName)) {
                                albumName = "未知";
                            }
                        }
                        int bucketId = -9999;
                        if (bucketIdIndex != -1) {
                            bucketId = cursor.getInt(bucketIdIndex);
                        }
                        SelectMediaEntity selectMediaEntity;
                        if (mimeType.startsWith("video")) {
                            Uri contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id);
                            selectMediaEntity = new SelectMediaEntity(contentUri.toString(), relativePath, filePath, mimeType, duration, fileName, size, width, height);
                            selectMediaEntity.setType(MediaType.Type.VIDEO);
                        } else {
                            Uri contentUri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id);
                            selectMediaEntity = new SelectMediaEntity(contentUri.toString(), relativePath, filePath, mimeType, duration, fileName, size, width, height);
                            selectMediaEntity.setType(MediaType.Type.IMAGE);
                        }
                        selectMediaEntity.setBucketId(bucketId);
                        selectMediaEntity.setAlbumName(albumName);
                        selectMediaEntity.setAddTime(addTime);
                        selectMediaEntity.setModifyTime(modifyTime);
                        selectMediaEntities.add(selectMediaEntity);
                    } catch (Exception e) {
                        LogUtils.e("读取cursor失败：" + e.toString());
                        e.printStackTrace();
                    }
                }
            }
            if (cursor != null) {
                cursor.close();
                cursor = null;
            }
        } catch (Exception e) {
            LogUtils.e("扫描异常：" + e.toString());
        } finally {
            if (cursor != null) {
                cursor.close();
                cursor = null;
            }
        }
        return selectMediaEntities;
    }

    /**
     * 获取所有的图片和视频  图片包含gif
     *
     * @param mode
     * @return
     */
    private static String getSelectionArgsForAllMediaConditionContainsGif(PhotoConfig.Mode mode) {
        if (mode == PhotoConfig.Mode.PHOTO) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " +
                    MediaStore.MediaColumns.MIME_TYPE + NOT_GIF + ") AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        if (mode == PhotoConfig.Mode.GIF) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " +
                    GIF_SEL + ") AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        if (mode == PhotoConfig.Mode.VIDEO) {
            return "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + MediaStore.Video.VideoColumns.DURATION + ">=500 ) " + " AND " + MediaStore.MediaColumns.SIZE + ">0";
        }
        return "(" + "(" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + HAVE_GIF + ")"
                + " OR  (" + MediaStore.Files.FileColumns.MEDIA_TYPE + "=? AND " + MediaStore.Video.VideoColumns.DURATION + ">=500 ) " + ")"
                + " AND " + MediaStore.MediaColumns.SIZE + ">0";
    }
}
