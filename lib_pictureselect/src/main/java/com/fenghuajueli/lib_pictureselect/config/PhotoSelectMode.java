package com.fenghuajueli.lib_pictureselect.config;

import android.content.Intent;

import androidx.annotation.DrawableRes;

import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.PhotoSelectorBuilder;
import com.fenghuajueli.lib_pictureselect.activity.PictureSelectActivity;
import com.fenghuajueli.lib_pictureselect.interfaces.OnSelectResultListener;

import java.util.List;

public class PhotoSelectMode {

    private PhotoConfig photoConfig;
    private PhotoSelectorBuilder photoSelectorBuilder;

    public PhotoSelectMode(PhotoConfig.Mode mode, PhotoSelectorBuilder photoSelectorBuilder) {
        this.photoConfig = PhotoConfig.getInstance(true);
        this.photoConfig.setMode(mode);
        this.photoSelectorBuilder = photoSelectorBuilder;
    }

    public PhotoSelectMode maxCount(int maxCount) {
        photoConfig.setMaxCount(maxCount);
        return this;
    }

    public PhotoSelectMode minCount(int minCount) {
        photoConfig.setMinCount(minCount);
        return this;
    }

    public PhotoSelectMode importBtnBg(int res) {
        photoConfig.setBtnImportBg(res);
        return this;
    }

    public PhotoSelectMode imgSelectorCover(int res) {
        photoConfig.setImgSelectorCover(res);
        return this;
    }

    public PhotoSelectMode importBtnText(String text) {
        photoConfig.setBtnImportText(text);
        return this;
    }

    public PhotoSelectMode importBtnTextColor(int color) {
        photoConfig.setBtnImportTextColor(color);
        return this;
    }

    public PhotoSelectMode importBtnTextSelColor(int color) {
        photoConfig.setBtnImportTextSelColor(color);
        return this;
    }

    public PhotoSelectMode bottomDeleteIcon(@DrawableRes int deleteIcon) {
        photoConfig.setBottomDeleteIcon(deleteIcon);
        return this;
    }
    public PhotoSelectMode statusBarColor(String statusBarColor) {
        photoConfig.setStatusBarColor(statusBarColor);
        return this;
    }


    public PhotoSelectMode detailSelBtnTxtColor(int color) {
        photoConfig.setDetailSelBtnTxtColor(color);
        return this;
    }

    public PhotoSelectMode detailSelBtnBg(int res) {
        photoConfig.setDetailSelBtnBg(res);
        return this;
    }

    public PhotoSelectMode detailSelBtnCheckBoxBtn(int res) {
        photoConfig.setDetailSelBtnCheckBoxBtn(res);
        return this;
    }

    public PhotoSelectMode detailShowImgSize(boolean show) {
        photoConfig.setDetailShowImgSize(show);
        return this;
    }

    public PhotoSelectMode btnCloseRes(int res) {
        photoConfig.setBtnCloseRes(res);
        return this;
    }

    /**
     * 是否拷贝到app私有目录下，有些情况下或第三方sdk没有适配安卓10的话 可以先打开考呗到私有目录来访问
     *
     * @param isCopy
     * @return
     */
    public PhotoSelectMode isCopyToPrivate(boolean isCopy) {
        photoConfig.setCopyToPrivate(isCopy);
        return this;
    }

    public PhotoSelectMode isShowSelectRatio(boolean isShowSelectRatio) {
        photoConfig.setShowSelectRatio(isShowSelectRatio);
        return this;
    }

    public PhotoSelectMode setFilterList(List<String> filterList) {
        photoConfig.setFilterMediaList(filterList);
        return this;
    }

    public void listener(OnSelectResultListener<List<SelectMediaEntity>> onSelectResultListener) {
        if (this.photoConfig.getMode() == PhotoConfig.Mode.NET_PIC
                && this.photoConfig.getNetDataStore() == null) {
            throw new IllegalArgumentException("当前模式是NET_PIC,需要设置PhotoConfig.DataStore对象自行获取网络数据");
        }
        photoConfig.setOnSelectResultListener(onSelectResultListener);
        Intent intent = new Intent(photoSelectorBuilder.getActivity(), PictureSelectActivity.class);
        photoSelectorBuilder.getActivity().startActivity(intent);
    }

    public PhotoSelectMode setDataStore(PhotoConfig.NetDataStore dataStore){
        photoConfig.setNetDataStore(dataStore);
        return this;
    }

}
