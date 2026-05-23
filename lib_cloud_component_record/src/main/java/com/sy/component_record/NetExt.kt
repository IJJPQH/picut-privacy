package com.sy.component_record

import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.Random
import java.util.concurrent.TimeUnit


interface ApiServices {
    @POST("v2/cms-version-records")
    suspend fun uploadUseRecord(@Body requestBody: RequestBody): ResponseData<Any>
}

internal inline fun <reified T> createApi(baseUrl: String): T {
    val okHttpClient = OkHttpClient.Builder()
        .readTimeout(15000, TimeUnit.MILLISECONDS)
        .connectTimeout(15000, TimeUnit.MILLISECONDS)
        .addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
        .build()

    val retrofit = Retrofit.Builder()
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .baseUrl(baseUrl)
        .build()
    return retrofit.create(T::class.java)
}

data class ResponseData<T>(
    var code: Int = 0,
    var `data`: T?,
    var msg: String?,
    var request_id: String?
)

/**
 * 随机长度字符串 @param Int
 *
 * @return
 */
internal fun Int.randomSequence(): String {
    val random = Random()
    val sequence = StringBuffer()
    for (i in 0 until this) {
        sequence.append(random.randomValue())
    }
    return sequence.toString()
}

/**
 * 随机字符
 *
 * @param bound
 */
private fun Random.randomValue(bound: Int = 3) = when (nextInt(bound)) {
    0 -> ('a' + nextInt(26))
    1 -> ('0' + nextInt(10))
    else -> ('A' + nextInt(26))
}.toChar()
