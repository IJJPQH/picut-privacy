package com.shineyie.android.base.entity;

import com.google.gson.Gson;

import java.io.Serializable;

public class BaseEntity implements Serializable {

    @Override
    public String toString() {
        return toJson();
    }

    public String toJson() {
        return new Gson().toJson(this);
    }

}
