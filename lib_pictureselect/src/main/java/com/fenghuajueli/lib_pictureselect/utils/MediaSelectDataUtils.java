package com.fenghuajueli.lib_pictureselect.utils;

import com.blankj.utilcode.util.LogUtils;
import com.blankj.utilcode.util.StringUtils;
import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.entity.AlbumEntity;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.interfaces.OnRefreshSelectListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MediaSelectDataUtils {

    public static List<SelectMediaEntity> allSelectMediaEntityList = new ArrayList<>();//所有的媒体列表

    public static List<SelectMediaEntity> originAllMediaEntityList = new ArrayList<>();//所有的媒体列表

    public static List<SelectMediaEntity> videoSelectMediaEntityList = new ArrayList<>();//视频的列表

    public static List<SelectMediaEntity> imageSelectMediaEntityList = new ArrayList<>();//图片的列表

    public static List<SelectMediaEntity> alreadySelectMediaEntityList = new ArrayList<>();//已经选中的列表

    public static List<AlbumEntity> albumEntityList = new ArrayList<>();

    /**
     * 刷新素材库的接口
     */
    public static List<OnRefreshSelectListener> onRefreshSelectListenerList = new ArrayList<>();

    /**
     * 塑材库存放的数据 key为分类id
     */
    public static Map<Integer, List<SelectMediaEntity>> materialLibMap = new HashMap<>();


    private static AlbumEntity albumEntity;

    /**
     * 将所有数据进行分组
     */
    public static void handlerAlbumData() {
        for (SelectMediaEntity selectMediaEntity : originAllMediaEntityList) {
            albumEntity = new AlbumEntity(selectMediaEntity.getBucketId(), selectMediaEntity.getAlbumName());
            if (albumEntityList.contains(albumEntity)) {
                int index = albumEntityList.indexOf(albumEntity);
                AlbumEntity current = albumEntityList.get(index);
                current.addMedia(selectMediaEntity);
            } else {
                albumEntity.addMedia(selectMediaEntity);
                albumEntityList.add(albumEntity);
            }
        }
        albumEntity = new AlbumEntity(100000, StringUtils.getString(R.string.select_tab_all));
        albumEntity.setSelectMediaEntities(originAllMediaEntityList);
        albumEntityList.add(0, albumEntity);
    }

    public static void clearAll() {
        imageSelectMediaEntityList.clear();
        videoSelectMediaEntityList.clear();
        alreadySelectMediaEntityList.clear();
        allSelectMediaEntityList.clear();
        originAllMediaEntityList.clear();
        albumEntityList.clear();
        materialLibMap.clear();
        onRefreshSelectListenerList.clear();
    }
}
