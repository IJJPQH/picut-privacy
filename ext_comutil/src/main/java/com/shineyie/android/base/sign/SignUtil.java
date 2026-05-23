package com.shineyie.android.base.sign;

import com.shineyie.android.base.util.Md5Util;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class SignUtil {

    private static final String TAG = SignUtil.class.getSimpleName();

    /**
     * 签名得到签名字符串
     * @param param
     * @param secretKey
     * @return
     */
    public static String sign(BaseSignParam param, String secretKey) {
        if (param == null || secretKey == null) {
            throw new IllegalArgumentException("sign: the params can not be null");
        }
        List<String> listKey = new ArrayList<>();

        //first, the param's fields
        JSONObject jsonObject = null;
        try {
            jsonObject = new JSONObject(param.toJson());
            Iterator<String> keyIterator = jsonObject.keys();
            if (keyIterator != null) {
                String key = null;
                while (keyIterator.hasNext()) {
                    key = keyIterator.next();
                    if ("sign".contains(key)) {
                        //filter the sign self
                        continue;
                    }
                    listKey.add(key);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        //second, sort
        Collections.sort(listKey);

        //third, combine the string
        StringBuffer sb = new StringBuffer();
        for (String key : listKey) {
            sb.append(key);
            sb.append("=");
            try {
                sb.append(jsonObject.get(key).toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }
            sb.append("&");
        }

        //forth, add the secretkey
        sb.append("SecretKey=");
        sb.append(secretKey);

        //finally, sign
        String needSignStr = sb.toString();
        //System.out.println("needSignStr = " + needSignStr);
        try {
            String signedStr = Md5Util.getMd5OfBytes(needSignStr.getBytes("utf-8"));
            return signedStr.toUpperCase();
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }

        return null;
    }

}
