package com.shineyie.android.oss;

import com.shineyie.android.base.sign.SignUtil;
import com.shineyie.android.base.util.Md5Util;
import com.shineyie.android.base.util.StringUtil;
import com.shineyie.android.oss.entity.GetAllCategoryParam;
import com.shineyie.android.oss.entity.GetAllFirstResParam;
import com.shineyie.android.oss.entity.GetAppInfoParam;
import com.shineyie.android.oss.entity.GetFileUrlParam;
import com.shineyie.android.oss.entity.GetFilesParam;
import com.shineyie.android.oss.entity.GetOssKindsParam;
import com.shineyie.android.oss.entity.GetOssVideoListParam;
import com.shineyie.android.oss.entity.KdResourceParam;
import com.shineyie.android.oss.entity.MsAttachRecommendParam;
import com.shineyie.android.oss.entity.MsAttachResParam;
import com.shineyie.android.oss.entity.MsAttachResShowParam;
import com.shineyie.android.oss.entity.MsResourceParam;

class ParamHelper {

    private static String mAppId;

    public static void init(String appId) {
        mAppId = appId;
    }

    public static GetAppInfoParam createGetAppInfoParam() {
        GetAppInfoParam param = new GetAppInfoParam();
        param.setApp_id(mAppId);
        param.setTimestamp(System.currentTimeMillis());
        String nonce = StringUtil.getRandomString(16);
        param.setNonce(nonce);
        String secretKey = mAppId + nonce;
        try {
            secretKey = Md5Util.getMd5OfBytes(secretKey.getBytes("utf-8")).toUpperCase();
        } catch (Exception e) {
            e.printStackTrace();
        }
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetFileUrlParam createGetFileUrlParam(String accessKey, String secretKey, String fileId) {
        GetFileUrlParam param = new GetFileUrlParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setFile_id(fileId);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetOssKindsParam createGetOssKindsParam(String accessKey, String secretKey, String ruleId, int showAllFlag) {
        GetOssKindsParam param = new GetOssKindsParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setRule_id(ruleId);
        param.setShow_all(showAllFlag);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetOssVideoListParam createGetOssVideoListParam(String accessKey, String secretKey, String ruleId, int kindsId,
                                                            int page, int pageNum) {
        GetOssVideoListParam param = new GetOssVideoListParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setRule_id(ruleId);
        param.setKinds_id(kindsId);
        param.setPage(page);
        param.setPage_num(pageNum);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetAllCategoryParam createGetAllCategoryParam(String accessKey, String secretKey, int level, int parent_type,
                                                          int category_type, int is_test) {
        GetAllCategoryParam param = new GetAllCategoryParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setLevel(level);
        param.setParent_type(parent_type);
        param.setCategory_type(category_type);
        param.setIs_test(is_test);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static KdResourceParam createKdResourceParam(String accessKey, String secretKey, int is_online, int is_free,
                                                        int page, int page_num, int category_id, String tag) {
        KdResourceParam param = new KdResourceParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setIs_online(is_online);
        param.setIs_free(is_free);
        param.setPage(page);
        param.setPage_num(page_num);
        param.setCategory_id(category_id);
        param.setTag(tag);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static MsResourceParam createMsResourceParam(String accessKey, String secretKey, int is_online, int is_free,
                                                        int page, int page_num, int category_id, int is_pre) {
        MsResourceParam param = new MsResourceParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setIs_online(is_online);
        param.setIs_free(is_free);
        param.setPage(page);
        param.setPage_num(page_num);
        param.setCategory_id(category_id);
        param.setIs_pre(is_pre);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetFilesParam createGetFilesParam(String accessKey, String secretKey, int file_type, int res_id) {
        GetFilesParam param = new GetFilesParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setFile_type(file_type);
        param.setRes_id(res_id);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static MsAttachResParam createMsAttachResParam(String accessKey, String secretKey, int is_online, int is_free,
                                                         int page, int page_num, int category_id, int category_type, int is_pre) {
        MsAttachResParam param = new MsAttachResParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setIs_online(is_online);
        param.setIs_free(is_free);
        param.setPage(page);
        param.setPage_num(page_num);
        param.setCategory_id(category_id);
        param.setCategory_type(category_type);
        param.setIs_pre(is_pre);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static MsAttachRecommendParam createMsAttachRecommendParam(String accessKey, String secretKey, int is_online, int is_free,
                                                                int page, int page_num, int category_type, int is_pre) {
        MsAttachRecommendParam param = new MsAttachRecommendParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setIs_online(is_online);
        param.setIs_free(is_free);
        param.setPage(page);
        param.setPage_num(page_num);
        param.setCategory_type(category_type);
        param.setIs_pre(is_pre);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static MsAttachResShowParam createMsAttachResShowParam(String accessKey, String secretKey, int is_online, int is_free,
                                                                    int page, int page_num, int category_type, int is_pre) {
        MsAttachResShowParam param = new MsAttachResShowParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setIs_online(is_online);
        param.setIs_free(is_free);
        param.setPage(page);
        param.setPage_num(page_num);
        param.setCategory_type(category_type);
        param.setIs_pre(is_pre);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

    public static GetAllFirstResParam createGetAllFirstResParam(String accessKey, String secretKey) {
        GetAllFirstResParam param = new GetAllFirstResParam();
        param.setAccess_key(accessKey);
        param.setApp_id(mAppId);
        param.setNonce(StringUtil.getRandomString(16));
        param.setTimestamp(System.currentTimeMillis());
        String sign = SignUtil.sign(param, secretKey);
        param.setSign(sign);
        return param;
    }

}
