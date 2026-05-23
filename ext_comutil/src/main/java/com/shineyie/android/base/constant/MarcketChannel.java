package com.shineyie.android.base.constant;

public enum MarcketChannel {

    HW(2),
    OPPO(3),
    VIVO(4),
    XIAOMI(5),
    YYB(6),
    BAIDU(7),
    MEIZU(8),
    OTHERS(9);

    private int value;

    private MarcketChannel(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}
