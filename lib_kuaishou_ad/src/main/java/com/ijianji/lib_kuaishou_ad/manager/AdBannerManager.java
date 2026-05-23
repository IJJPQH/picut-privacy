//package com.ijianji.lib_kuaishou_ad.manager;
//
//import android.util.Log;
//import android.view.View;
//import android.widget.FrameLayout;
//
//import androidx.annotation.NonNull;
//import androidx.fragment.app.FragmentActivity;
//import androidx.lifecycle.LifecycleOwner;
//
//import com.bytedance.msdk.api.AdError;
//import com.bytedance.msdk.api.v2.GMAdConstant;
//import com.bytedance.msdk.api.v2.GMAdSize;
//import com.bytedance.msdk.api.v2.GMMediationAdSdk;
//import com.bytedance.msdk.api.v2.GMSettingConfigCallback;
//import com.bytedance.msdk.api.v2.ad.banner.GMBannerAd;
//import com.bytedance.msdk.api.v2.ad.banner.GMBannerAdListener;
//import com.bytedance.msdk.api.v2.ad.banner.GMBannerAdLoadCallback;
//import com.bytedance.msdk.api.v2.slot.GMAdSlotBanner;
//import com.ijianji.lib_kuaishou_ad.ISplashLifecycleImpl;
//
///**
// * banner广告管理类,
// * 已实现生命周期监听，activity销毁时会自动销毁banner广告
// */
//public class AdBannerManager implements ISplashLifecycleImpl {
//
//    private static final String TAG = "AdBannerManager";
//    private FrameLayout mBannerContainer;
//    private GMBannerAd mBannerViewAd;
//    private FragmentActivity mActivity;
//    private GMBannerAdLoadCallback mBannerAdLoadCallback;
//    private GMBannerAdListener mAdBannerListener;
//    private String mAdUnitId; //广告位
//    private float width;
//    private float height;
//
//    public AdBannerManager(FragmentActivity activity, FrameLayout bannerContainer) {
//        mActivity = activity;
//        mActivity.getLifecycle().addObserver(this);
//        this.mBannerContainer = bannerContainer;
//        mBannerAdLoadCallback = new GMBannerAdLoadCallback() {
//            @Override
//            public void onAdFailedToLoad(@NonNull AdError adError) {
//                Log.d(TAG, "onAdFailedToLoad: banner广告加载失败-->" + adError.message);
//            }
//
//            @Override
//            public void onAdLoaded() {
//                Log.d(TAG, "onAdLoaded: banner广告加载成功");
//                showBannerAd();
//            }
//        };
//        mAdBannerListener = new GMBannerAdListener() {
//            @Override
//            public void onAdOpened() {
//                Log.d(TAG, "onAdOpened: 当banner广告打开浮层时调用，如打开内置浏览器、内容展示浮层，一般发生在点击之后,常常在onAdLeftApplication之前调用，");
//            }
//
//            @Override
//            public void onAdLeftApplication() {
//                Log.d(TAG, "onAdLeftApplication: 此方法会在用户点击打开其他应用（例如 Google Play）时于 onAdOpened() 之后调用，");
//            }
//
//            @Override
//            public void onAdClosed() {
//                Log.d(TAG, "onAdClosed: banner广告关闭");
//            }
//
//            @Override
//            public void onAdClicked() {
//                Log.d(TAG, "onAdClicked: banner广告点击");
//            }
//
//            @Override
//            public void onAdShow() {
//                Log.d(TAG, "onAdShow: banner广告展示");
//            }
//
//            @Override
//            public void onAdShowFail(@NonNull AdError adError) {
//                Log.d(TAG, "onAdShowFail: banner广告展示失败-->" + adError.message);
//            }
//        };
//    }
//
//    public void loadAdWithCallback(final String adUnitId, float width, float height) {
//        this.mAdUnitId = adUnitId;
//        this.width = width;
//        this.height = height;
//        /**
//         * 判断当前是否存在config 配置 ，如果存在直接加载广告 ，如果不存在则注册config加载回调
//         */
//        if (GMMediationAdSdk.configLoadSuccess()) {
//            Log.d(TAG, "loadAdWithCallback: 当前config配置存在，直接加载banner广告");
//            loadBannerAd(adUnitId, (int) width, (int) height);
//        } else {
//            Log.d(TAG, "loadAdWithCallback: 当前config配置不存在，正在请求config配置....");
//            GMMediationAdSdk.registerConfigCallback(mSettingConfigCallback); //不用使用内部类，否则在ondestory中无法移除该回调
//        }
//    }
//
//    private void loadBannerAd(String unitId, int width, int height) {
//        /**
//         * 注：每次加载banner的时候需要新建一个GMBannerAd，一个广告对象只能load一次，banner广告对象getBannerView只能一次，第二次调用会返回空
//         */
//        if (mBannerViewAd != null) {
//            mBannerViewAd.destroy();
//        }
//        mBannerViewAd = new GMBannerAd(mActivity, unitId);
//
//        //设置广告事件监听
//        mBannerViewAd.setAdBannerListener(mAdBannerListener);
//
//        //设置广告配置
//        GMAdSlotBanner slotBanner = new GMAdSlotBanner.Builder()
//                .setBannerSize(GMAdSize.BANNER_CUSTOME)
//                .setImageAdSize(width, height)// GMAdSize.BANNER_CUSTOME可以调用setImageAdSize设置大小
//                .setDownloadType(GMAdConstant.DOWNLOAD_TYPE_POPUP)
//                .build();
//        //请求广告，对请求回调的广告作渲染处理
//        mBannerViewAd.loadAd(slotBanner, mBannerAdLoadCallback);
//    }
//
//    /**
//     * 展示广告
//     */
//    private void showBannerAd() {
//        Log.d(TAG, "show: 是否满足显示banner广告  mBannerViewAd != null" + (mBannerViewAd != null));
//
//        /**
//         * 在添加banner的View前需要清空父容器
//         */
//        mBannerContainer.removeAllViews();
//        if (mBannerViewAd != null) {
//            //横幅广告容器的尺寸必须至少与横幅广告一样大。如果您的容器留有内边距，实际上将会减小容器大小。如果容器无法容纳横幅广告，则横幅广告不会展示
//            /**
//             * mBannerViewAd.getBannerView()一个广告对象只能调用一次，第二次为null
//             */
//            View view = mBannerViewAd.getBannerView();
//            if (view != null) {
//                mBannerContainer.addView(view);
//            } else {
//                Log.d(TAG, "showBannerAd: banner容器获取失败，请重新加载banner广告");
//            }
//        }
//    }
//
//
//    private void destroy() {
//        Log.d(TAG, "destroy: 销毁banner广告");
//        if (mBannerViewAd != null) {
//            mBannerViewAd.destroy();
//        }
//        if (null != mActivity) {
//            mActivity.getLifecycle().removeObserver(this);
//            mActivity = null;
//        }
//        mBannerViewAd = null;
//        mBannerAdLoadCallback = null;
//        mAdBannerListener = null;
//        mBannerContainer.removeAllViews();
//        mBannerContainer = null;
//        GMMediationAdSdk.unregisterConfigCallback(mSettingConfigCallback); //注销config回调
//    }
//
//
//    /**
//     * config回调
//     */
//    private GMSettingConfigCallback mSettingConfigCallback = new GMSettingConfigCallback() {
//        @Override
//        public void configLoad() {
//            Log.d(TAG, "configLoad: 在config 回调中加载banner广告");
//            loadAdWithCallback(mAdUnitId, width, height);
//        }
//    };
//
//
//    @Override
//    public void onCreate(@NonNull LifecycleOwner owner) {
//
//    }
//
//    @Override
//    public void onResume(@NonNull LifecycleOwner owner) {
//
//    }
//
//    @Override
//    public void onPause(@NonNull LifecycleOwner owner) {
//
//    }
//
//    @Override
//    public void onStart(@NonNull LifecycleOwner owner) {
//
//    }
//
//    @Override
//    public void onStop(@NonNull LifecycleOwner owner) {
//
//    }
//
//    @Override
//    public void onDestroy(@NonNull LifecycleOwner owner) {
//        destroy();
//    }
//}
