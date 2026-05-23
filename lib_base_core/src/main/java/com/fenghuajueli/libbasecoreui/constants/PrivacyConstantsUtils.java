package com.fenghuajueli.libbasecoreui.constants;

/**
 * 新版跳转隐私政策需要的数据
 */
public class PrivacyConstantsUtils {

    public static String appName = "";
    public static String companyName = "";
    public static String applicationId = "";
    public static String channelId = "";
    public static String bgColor = "000000";
    public static String textColor = "ffffff";
    public static String vipContent = "";
    public static String vipDesc = "";
    public static String qq = "2421172572";

    public enum ProtocolType {
        PRIVACY,   //隐私政策
        CHILDREN_PRIVACY,   //儿童隐私保护声明
        USER_PROTOCOL,//用户协议
        BUY_PROTOCOL, //购买须知 或者会员协议
        SUBSCRIBE_PROTOCOL //订阅协议类型
    }


}
