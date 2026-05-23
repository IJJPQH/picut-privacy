package com.shineyie.android.base.sign;

import com.google.gson.Gson;
import com.shineyie.android.base.entity.BaseEntity;

public class BaseSignParam extends BaseEntity {

    private long timestamp;
    private String nonce;
    private String sign;

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public String getSign() {
        return sign;
    }

    public void setSign(String sign) {
        this.sign = sign;
    }

}
