package com.fenghuajueli.libbasecoreui.constants;

public class SwitchConfig {

    public static String currentChannel = "OTHER";//默认为其他渠道


    //渠道常量值
    public enum CHANNEL {
        HUAWEI,
        OPPO,
        VIVO,
        YYB,
        XIAOMI,
        OTHER,
        HONOR
    }


    public static boolean isHuaWeiChannel() {
        return CHANNEL.HUAWEI.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isOppoChannel() {
        return CHANNEL.OPPO.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isVivoChannel() {
        return CHANNEL.VIVO.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isYybChannel() {
        return CHANNEL.YYB.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isXiaoMiChannel() {
        return CHANNEL.XIAOMI.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isOtherChannel() {
        return CHANNEL.OTHER.name().equals(currentChannel.toUpperCase());
    }

    public static boolean isHonorChannel() {
        return CHANNEL.HONOR.name().equals(currentChannel.toUpperCase());
    }
}
