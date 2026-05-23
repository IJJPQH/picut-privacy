package com.shineyie.android.oss;

import android.content.Context;
import android.text.TextUtils;

import com.alibaba.sdk.android.oss.ClientConfiguration;
import com.alibaba.sdk.android.oss.ClientException;
import com.alibaba.sdk.android.oss.OSSClient;
import com.alibaba.sdk.android.oss.common.auth.OSSCredentialProvider;
import com.alibaba.sdk.android.oss.common.auth.OSSFederationCredentialProvider;
import com.alibaba.sdk.android.oss.common.auth.OSSFederationToken;

import com.google.gson.Gson;
import com.shineyie.android.base.util.AppUtil;
import com.shineyie.android.base.util.LogUtil;
import com.shineyie.android.oss.entity.AppInfo;
import com.shineyie.android.oss.entity.CategoryList;
import com.shineyie.android.oss.entity.DirInfo;
import com.shineyie.android.oss.entity.DirSubItemInfo;
import com.shineyie.android.oss.entity.GetAllFirstResRet;
import com.shineyie.android.oss.entity.GetAppInfoRet;
import com.shineyie.android.oss.entity.KdFilesInfo;
import com.shineyie.android.oss.entity.KdResList;
import com.shineyie.android.oss.entity.MsAttachResList;
import com.shineyie.android.oss.entity.MsCategoryList;
import com.shineyie.android.oss.entity.MsResList;
import com.shineyie.android.oss.entity.OssInfo;
import com.shineyie.android.oss.entity.VideoTutorialCategoryList;

import java.util.List;
import java.util.concurrent.CountDownLatch;

public class OssResManager {

    private static final String TAG = OssResManager.class.getSimpleName();

    private static OssResManager instance;

    private OssHttpHelper mOssHttpHelper;
    private OssPrefHelper mOssPrefHelper;
    private Context mContext;
    private AppInfo mAppInfo;
    private OssInfo mOssInfo;

    @Deprecated
    private OssResManager(Context context, boolean debug) {
        mContext = context;
        OssHttpHelper.init(context, debug);
        mOssHttpHelper = OssHttpHelper.getInstance();
        mOssPrefHelper = OssPrefHelper.getInstance(context);
        init();
    }

    private OssResManager(Context context, String baseUrl) {
        mContext = context;
        OssHttpHelper.init(context, baseUrl);
        mOssHttpHelper = OssHttpHelper.getInstance();
        mOssPrefHelper = OssPrefHelper.getInstance(context);
        init();
    }

    @Deprecated
    public synchronized static void init(Context context) {
        init(context, false);
    }

    @Deprecated
    public synchronized static void init(Context context, boolean debug) {
        if (instance != null) {
            return;
        }
        instance = new OssResManager(context, debug);
    }

    public synchronized static void init(Context context, String baseUrl) {
        if (instance != null) {
            return;
        }
        instance = new OssResManager(context, baseUrl);
    }

    public static OssResManager getInstance() {
        return instance;
    }

    private void init() {
        String appInfo = mOssPrefHelper.getAppInfo();
        if (!TextUtils.isEmpty(appInfo)) {
            mAppInfo = new Gson().fromJson(appInfo, AppInfo.class);
        }
        String ossInfo = mOssPrefHelper.getOssInfo();
        if (!TextUtils.isEmpty(ossInfo)) {
            mOssInfo = new Gson().fromJson(ossInfo, OssInfo.class);
        }
    }

    private OSSCredentialProvider createStsOSSCredentialProvider() {
        OSSCredentialProvider provider = new OSSFederationCredentialProvider() {
            @Override
            public OSSFederationToken getFederationToken() throws ClientException {
                LogUtil.i(TAG, "getFederationToken: CountDownLatch init");
                final CountDownLatch latch = new CountDownLatch(1);
                getAppInfo(new GetAppInfoCallback() {
                    @Override
                    public void onResult(boolean success) {
                        LogUtil.i(TAG, "getFederationToken: CountDownLatch countDown");
                        latch.countDown();
                    }
                });
                try {
                    LogUtil.i(TAG, "getFederationToken: CountDownLatch await");
                    latch.await();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                OSSFederationToken token = null;
                if (mOssInfo != null) {
                    token = new OSSFederationToken(mOssInfo.getAccessKeyId(),
                            mOssInfo.getAccessKeySecret(), mOssInfo.getSecurityToken(), mOssInfo.getExpiration());
                }
                return token;
            }
        };
        return provider;
    }

    /**
     * 获取APP信息接口
     * @param callback
     */
    private void getAppInfo(final GetAppInfoCallback callback) {
        mOssHttpHelper.getAppInfo(new OssHttpHelper.ICallback<GetAppInfoRet>() {
            @Override
            public void onResult(boolean success, GetAppInfoRet ret) {
                if (ret == null) {
                    LogUtil.e(TAG, "getAppInfo : onResult: the ret is null.");
                    if (callback != null) {
                        callback.onResult(false);
                    }
                    return;
                }
                mAppInfo = ret.getApp_info();
                mOssInfo = ret.getOss_info();
                mOssPrefHelper.saveAppInfo(mAppInfo.toJson());
                mOssPrefHelper.saveOssInfo(mOssInfo.toJson());
                if (callback != null) {
                    callback.onResult(true);
                }
            }
        });
    }

    /**
     * 创建通过sts鉴权模式来鉴权的ossclient
     * @param endPoint
     * @return
     */
    public OSSClient createStsOssClient(String endPoint) {
        OSSCredentialProvider provider = createStsOSSCredentialProvider();
        ClientConfiguration configuration = ClientConfiguration.getDefaultConf();
        String userAgent = mContext.getPackageName() + "/" + AppUtil.getAppVersionName(mContext);
        configuration.setUserAgentMark(userAgent);
        OSSClient ossClient = new OSSClient(mContext, endPoint, provider, configuration);
        return ossClient;
    }

    /**
     * 获取文件地址
     * @param fileId 文件在OSS上的路径
     * @param callback 接口回调，fileId所对应的文件地址会通过callback中的回调方法返回。获取失败时，返回的地址为空
     */
    public void getFileUrl(final String fileId, final OssHttpHelper.ICallback<String> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getFileUrl(fileId, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            mOssHttpHelper.getFileUrl(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), fileId, callback);
        }
    }

    /**
     * 获取ruleId对应目录下的目录
     * @param ruleId oss上bucket（这里默认为ijj-static这个bucket）目录下的某一子目录名
     */
    public void getOssKinds(final String ruleId, final OssHttpHelper.ICallback<List<DirInfo>> callback) {
        getOssKinds(ruleId, false, callback);
    }

    /**
     * 获取ruleId对应目录下的目录
     * @param ruleId oss上bucket（这里默认为ijj-static这个bucket）目录下的某一子目录名
     * @param showAll true：表示显示所有分类  false：不显示“测试”这个分类
     * @param callback
     */
    public void getOssKinds(final String ruleId, final boolean showAll, final OssHttpHelper.ICallback<List<DirInfo>> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getOssKinds(ruleId, showAll, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            int showAllFlag = showAll ? 1 : 0;
            mOssHttpHelper.getOssKinds(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), ruleId, showAllFlag, callback);
        }
    }

    /**
     * 获取卡点视频分类
     */
    public void getKadianKinds(OssHttpHelper.ICallback<List<DirInfo>> callback) {
        getKadianKinds(false, callback);
    }

    /**
     * 获取卡点视频分类
     * @param showall
     * @param callback
     */
    public void getKadianKinds(boolean showall, OssHttpHelper.ICallback<List<DirInfo>> callback) {
        getOssKinds(OssDirConst.IJJ_KADIAN, showall, callback);
    }

    /**
     * 获取oss指定kinds视频接口
     * @param ruleId
     * @param kindId
     * @param page
     * @param pageNum
     * @param callback
     */
    public void getOssVideoList(final String ruleId, final int kindId, final int page,
                                final int pageNum, final OssHttpHelper.ICallback<List<DirSubItemInfo>> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getOssVideoList(ruleId, kindId, page, pageNum, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            mOssHttpHelper.getOssVideoList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), ruleId,
                    kindId, page, pageNum, callback);
        }
    }

    /**
     * 获取卡点视频根目录下的某一子目录中的模板资源
     * @param kindId 卡点视频目录下的子目录名对应的id，由getKadianKinds这个接口返回
     * @param page
     * @param pageNum
     * @param callback
     */
    public void getOssKadianVideoList(final int kindId, final int page, final int pageNum,
                                      OssHttpHelper.ICallback<List<DirSubItemInfo>> callback) {
        getOssVideoList(OssDirConst.IJJ_KADIAN, kindId, page, pageNum, callback);
    }

    /**
     * 获取卡点资源所有分类接口
     * @param parent_type 为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    @Deprecated
    public void getKdAllCatergory(final int parent_type, final int is_test,
                                  final OssHttpHelper.ICallback<CategoryList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getKdAllCatergory(parent_type, is_test, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            int level = 1;
            if (parent_type != 0) {
                level = 0;
            }
            mOssHttpHelper.getKdAllCategory(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), level,
                    parent_type, is_test, callback);
        }
    }

    /**
     * 获取卡点的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    @Deprecated
    public void getKdFirstAllCategory(int is_test, OssHttpHelper.ICallback<CategoryList> callback) {
        getKdAllCatergory(0, is_test, callback);
    }

    /**
     * 获取卡点的所有第一级分类
     * @param is_test
     * @param callback
     */
    public void getKdFirstAllCategoryNew(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 1;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取美摄的parent_type下的所有分类
     * @param parent_type 为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param category_type 1为卡点，2为美摄，3为字体，4为背景图，5为音效
     * @param callback
     */
    public void getMsAllCategory(final int parent_type, final int is_test,
                                 final int category_type, final OssHttpHelper.ICallback<MsCategoryList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getMsAllCategory(parent_type, is_test, category_type, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            int level = 1;
            if (parent_type != 0) {
                level = 0;
            }
            mOssHttpHelper.getMsAllCategory(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), level,
                    parent_type, is_test, category_type, callback);
        }
    }

    /**
     * 获取美摄的parent_type下的所有分类
     * @param parent_type 为0时获取一级分类，为其他值时代表获取指定父分类下的子分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsAllCategory(final int parent_type, final int is_test,
                                 final OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 2;
        getMsAllCategory(parent_type, is_test, category_type, callback);
    }


    /**
     * 获取美摄的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        getMsAllCategory(0, is_test, callback);
    }

    /**
     * 获取美摄字体资源的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsFontFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 3;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取美摄背景样式资源的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsBgStyleFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 4;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取美摄音效资源的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsSoundEffectFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 5;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取卡点模板的某一个分类下的模板资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param tag 该值不为空时，则按该tag进行筛选，否则按category_id进行筛选
     * @param callback
     */
    public void getKdResList(final int page, final int page_num, final int category_id,
                             final String tag, final OssHttpHelper.ICallback<KdResList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getKdResList(page, page_num, category_id, tag, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            //只获取上架的
            int is_online = 1;
            //免费付费都获取
            int is_free = 0;
            mOssHttpHelper.getKdResList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), is_online, is_free, page,
                    page_num, category_id, tag, callback);
        }
    }

    /**
     * 获取美摄资源的某一个分类下的资源
     * @param getTest true:获取包含测试资源在内的所有资源  否则不包含测试资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param callback
     */
    public void getMsResList(final boolean getTest, final int page, final int page_num, final int category_id,
                             final OssHttpHelper.ICallback<MsResList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getMsResList(getTest, page, page_num, category_id, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            //只获取上架的
            int is_online = 1;
            //免费付费都获取
            int is_free = 0;
            int is_pre = 1;
            if (getTest) {
                is_pre = 2;
            }
            mOssHttpHelper.getMsResList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), is_online, is_free, page,
                    page_num, category_id, is_pre, callback);
        }
    }

    /**
     * 获取res_id对应的某一卡点模板下的所有文件信息
     * @param res_id
     * @param callback
     */
    public void getKdFiles(final int res_id, final OssHttpHelper.ICallback<KdFilesInfo> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getKdFiles(res_id, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            mOssHttpHelper.getKdFiles(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), res_id, callback);
        }
    }

    /**
     * 获取美摄附加资源
     * @param page
     * @param page_num
     * @param category_type 3 字体 4 背景图 5 音效 6 教程
     * @param category_id
     * @param getTest
     * @param callback
     */
    public void getMsAttachResList(final int page, final int page_num, final int category_type,
                                   final int category_id, final boolean getTest,
                                   final OssHttpHelper.ICallback<MsAttachResList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getMsAttachResList(page, page_num, category_type, category_id, getTest, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            //只获取上架的
            int is_online = 1;
            //免费付费都获取
            int is_free = 0;
            mOssHttpHelper.getMsAttachResList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), is_online, is_free, page,
                    page_num, category_id, category_type, getTest, callback);
        }
    }

    /**
     * 获取美摄附加资源：字体资源的某一个分类下的资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param callback
     */
    public void getMsFontResList(final int page, final int page_num, final int category_id,
                             final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        getMsAttachResList(page, page_num, 3, category_id, getTest, callback);
    }

    /**
     * 获取美摄附加资源：背景样式资源的某一个分类下的资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param callback
     */
    public void getMsBgStyleResList(final int page, final int page_num, final int category_id,
                                    final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        getMsAttachResList(page, page_num, 4, category_id, getTest, callback);
    }

    /**
     * 获取美摄附加资源：音效资源的某一个分类下的资源
     * @param page
     * @param page_num
     * @param category_id
     * @param getTest
     * @param callback
     */
    public void getMsSoundEffectResList(final int page, final int page_num, final int category_id,
                                    final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        getMsAttachResList(page, page_num, 5, category_id, getTest, callback);
    }

    /**
     * 获取某一类型资源下的推荐资源列表
     * @param page
     * @param page_num
     * @param category_type 3 字体 4 背景图 5音效 6 教程
     * @param getTest
     * @param callback
     */
    public void getMsAttachRecommendResList(final int page, final int page_num, final int category_type,
                                             final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getMsAttachRecommendResList(page, page_num, category_type, getTest, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            //只获取上架的
            int is_online = 1;
            //免费付费都获取
            int is_free = 0;
            mOssHttpHelper.getMsAttachRecommendResList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), is_online, is_free, page,
                    page_num, category_type, getTest, callback);
        }
    }

    /**
     * 获取音效推荐资源列表
     * @param page
     * @param page_num
     * @param getTest
     * @param callback
     */
    public void getSoundEffectRecommendResList(final int page, final int page_num, final boolean getTest,
                                               final OssHttpHelper.ICallback<MsAttachResList> callback) {
        int category_type = 5;
        getMsAttachRecommendResList(page, page_num, category_type, getTest, callback);
    }

    /**
     * 获取美摄组合字幕资源的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getMsCompoundCaptionFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 7;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取美摄附加资源：组合字幕资源的某一个分类下的资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param callback
     */
    public void getMsCompoundCaptionResList(final int page, final int page_num, final int category_id,
                                    final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        getMsAttachResList(page, page_num, 7, category_id, getTest, callback);
    }

    /**
     * 获取视频教程资源的所有第一级分类
     * @param is_test 1：表示返回测试分类 0：不返回测试分类
     * @param callback
     */
    public void getVideoTutorialFirstAllCategory(int is_test, OssHttpHelper.ICallback<MsCategoryList> callback) {
        int category_type = 6;
        getMsAllCategory(0, is_test, category_type, callback);
    }

    /**
     * 获取美摄附加资源：视频教程资源的某一个分类下的资源
     * @param page
     * @param page_num
     * @param category_id 目录id
     * @param callback
     */
    public void getVideoTutorialResList(final int page, final int page_num, final int category_id,
                                            final boolean getTest, final OssHttpHelper.ICallback<MsAttachResList> callback) {
        getMsAttachResList(page, page_num, 6, category_id, getTest, callback);
    }

    /**
     * 获取某一附件类型资源的分类及对应分类下某一页数据的列表
     * @param page
     * @param page_num
     * @param category_type 3 字体 4 背景图 5音效 6 教程
     * @param getTest
     * @param callback
     */
    public void getMsAttachResShowList(final int page, final int page_num, final int category_type,
                                            final boolean getTest, final OssHttpHelper.ICallback<VideoTutorialCategoryList> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getMsAttachResShowList(page, page_num, category_type, getTest, callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            //只获取上架的
            int is_online = 1;
            //免费付费都获取
            int is_free = 0;
            mOssHttpHelper.getMsAttachResShowList(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), is_online, is_free, page,
                    page_num, category_type, getTest, callback);
        }
    }

    /**
     * 获取视频教程附件类型资源的分类及对应分类下某一页数据的列表
     * @param page
     * @param page_num
     * @param getTest
     * @param callback
     */
    public void getVideoTutorialResShowList(final int page, final int page_num, final boolean getTest, final OssHttpHelper.ICallback<VideoTutorialCategoryList> callback) {
        int category_type = 6;
        getMsAttachResShowList(page, page_num, category_type, getTest, callback);
    }

    /**
     * 获取所有类型资源下的第一个资源（包含具体的资源及资源分类）
     * @param callback
     */
    public void getAllFirstRes(final OssHttpHelper.ICallback<GetAllFirstResRet> callback) {
        if (mAppInfo == null) {
            getAppInfo(new GetAppInfoCallback() {
                @Override
                public void onResult(boolean success) {
                    if (success) {
                        getAllFirstRes(callback);
                    } else {
                        if (callback != null) {
                            callback.onResult(false, null);
                        }
                    }
                }
            });
        } else {
            mOssHttpHelper.getAllFirstRes(mAppInfo.getAccess_key(), mAppInfo.getSecret_key(), callback);
        }
    }

    /**
     * getAppInfo接口回调
     */
    private interface GetAppInfoCallback {

        void onResult(boolean success);

    }

}
