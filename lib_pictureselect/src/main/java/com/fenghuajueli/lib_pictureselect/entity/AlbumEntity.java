package com.fenghuajueli.lib_pictureselect.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AlbumEntity {

    private int bucketId;
    private String albumName;
    private int count;
    private List<SelectMediaEntity> selectMediaEntities = new ArrayList<>();

    public AlbumEntity(int bucketId, String albumName) {
        this.bucketId = bucketId;
        this.albumName = albumName;
    }

    public int getBucketId() {
        return bucketId;
    }

    public void setBucketId(int bucketId) {
        this.bucketId = bucketId;
    }

    public String getAlbumName() {
        return albumName;
    }

    public void setAlbumName(String albumName) {
        this.albumName = albumName;
    }

    public int getCount() {
        return selectMediaEntities == null ? 0 : selectMediaEntities.size();
    }

    public void addMedia(SelectMediaEntity selectMediaEntity) {
        selectMediaEntities.add(selectMediaEntity);
    }

    public List<SelectMediaEntity> getSelectMediaEntities() {
        return selectMediaEntities;
    }

    public void setSelectMediaEntities(List<SelectMediaEntity> selectMediaEntities) {
        this.selectMediaEntities = selectMediaEntities;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AlbumEntity that = (AlbumEntity) o;
        return bucketId == that.bucketId &&
                Objects.equals(albumName, that.albumName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bucketId, albumName);
    }
}
