package com.shineyie.android.oss.entity;

import com.shineyie.android.base.entity.BaseEntity;

/**
 * 首页获首个类型资源接口返回数据实类
 */
public class GetAllFirstResRet extends BaseEntity {

    private MsResItem theme;
    private MsResItem caption;
    private MsResItem transition;
    private MsCategoryItem filter;
    private MsCategoryItem sticker;

    public MsResItem getTheme() {
        return theme;
    }

    public void setTheme(MsResItem theme) {
        this.theme = theme;
    }

    public MsResItem getCaption() {
        return caption;
    }

    public void setCaption(MsResItem caption) {
        this.caption = caption;
    }

    public MsResItem getTransition() {
        return transition;
    }

    public void setTransition(MsResItem transition) {
        this.transition = transition;
    }

    public MsCategoryItem getFilter() {
        return filter;
    }

    public void setFilter(MsCategoryItem filter) {
        this.filter = filter;
    }

    public MsCategoryItem getSticker() {
        return sticker;
    }

    public void setSticker(MsCategoryItem sticker) {
        this.sticker = sticker;
    }
}
