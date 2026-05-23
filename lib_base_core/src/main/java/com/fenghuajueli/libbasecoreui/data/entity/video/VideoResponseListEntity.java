package com.fenghuajueli.libbasecoreui.data.entity.video;


import java.util.List;

/**
 * 视频列表返回实体
 */
public class VideoResponseListEntity {

    private int total;
    private List<VideoInfoEntity> search_lists;

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public List<VideoInfoEntity> getSearch_lists() {
        return search_lists;
    }

    public void setSearch_lists(List<VideoInfoEntity> search_lists) {
        this.search_lists = search_lists;
    }

}
