package com.ijianji.libgdtad;

public class AdConfig {
    /**
     * 广告媒体的id
     */
    private String adAppId = "";
    /**
     * 开屏广告位id
     */
    private String splashId = "";
    /**
     * 插屏广告位id
     */
    private String interactionExpressId = "";
    /**
     * banner广告的广告位id
     */
    private String bannerId = "";
    /**
     * 信息流广告ID
     */
    private String flowrId = "";
    /**
     * 激励视频的广告位id
     */
    private String rewardVideoId = "";
    /**
     * 插屏广告的间隔时间默认为180s 也就是主页重现后，
     * 需要判断和上一次展示广告的时间是否大于了设置的值 是则重新请求广告
     */
    private int interactionIntervalTime = 150;

    /**
     * 在banner被用户手动关闭后，间隔三分钟重新触发banner广告进行展示
     */
    private int bannerIntervalTime = 180;

    /**
     * 开屏广告加载的超时时间 默认为3秒钟,单位为毫秒
     */
    private int splashAdTimeOut = 3000;

    public AdConfig(AdShowUtils.AdConfigBuilder adConfigBuilder) {
        this.adAppId = adConfigBuilder.getAdAppId();
        this.splashId = adConfigBuilder.getSplashId();
        this.interactionExpressId = adConfigBuilder.getInteractionExpressId();
        this.bannerId = adConfigBuilder.getBannerId();
        this.rewardVideoId = adConfigBuilder.getRewardVideoId();
        this.interactionIntervalTime = adConfigBuilder.getInteractionIntervalTime();
        this.bannerIntervalTime = adConfigBuilder.getBannerIntervalTime();
        this.splashAdTimeOut = adConfigBuilder.getSplashAdTimeOut();
        this.flowrId = adConfigBuilder.getFlowrId();
    }

    public String getAdAppId() {
        return adAppId;
    }

    public String getSplashId() {
        return splashId;
    }

    public String getInteractionExpressId() {
        return interactionExpressId;
    }

    public String getBannerId() {
        return bannerId;
    }

    public String getFlowrId() {
        return flowrId;
    }

    public String getRewardVideoId() {
        return rewardVideoId;
    }

    public int getInteractionIntervalTime() {
        return interactionIntervalTime;
    }

    public int getBannerIntervalTime() {
        return bannerIntervalTime;
    }

    public int getSplashAdTimeOut() {
        return splashAdTimeOut;
    }

}
