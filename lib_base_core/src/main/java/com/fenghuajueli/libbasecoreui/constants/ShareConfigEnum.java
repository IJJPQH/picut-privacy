package com.fenghuajueli.libbasecoreui.constants;

public enum ShareConfigEnum {

    GALLERY("相册"),
    DOUYIN("抖音"),
    KUAISHOU("快手"),
    WECHAT("微信"),
    QQ("QQ"),
    MORE("更多");

    private String name;

    private ShareConfigEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
