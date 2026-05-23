package com.fenghuajueli.libbasecoreui.data.entity.ad;

import android.text.TextUtils;

import java.io.Serializable;
import java.util.List;

@Deprecated
public class AdvancedAdListEntity implements Serializable {


    /**
     * list : [{"type":0,"appId":"5279889","bannerId":"948719110","openScreenId":"887730607","imformationID":"948719100","IncentiveVideoId":"948719116","newInsertFullScreenId":"948719090","newInsertHalfScreenId":"948690494"},{"type":1,"appId":" 5279889","bannerId":"102073378","openScreenId":"102085426","imformationID":"102084226","IncentiveVideoId":"102084227","newInsertFullScreenId":"102073379","newInsertHalfScreenId":"102085225"},{"type":2,"appId":"997300009","openScreenId":"9973000020","imformationID":"9973000024","IncentiveVideoId":"9973000022","newInsertFullScreenId":"9973000025","newInsertHalfScreenId":"9973000021"},{"type":3,"appId":"1200591541","bannerId":"5053359680672565","openScreenId":"8013956680878408","imformationID":"1033751650079593","IncentiveVideoId":"2013359670574532","newInsertFullScreenId":"4053859650470504","newInsertHalfScreenId":"9013159680871487"},{"type":0,"appId":"5279889","openScreenId":"887730607","imformationID":"","IncentiveVideoId":"","newInsertFullScreenId":"","newInsertHalfScreenId":"948690494"}]
     * type : 0:穿山甲，1:gromore，2:快手，3:广点通
     * mode : [{"type":0,"banner":{"ad_rate":2,"first_point_switch":0},"t1_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"t2_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"t3_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"t4_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"t5_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"tab_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"first_start":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"information":{"ad_rate":1,"close_paperwork":"","first_point_switch":0},"dialog_config":{"ad_switch":0,"vip_switch":0,"dialog_switch":0},"currency_config":{"ad_rate":2,"ad_type":0,"first_point_switch":0},"dialog_paperwork":{"ad_paperwork":"","vip_paperwork":"","title_paperwork":""}}]
     * mode_type : 0:安全模式，1:常规模式，2:暴击模式
     */
    private int type;
    private int mode_type;
    private List<AdvancedAd> list;
    private List<ShowModeConfig> mode;

    public AdvancedAdListEntity() {
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<AdvancedAd> getList() {
        return list;
    }

    public void setList(List<AdvancedAd> list) {
        this.list = list;
    }

    public int getMode_type() {
        return mode_type;
    }

    public void setMode_type(int mode_type) {
        this.mode_type = mode_type;
    }

    public List<ShowModeConfig> getMode() {
        return mode;
    }

    public void setMode(List<ShowModeConfig> mode) {
        this.mode = mode;
    }

    /**
     * 高级广告配置里的广告ID
     */
    public static class AdvancedAd implements Serializable {
        /**
         * type : 0:穿山甲，1:gromore，2:快手，3:广点通
         * appId : 5279889
         * bannerId : 948719110
         * openScreenId : 887730607
         * imformationID : 948719100
         * IncentiveVideoId : 948719116
         * newInsertFullScreenId : 948719090
         * newInsertHalfScreenId : 948690494
         */

        private int type;
        private String appId;
        private String bannerId;
        private String openScreenId;
        private String imformationID;
        private String IncentiveVideoId;
        private String newInsertFullScreenId;
        private String newInsertHalfScreenId;

        public AdvancedAd() {
        }

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public String getAppId() {
            if (TextUtils.isEmpty(appId) || TextUtils.equals("null", appId)) {
                return "";
            }
            return appId.trim();
        }

        public void setAppId(String appId) {
            this.appId = appId;
        }

        public String getBannerId() {
            if (TextUtils.isEmpty(bannerId) || TextUtils.equals("null", bannerId)) {
                return "";
            }
            return bannerId.trim();
        }

        public void setBannerId(String bannerId) {
            this.bannerId = bannerId;
        }

        public String getOpenScreenId() {
            if (TextUtils.isEmpty(openScreenId) || TextUtils.equals("null", openScreenId)) {
                return "";
            }
            return openScreenId;
        }

        public void setOpenScreenId(String openScreenId) {
            this.openScreenId = openScreenId;
        }

        public String getImformationID() {
            if (TextUtils.isEmpty(imformationID) || TextUtils.equals("null", imformationID)) {
                return "";
            }
            return imformationID.trim();
        }

        public void setImformationID(String imformationID) {
            this.imformationID = imformationID;
        }

        public String getIncentiveVideoId() {
            if (TextUtils.isEmpty(IncentiveVideoId) || TextUtils.equals("null", IncentiveVideoId)) {
                return "";
            }
            return IncentiveVideoId.trim();
        }

        public void setIncentiveVideoId(String IncentiveVideoId) {
            this.IncentiveVideoId = IncentiveVideoId;
        }

        public String getNewInsertFullScreenId() {
            if (TextUtils.isEmpty(newInsertFullScreenId) || TextUtils.equals("null", newInsertFullScreenId)) {
                return "";
            }
            return newInsertFullScreenId.trim();
        }

        public void setNewInsertFullScreenId(String newInsertFullScreenId) {
            this.newInsertFullScreenId = newInsertFullScreenId;
        }

        public String getNewInsertHalfScreenId() {
            if (TextUtils.isEmpty(newInsertHalfScreenId) || TextUtils.equals("null", newInsertHalfScreenId)) {
                return "";
            }
            return newInsertHalfScreenId;
        }

        public void setNewInsertHalfScreenId(String newInsertHalfScreenId) {
            this.newInsertHalfScreenId = newInsertHalfScreenId;
        }

        @Override
        public String toString() {
            return "AdvancedAd{" +
                    "type=" + type +
                    ", appId='" + appId + '\'' +
                    ", bannerId='" + bannerId + '\'' +
                    ", openScreenId='" + openScreenId + '\'' +
                    ", imformationID='" + imformationID + '\'' +
                    ", IncentiveVideoId='" + IncentiveVideoId + '\'' +
                    ", newInsertFullScreenId='" + newInsertFullScreenId + '\'' +
                    ", newInsertHalfScreenId='" + newInsertHalfScreenId + '\'' +
                    '}';
        }
    }

    /**
     * 广告显示配置信息
     */
    public static class ShowModeConfig implements Serializable {

        /**
         * type : 0:安全模式，1:常规模式，2:暴击模式
         * banner : {"ad_rate":2,"first_point_switch":0}
         * t1_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * t2_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * t3_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * t4_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * t5_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * tab_config : {"ad_rate":2,"ad_type":0,"first_point_switch":0}
         * first_start : {"ad_rate":2,"ad_type":0,"ad_switch":0}
         * information : {"ad_rate":1,"first_point_switch":0}
         * dialog_config : {"ad_switch":0,"vip_switch":0,"dialog_switch":0}
         * currency_config : {"ad_rate":2,"ad_type":0,"ad_switch":0}
         * dialog_paperwork : {"ad_paperwork":"","vip_paperwork":"","title_paperwork":""}
         */

        private int type;

        /**
         * T1配置
         */
        private TabConfigBean t1_config;
        /**
         * T2配置
         */
        private TabConfigBean t2_config;
        /**
         * T3配置
         */
        private TabConfigBean t3_config;
        /**
         * T4配置
         */
        private TabConfigBean t4_config;
        /**
         * T5配置
         */
        private TabConfigBean t5_config;
        /**
         * Tab配置,控制T1-T5
         */
        private TabConfigBean tab_config;
        /**
         * 首次启动
         */
        private CommonConfigBean first_start;
        /**
         * 通用配置
         */
        private CommonConfigBean currency_config;
        /**
         * 信息流
         */
        private BannerBean information;
        /**
         * banner
         */
        private BannerBean banner;
        /**
         * 弹窗配置
         * 弹窗开关
         */
        private DialogConfigBean dialog_config;
        /**
         * 弹窗文案
         * 标题文案
         */
        private DialogPaperworkBean dialog_paperwork;

        public int getType() {
            return type;
        }

        public void setType(int type) {
            this.type = type;
        }

        public BannerBean getBanner() {
            return banner;
        }

        public void setBanner(BannerBean banner) {
            this.banner = banner;
        }

        public TabConfigBean getT1_config() {
            return t1_config;
        }

        public void setT1_config(TabConfigBean t1_config) {
            this.t1_config = t1_config;
        }

        public TabConfigBean getT2_config() {
            return t2_config;
        }

        public void setT2_config(TabConfigBean t2_config) {
            this.t2_config = t2_config;
        }

        public TabConfigBean getT3_config() {
            return t3_config;
        }

        public void setT3_config(TabConfigBean t3_config) {
            this.t3_config = t3_config;
        }

        public TabConfigBean getT4_config() {
            return t4_config;
        }

        public void setT4_config(TabConfigBean t4_config) {
            this.t4_config = t4_config;
        }

        public TabConfigBean getT5_config() {
            return t5_config;
        }

        public void setT5_config(TabConfigBean t5_config) {
            this.t5_config = t5_config;
        }

        public TabConfigBean getTab_config() {
            return tab_config;
        }

        public void setTab_config(TabConfigBean tab_config) {
            this.tab_config = tab_config;
        }

        public CommonConfigBean getFirst_start() {
            return first_start;
        }

        public void setFirst_start(CommonConfigBean first_start) {
            this.first_start = first_start;
        }

        public BannerBean getInformation() {
            return information;
        }

        public void setInformation(BannerBean information) {
            this.information = information;
        }

        public DialogConfigBean getDialog_config() {
            return dialog_config;
        }

        public void setDialog_config(DialogConfigBean dialog_config) {
            this.dialog_config = dialog_config;
        }

        public CommonConfigBean getCurrency_config() {
            return currency_config;
        }

        public void setCurrency_config(CommonConfigBean currency_config) {
            this.currency_config = currency_config;
        }

        public DialogPaperworkBean getDialog_paperwork() {
            return dialog_paperwork;
        }

        public void setDialog_paperwork(DialogPaperworkBean dialog_paperwork) {
            this.dialog_paperwork = dialog_paperwork;
        }

        public static class TabConfigBean implements Serializable {
            /**
             * ad_rate : 2
             * ad_type : 1:半屏 2:全屏 3:激励视频 4:随机广告
             * first_point_switch : 0
             */

            private int ad_rate;
            private int ad_type;
            private int first_point_switch;

            public TabConfigBean() {
                ad_rate = 0;
                ad_type = 4;
                first_point_switch = 0;
            }

            public int getAd_rate() {
                return ad_rate;
            }

            public void setAd_rate(int ad_rate) {
                this.ad_rate = ad_rate;
            }

            public int getAd_type() {
                return ad_type;
            }

            public void setAd_type(int ad_type) {
                this.ad_type = ad_type;
            }

            public int getFirst_point_switch() {
                return first_point_switch;
            }

            public void setFirst_point_switch(int first_point_switch) {
                this.first_point_switch = first_point_switch;
            }

            @Override
            public String toString() {
                return "ShowConfigBean{" +
                        "ad_rate=" + ad_rate +
                        ", ad_type=" + ad_type +
                        ", first_point_switch=" + first_point_switch +
                        '}';
            }
        }

        public static class BannerBean implements Serializable {
            /**
             * ad_rate : 2
             * first_point_switch : 0
             */

            private int ad_rate;
            private int first_point_switch;

            public BannerBean() {
                ad_rate = 0;
                first_point_switch = 0;
            }

            public int getAd_rate() {
                return ad_rate;
            }

            public void setAd_rate(int ad_rate) {
                this.ad_rate = ad_rate;
            }

            public int getFirst_point_switch() {
                return first_point_switch;
            }

            public void setFirst_point_switch(int first_point_switch) {
                this.first_point_switch = first_point_switch;
            }


            @Override
            public String toString() {
                return "BannerBean{" +
                        "ad_rate=" + ad_rate +
                        ", first_point_switch=" + first_point_switch +
                        '}';
            }
        }

        public static class CommonConfigBean implements Serializable {
            /**
             * ad_rate : 1
             * ad_type : 1:半屏 2:全屏 3:激励视频 4:随机广告
             * ad_switch : 0
             */

            private int ad_rate;
            private int ad_type;
            private int ad_switch;

            public CommonConfigBean() {
                ad_rate = 0;
                ad_type = 0;
                ad_switch = 0;
            }

            public int getAd_rate() {
                return ad_rate;
            }

            public void setAd_rate(int ad_rate) {
                this.ad_rate = ad_rate;
            }

            public int getAd_type() {
                return ad_type;
            }

            public void setAd_type(int ad_type) {
                this.ad_type = ad_type;
            }

            public int getAd_switch() {
                return ad_switch;
            }

            public void setAd_switch(int ad_switch) {
                this.ad_switch = ad_switch;
            }

            @Override
            public String toString() {
                return "InformationBean{" +
                        "ad_rate=" + ad_rate +
                        ", ad_type='" + ad_type +
                        ", ad_switch=" + ad_switch +
                        '}';
            }
        }

        public static class DialogConfigBean implements Serializable {
            /**
             * ad_switch : 0
             * vip_switch : 0
             * dialog_switch : 0
             */

            private int ad_switch;
            private int vip_switch;
            private int dialog_switch;

            public DialogConfigBean() {
                ad_switch = 0;
                vip_switch = 0;
                dialog_switch = 0;
            }

            public int getAd_switch() {
                return ad_switch;
            }

            public void setAd_switch(int ad_switch) {
                this.ad_switch = ad_switch;
            }

            public int getVip_switch() {
                return vip_switch;
            }

            public void setVip_switch(int vip_switch) {
                this.vip_switch = vip_switch;
            }

            public int getDialog_switch() {
                return dialog_switch;
            }

            public void setDialog_switch(int dialog_switch) {
                this.dialog_switch = dialog_switch;
            }


            @Override
            public String toString() {
                return "DialogConfigBean{" +
                        "ad_switch=" + ad_switch +
                        ", vip_switch=" + vip_switch +
                        ", dialog_switch=" + dialog_switch +
                        '}';
            }
        }


        public static class DialogPaperworkBean implements Serializable {
            /**
             * ad_paperwork :
             * vip_paperwork :
             * title_paperwork :
             */

            private String ad_paperwork;
            private String vip_paperwork;
            private String title_paperwork;

            public DialogPaperworkBean() {
                ad_paperwork = "";
                vip_paperwork = "";
                title_paperwork = "";
            }


            public String getAd_paperwork() {
                return ad_paperwork;
            }

            public void setAd_paperwork(String ad_paperwork) {
                this.ad_paperwork = ad_paperwork;
            }

            public String getVip_paperwork() {
                return vip_paperwork;
            }

            public void setVip_paperwork(String vip_paperwork) {
                this.vip_paperwork = vip_paperwork;
            }

            public String getTitle_paperwork() {
                return title_paperwork;
            }

            public void setTitle_paperwork(String title_paperwork) {
                this.title_paperwork = title_paperwork;
            }


            @Override
            public String toString() {
                return "DialogPaperworkBean{" +
                        "ad_paperwork='" + ad_paperwork + '\'' +
                        ", vip_paperwork='" + vip_paperwork + '\'' +
                        ", title_paperwork='" + title_paperwork + '\'' +
                        '}';
            }
        }

        public ShowModeConfig() {
        }

        @Override
        public String toString() {
            return "ShowModeConfig{" +
                    "type=" + type +
                    ", banner=" + banner +
                    ", t1_config=" + t1_config +
                    ", t2_config=" + t2_config +
                    ", t3_config=" + t3_config +
                    ", t4_config=" + t4_config +
                    ", t5_config=" + t5_config +
                    ", tab_config=" + tab_config +
                    ", first_start=" + first_start +
                    ", information=" + information +
                    ", dialog_config=" + dialog_config +
                    ", currency_config=" + currency_config +
                    ", dialog_paperwork=" + dialog_paperwork +
                    '}';
        }
    }

    @Override
    public String toString() {
        return "AdvancedAdListEntity{" +
                "type=" + type +
                ", list=" + list +
                '}';
    }
}
