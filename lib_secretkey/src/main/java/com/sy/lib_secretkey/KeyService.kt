package com.sy.lib_secretkey

import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

interface KeyService {
    /**
     * 获取秘钥
     * @param appId
     * @param timestamp
     * @return
     */
    @GET("api/variable-list")
    fun getSecretKeys(@Query("app_id") appId: String, @Query("timestamp") timestamp: Long, @Query("nonce") nonce: String): Call<ResponseBody>

    @GET("api/variable-list")
    suspend fun getSecretKeyList(@Query("app_id") appId: String, @Query("timestamp") timestamp: Long, @Query("nonce") nonce: String): SecretKeyEntity
}