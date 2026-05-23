package com.fenghuajueli.lib_pictureselect.config;

import androidx.annotation.DrawableRes;
import androidx.annotation.WorkerThread;


import com.fenghuajueli.lib_pictureselect.entity.CategoryUseCase;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.PhotoSelectorBuilder;
import com.fenghuajueli.lib_pictureselect.interfaces.OnSelectResultListener;

import java.util.ArrayList;
import java.util.List;

public class PhotoConfig {

    public enum Mode {
        PHOTO,
        VIDEO,
        ALL,
        GIF,
        NET_PIC
    }

    private PhotoSelectorBuilder photoSelectorBuilder;

    private PhotoConfig.Mode mode = Mode.ALL;
    private int maxCount = 9;
    private int minCount = 1;
    private boolean isCopyToPrivate = false;//是否拷贝到私有目录
    private boolean isShowSelectRatio = false;//是否显示比例选择框

    private String titleText = null;

    //图片选择态覆盖色
    private int imgSelectorCover = -1;

    // 导入按钮背景 resource
    private int btnImportBg = -1;
    // 导入按钮文本
    private String btnImportText = null;
    // 导入按钮文本颜色
    private int btnImportTextColor = -1;
    //删除选中图片的icon
    @DrawableRes
    private int bottomDeleteIcon = -1;
    // 导入按钮文本使能态颜色
    private int btnImportTextSelColor = -1;

    // 大图页选择按钮文本颜色
    private int detailSelBtnTxtColor = -1;
    // 选择按钮背景
    private int detailSelBtnBg = -1;
    // checkbox样式，resource
    private int detailSelBtnCheckBoxBtn = -1;
    // 是否显示尺寸大小，默认不显示
    private boolean detailShowImgSize = false;
    //statusBar颜色
    private String statusBarColor = "";

    private int btnCloseRes = -1;

    private static volatile PhotoConfig instance;
    private OnSelectResultListener<List<SelectMediaEntity>> onSelectResultListener;
    private List<String> filterMediaList;
    private NetDataStore netDataStore;


    public static PhotoConfig getInstance() {
        if (instance == null) {
            synchronized (PhotoConfig.class) {
                if (instance == null) {
                    instance = new PhotoConfig();
                }
            }
        }
        return instance;
    }

    public static PhotoConfig getInstance(boolean isClear) {
        if (instance == null) {
            synchronized (PhotoConfig.class) {
                if (instance == null) {
                    instance = new PhotoConfig();
                }
            }
        }
        instance.resumeDefault();
        return instance;
    }


    private void resumeDefault() {
        this.mode = Mode.ALL;
        this.maxCount = 9;
        this.minCount = 1;
        this.onSelectResultListener = null;
        this.isCopyToPrivate = false;
        this.isShowSelectRatio = false;
        this.filterMediaList = null;

        this.titleText = null;

        this.btnImportTextColor = -1;
        this.imgSelectorCover = -1;
        this.btnImportBg = -1;
        this.btnImportText = null;
        this.btnImportTextSelColor = -1;
        this.bottomDeleteIcon = -1;
        this.statusBarColor = "";

        this.detailSelBtnTxtColor = -1;
        this.detailSelBtnBg = -1;
        this.detailSelBtnCheckBoxBtn = -1;
        this.detailShowImgSize = false;
        this.btnCloseRes = -1;
    }

    public int getBtnCloseRes() {
        return btnCloseRes;
    }

    public void setBtnCloseRes(int btnCloseRes) {
        this.btnCloseRes = btnCloseRes;
    }

    public int getBtnImportTextSelColor() {
        return btnImportTextSelColor;
    }

    public int getBottomDeleteIcon() {
        return bottomDeleteIcon;
    }

    public void setBottomDeleteIcon(int bottomDeleteIcon) {
        this.bottomDeleteIcon = bottomDeleteIcon;
    }

    public String getStatusBarColor() {
        return statusBarColor;
    }

    public void setStatusBarColor(String statusBarColor) {
        this.statusBarColor = statusBarColor;
    }

    public void setBtnImportTextSelColor(int btnImportTextSelColor) {
        this.btnImportTextSelColor = btnImportTextSelColor;
    }

    public boolean isDetailShowImgSize() {
        return detailShowImgSize;
    }

    public void setDetailShowImgSize(boolean detailShowImgSize) {
        this.detailShowImgSize = detailShowImgSize;
    }

    public int getImgSelectorCover() {
        return imgSelectorCover;
    }

    public void setImgSelectorCover(int imgSelectorCover) {
        this.imgSelectorCover = imgSelectorCover;
    }

    public int getBtnImportBg() {
        return btnImportBg;
    }

    public void setBtnImportBg(int btnImportBg) {
        this.btnImportBg = btnImportBg;
    }

    public String getBtnImportText() {
        return btnImportText;
    }

    public void setBtnImportText(String btnImportText) {
        this.btnImportText = btnImportText;
    }

    public int getBtnImportTextColor() {
        return btnImportTextColor;
    }

    public void setBtnImportTextColor(int btnImportTextColor) {
        this.btnImportTextColor = btnImportTextColor;
    }

    public int getDetailSelBtnTxtColor() {
        return detailSelBtnTxtColor;
    }

    public void setDetailSelBtnTxtColor(int detailSelBtnTxtColor) {
        this.detailSelBtnTxtColor = detailSelBtnTxtColor;
    }

    public int getDetailSelBtnBg() {
        return detailSelBtnBg;
    }

    public void setDetailSelBtnBg(int detailSelBtnBg) {
        this.detailSelBtnBg = detailSelBtnBg;
    }

    public int getDetailSelBtnCheckBoxBtn() {
        return detailSelBtnCheckBoxBtn;
    }

    public void setDetailSelBtnCheckBoxBtn(int detailSelBtnCheckBoxBtn) {
        this.detailSelBtnCheckBoxBtn = detailSelBtnCheckBoxBtn;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public int getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    public int getMinCount() {
        return minCount;
    }

    public void setMinCount(int minCount) {
        this.minCount = minCount;
    }

    public boolean isCopyToPrivate() {
        return isCopyToPrivate;
    }

    public void setCopyToPrivate(boolean copyToPrivate) {
        isCopyToPrivate = copyToPrivate;
    }

    public void setOnSelectResultListener(OnSelectResultListener<List<SelectMediaEntity>> onSelectResultListener) {
        this.onSelectResultListener = onSelectResultListener;
    }

    public OnSelectResultListener<List<SelectMediaEntity>> getOnSelectResultListener() {
        return onSelectResultListener;
    }

    public boolean isShowSelectRatio() {
        return isShowSelectRatio;
    }

    public void setShowSelectRatio(boolean showSelectRatio) {
        isShowSelectRatio = showSelectRatio;
    }

    public List<String> getFilterMediaList() {
        return filterMediaList;
    }

    public void setFilterMediaList(List<String> filterMediaList) {
        this.filterMediaList = filterMediaList;
    }

    public void setNetDataStore(NetDataStore netDataStore) {
        this.netDataStore = netDataStore;
    }

    public NetDataStore getNetDataStore() {
        return netDataStore;
    }


    /**
     * 用于从外部获取网络图片数据
     */
    public abstract static class NetDataStore{

        @WorkerThread
        public abstract List<CategoryUseCase> getCategoryList();

        @WorkerThread
        public abstract List<SelectMediaEntity> getNetPicList(String subjectId);


    }
}
