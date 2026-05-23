package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;

public class SwitchKeyEntity implements Parcelable {

    private String key;
    private String val;
    private int type;
    private String desc;

    public SwitchKeyEntity() {
    }

    protected SwitchKeyEntity(Parcel in) {
        key = in.readString();
        val = in.readString();
        type = in.readInt();
        desc = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(key);
        dest.writeString(val);
        dest.writeInt(type);
        dest.writeString(desc);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<SwitchKeyEntity> CREATOR = new Creator<SwitchKeyEntity>() {
        @Override
        public SwitchKeyEntity createFromParcel(Parcel in) {
            return new SwitchKeyEntity(in);
        }

        @Override
        public SwitchKeyEntity[] newArray(int size) {
            return new SwitchKeyEntity[size];
        }
    };

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getVal() {
        return val;
    }

    public void setVal(String val) {
        this.val = val;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public String toString() {
        return "SwitchKeyEntity{" +
                "key='" + key + '\'' +
                ", val='" + val + '\'' +
                ", type=" + type +
                ", desc='" + desc + '\'' +
                '}';
    }
}
