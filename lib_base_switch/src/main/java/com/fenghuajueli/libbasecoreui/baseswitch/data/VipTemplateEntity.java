package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

/**
 * @Author: sz_ijj
 * @Date: 2024-03-19 16:34
 **/
public class VipTemplateEntity implements Parcelable {
    private Integer pay_template;
    private Integer pay_check_point;

    protected VipTemplateEntity(Parcel in) {
        if (in.readByte() == 0) {
            pay_template = null;
        } else {
            pay_template = in.readInt();
        }
        if (in.readByte() == 0) {
            pay_check_point = null;
        } else {
            pay_check_point = in.readInt();
        }
    }

    public static final Creator<VipTemplateEntity> CREATOR = new Creator<VipTemplateEntity>() {
        @Override
        public VipTemplateEntity createFromParcel(Parcel in) {
            return new VipTemplateEntity(in);
        }

        @Override
        public VipTemplateEntity[] newArray(int size) {
            return new VipTemplateEntity[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        if (pay_template == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(pay_template);
        }
        if (pay_check_point == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(pay_check_point);
        }
    }

    public Integer getPay_template() {
        return pay_template;
    }

    public void setPay_template(Integer pay_template) {
        this.pay_template = pay_template;
    }

    public Integer getPay_check_point() {
        return pay_check_point;
    }

    public void setPay_check_point(Integer pay_check_point) {
        this.pay_check_point = pay_check_point;
    }
}