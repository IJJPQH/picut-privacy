package com.fenghuajueli.libbasecoreui.baseswitch;

import com.fenghuajueli.lib_net.observer.AndroidObservable;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface KeyService {

//
//    @GET("api/app/func/list")
//    AndroidObservable<String> getKeys(
//            @Query("app_id") String appId
//    );

    /**
     * 新开关后台
     *
     * @param appId
     * @param dev   是否在正式环境获取测试数据，
     * @return
     */
    @GET("api/ad-config")
    AndroidObservable<String> getKeys(@Query("app_id") String appId, @Query("dev") String dev);

    @GET("api/ad-config")
    AndroidObservable<String> getKeys(@Query("app_id") String appId);


    /**
     * 获取秘钥
     *
     * @param appId
     * @param timestamp
     * @return
     */
    @GET("api/variable-list")
    Call<ResponseBody> getSecretKeys(@Query("app_id") String appId, @Query("timestamp") long timestamp, @Query("nonce") String nonce);

    /**
     * @param appId
     * @return
     */
    @GET("api-test/ad-config-v2")
    AndroidObservable<String> getChanneltestKeys(@Query("app_id") String appId, @Query("channel") String channel, @Query("timestamp") long timestamp, @Query("nonce") String nonce, @Query("dev") Integer dev, @Query("versionCode") Integer versionCode);

    /**
     * @param appId
     * @return
     */
    @GET("api/ad-config-v2")
    AndroidObservable<String> getChannelreleaseKeys(@Query("app_id") String appId, @Query("channel") String channel, @Query("timestamp") long timestamp, @Query("nonce") String nonce, @Query("versionCode") Integer versionCode);

    /**
     * @param appId
     * @return
     */
    @GET("api-test/setup")
    AndroidObservable<String> getTestLoginKeys(@Query("app_id") String appId, @Query("timestamp") long timestamp, @Query("nonce") String nonce,@Query("ali_sdk_version") String aliSdkVersion);

    /**
     * @param appId
     * @return
     */
    @GET("api/setup")
    AndroidObservable<String> getReleaseLoginKeys(@Query("app_id") String appId, @Query("timestamp") long timestamp, @Query("nonce") String nonce,@Query("ali_sdk_version") String aliSdkVersion);

    @GET("api-test/ad-config-v3")
    AndroidObservable<String> getV3SwitchKeyDebug(@Query("app_id") String appId,
                                                  @Query("channel") String channel,
                                                  @Query("timestamp") long timestamp,
                                                  @Query("nonce") String nonce,
                                                  @Query("versionCode") Integer versionCode);

    @GET("api/ad-config-v3")
    AndroidObservable<String> getV3SwitchKey(@Query("app_id") String appId,
                                             @Query("channel") String channel,
                                             @Query("timestamp") long timestamp,
                                             @Query("nonce") String nonce,
                                             @Query("versionCode") Integer versionCode);

    @GET("{environment}/ad-config-v4")
    AndroidObservable<String> getV4SwitchKey(@Path("environment") String environment,
                                             @Query("app_id") String appId,
                                             @Query("channel") String channel,
                                             @Query("timestamp") long timestamp,
                                             @Query("nonce") String nonce,
                                             @Query("versionCode") Integer versionCode,
                                             @Query("oaid") String oaid,
                                             @Query("device") String device,
                                             @Query("userDeviceInfoBase64") String userDeviceInfoBase64
    );

    @GET("api/variable-list")
    AndroidObservable<String> getTopOnKey(@Query("app_id") String appId,
                                          @Query("timestamp") long timestamp,
                                          @Query("nonce") String nonce,
                                          @Query("q") String topOn
    );
}
