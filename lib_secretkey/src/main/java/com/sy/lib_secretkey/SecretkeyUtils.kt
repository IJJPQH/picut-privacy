package com.sy.lib_secretkey

import android.app.Application
import android.text.TextUtils
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.blankj.utilcode.util.AppUtils
import com.blankj.utilcode.util.GsonUtils
import com.blankj.utilcode.util.LogUtils
import com.blankj.utilcode.util.Utils
import com.wobiancao.ndkjnidemo.ndk.JniUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapConcat

object SecretkeyUtils {

    private const val BASE_SWITCH_KEY_URL = "http://ijj-admin.ijianji.cn/"

    private var initSecretKeyList: Boolean = false

    @JvmStatic
    fun Application.initSecretKeyList() = initSecretKeyList(BASE_SWITCH_KEY_URL)

    @JvmStatic
    fun Application.initSecretKeyList(baseUrl: String) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            initSecretKeyListFlow().collect {}
        }
    }

    private fun initSecretKeyListFlow() = callbackFlow<Boolean> {
        if (!initSecretKeyList) {
            runCatching {
                val application = Utils.getApp()
                val timestamp = System.currentTimeMillis()
                val nonce = GeneratorUtil.randomSequence(32)
                val secretKeyEntity = RetrofitUtils.build<KeyService>(BASE_SWITCH_KEY_URL).getSecretKeyList(AppUtils.getAppPackageName(), timestamp, nonce)
                LogUtils.d("服务器获取秘钥列表: 成功 ${secretKeyEntity.data.list.size}")
                secretKeyEntity.data.list.forEach { secretKeyBean ->
                    application.saveValueByKey(secretKeyBean.key, secretKeyBean.`val`)
                }
                initSecretKeyList = true
            }.onFailure {
                initSecretKeyList = false
                LogUtils.d("服务器获取秘钥列表: 失败 ${it.message}")
            }
        }
        trySend(initSecretKeyList)
        channel.close()
        awaitClose { }
    }

    fun getSecretValueByKey(key: String, defaultValue: String): Flow<String> {
        val application = Utils.getApp()
        return initSecretKeyListFlow().flatMapConcat {
            application.dataStore.data.map { preferences ->
                preferences[stringPreferencesKey(key)] ?: defaultValue
            }.mapNotNull { JniUtils.decode(it) }
        }
    }

    /**
     * @sample
     *    SecretkeyUtils.getSecretValueByKey(activity, "", "", new Function1<String, Unit>() {
     *        @Override
     *        public Unit invoke(String s) {
     *            return null;
     *        }
     *    });
     *
     * @param key
     * @param defaultValue
     * @param resultCallBack
     */
    @JvmStatic
    fun LifecycleOwner.getSecretValueByKey(key: String, defaultValue: String, resultCallBack: (String) -> Unit) {
        lifecycleScope.launch {
            getSecretValueByKey(key, defaultValue).collectLatest {
                resultCallBack(it)
            }
        }
    }

    /**
     * 阿里云的秘钥一般分2种getSecretkey解密出来的值需要根据/分割
     * 此方法提供 accessKeyId和accessKeySecret
     *
     *
     * 皮卡智能的key不用做分割
     *
     * @param valueStr valueStr[0]-->accessKeyId
     * valueStr[1]-->accessKeySecret
     * @return
     */
    @JvmStatic
    fun formatKey(valueStr: String): Array<String> {
        return valueStr.split("/".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
    }

    /**
     * 获取秘钥，已解密
     *
     * @param baseCallBackListener
     */
    @Deprecated("请使用initSecretKeyList和getSecretValueByKey")
    @JvmStatic
    fun getSecretkeyList(baseCallBackListener: BaseCallBackListener<List<SecretKeyBean>>) {
        baseCallBackListener.onHandlerStart()
        val timestamp = System.currentTimeMillis()
        val nonce = GeneratorUtil.randomSequence(32)
        RetrofitUtils.build<KeyService>(BASE_SWITCH_KEY_URL)
            .getSecretKeys(AppUtils.getAppPackageName(), timestamp, nonce)
            .enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    try {
                        if (response.isSuccessful) {
                            val newSecreKeyList = arrayListOf<SecretKeyBean>()
                            val secretKeyResult = GsonUtils.fromJson(response.body()!!.string(), SecretKeyEntity::class.java)
                            for (next in secretKeyResult.data.list) {
                                newSecreKeyList.add(next.newInstance(`val` = JniUtils.decode(next.`val`)))
                            }
                            if (newSecreKeyList.isEmpty()) {
                                baseCallBackListener.onFailed("秘钥列表为空")
                                LogUtils.d("获取秘钥列表为空: ")
                            } else {
                                baseCallBackListener.onSuccess(newSecreKeyList)
                                LogUtils.d("解析秘钥列表成功: " + newSecreKeyList.size)
                            }
                        } else {
                            LogUtils.d("响应服务器失败: ")
                            baseCallBackListener.onFailed("响应服务器失败")
                        }
                    } catch (e: Exception) {
                        LogUtils.d(" 获取秘钥列表: 异常${e.message}".trimIndent())
                        baseCallBackListener.onFailed(" 获取秘钥列表: 异常 ${e.message}".trimIndent())
                        e.printStackTrace()
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, e: Throwable) {
                    LogUtils.d(" 获取秘钥: 失败${e.message}".trimIndent())
                    baseCallBackListener.onFailed(" 获取秘钥: 失败${e.message}".trimIndent())
                }
            })
    }

    /**
     * @param defaultSecretKey     默认秘钥，防止网络差获取不到值，哪里来==>http://ijj-admin.ijianji.cn/api/variable-list?nonce=8d8n7jW3AO85t3Y418m98t5FJ4BxaCZi&timestamp=1649489586197&app_id=自己包名
     * val的值就是defaultSecretKey
     *
     *
     * {
     * "request_id": "NtnUVkCyGZNfq4EA6uWW7nVyjSJQRiVE",
     * "code": 10000,
     * "data": {
     * "total": 3,
     * "list": [
     * {
     * "key": "public_key1",
     * "val": "j3KD4OlMwbumrKKnZO4e7DuTgEY9pn0yLAnqqob/GwY=\n",
     * "type": 1,
     * "desc": "sdasdasd"
     * }
     * ]
     * },
     * "msg": "获取成功"
     * }
     * @param keyName              key的值就是keyName
     * @param baseCallBackListener
     */
    @Deprecated("请使用initSecretKeyList和getSecretValueByKey")
    @JvmStatic
    fun getSecretkey(defaultSecretKey: String, keyName: String?, baseCallBackListener: BaseCallBackListener<String>) {
        getSecretkeyList(object : BaseCallBackListener<List<SecretKeyBean>> {
            override fun onSuccess(data: List<SecretKeyBean>) {
                for (secretKeyBean in data) {
                    if (TextUtils.equals(secretKeyBean.key, keyName)) {
                        baseCallBackListener.onSuccess(secretKeyBean.`val`)
                        LogUtils.d("获取秘钥: 服务端")
                        break
                    }
                }
            }

            override fun onFailed(error: String) {
                handleSecretkey(defaultSecretKey, baseCallBackListener)
                LogUtils.d("获取秘钥: 默认值")
            }

            override fun onHandlerStart() {
                baseCallBackListener.onHandlerStart()
            }
        })
    }

    private fun handleSecretkey(secreteStr: String, baseCallBackListener: BaseCallBackListener<String>) {
        baseCallBackListener.onSuccess(JniUtils.decode(secreteStr))
    }
}