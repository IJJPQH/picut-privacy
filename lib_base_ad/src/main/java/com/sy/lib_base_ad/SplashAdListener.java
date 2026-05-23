package com.sy.lib_base_ad;

public interface SplashAdListener {
    void jumpToMain();
    @Deprecated
    void onAdShow();
    default void onAdShow(GravityEngineAdConfig gravityEngineAdConfig){}
}
