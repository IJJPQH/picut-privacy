package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class ChannelUploadEntity implements Parcelable {

    private boolean needOppoOperation;
    private boolean needVivoOperation;
    private boolean needXiaomiOperation;

    protected ChannelUploadEntity(Parcel in) {
        needOppoOperation = in.readInt() == 1;
        needVivoOperation = in.readInt() == 1;
        needXiaomiOperation = in.readInt() == 1;
    }

    public static final Creator<ChannelUploadEntity> CREATOR = new Creator<ChannelUploadEntity>() {
        @Override
        public ChannelUploadEntity createFromParcel(Parcel in) {
            return new ChannelUploadEntity(in);
        }

        @Override
        public ChannelUploadEntity[] newArray(int size) {
            return new ChannelUploadEntity[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(needOppoOperation ? 1 : 0);
        dest.writeInt(needVivoOperation ? 1 : 0);
        dest.writeInt(needXiaomiOperation ? 1 : 0);
    }



    public boolean isNeedOppoOperation() {
        return needOppoOperation;
    }

    public void setNeedOppoOperation(boolean needOppoOperation) {
        this.needOppoOperation = needOppoOperation;
    }

    public boolean isNeedVivoOperation() {
        return needVivoOperation;
    }

    public void setNeedVivoOperation(boolean needVivoOperation) {
        this.needVivoOperation = needVivoOperation;
    }

    public boolean isNeedXiaomiOperation() {
        return needXiaomiOperation;
    }

    public void setNeedXiaomiOperation(boolean needXiaomiOperation) {
        this.needXiaomiOperation = needXiaomiOperation;
    }
}
