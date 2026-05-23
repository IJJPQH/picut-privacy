package com.fenghuajueli.libbasecoreui.data.entity.share;


import com.fenghuajueli.libbasecoreui.constants.ShareConfigEnum;

public class ShareEntity {

    private String platformName;
    private int resIconId;
    private ShareConfigEnum type;

    public ShareEntity(String platformName, int resIconId, ShareConfigEnum type) {
        this.platformName = platformName;
        this.resIconId = resIconId;
        this.type = type;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public int getResIconId() {
        return resIconId;
    }

    public void setResIconId(int resIconId) {
        this.resIconId = resIconId;
    }

    public ShareConfigEnum getType() {
        return type;
    }

    public void setType(ShareConfigEnum type) {
        this.type = type;
    }
}
