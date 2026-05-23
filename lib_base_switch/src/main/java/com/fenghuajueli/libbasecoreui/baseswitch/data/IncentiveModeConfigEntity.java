package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class IncentiveModeConfigEntity implements Parcelable {
    private final int incentiveSwitch ;
    private final int incentiveTimes;
    private final int incentiveStartSwitch;

    public IncentiveModeConfigEntity() {
        this.incentiveSwitch = 3;
        this.incentiveTimes = 0;
        this.incentiveStartSwitch = 0;
    }

    public IncentiveModeConfigEntity(int incentiveSwitch, int incentiveTimes, int incentiveStartSwitch) {
        this.incentiveSwitch = incentiveSwitch;
        this.incentiveTimes = incentiveTimes;
        this.incentiveStartSwitch = incentiveStartSwitch;
    }

    protected IncentiveModeConfigEntity(Parcel in) {
        incentiveSwitch = in.readInt();
        incentiveTimes = in.readInt();
        incentiveStartSwitch = in.readInt();
    }

    public static final Creator<IncentiveModeConfigEntity> CREATOR = new Creator<IncentiveModeConfigEntity>() {
        @Override
        public IncentiveModeConfigEntity createFromParcel(Parcel in) {
            return new IncentiveModeConfigEntity(in);
        }

        @Override
        public IncentiveModeConfigEntity[] newArray(int size) {
            return new IncentiveModeConfigEntity[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel dest, int flags) {
        dest.writeInt(incentiveSwitch);
        dest.writeInt(incentiveTimes);
        dest.writeInt(incentiveStartSwitch);
    }

    public int getIncentiveSwitch() {
        return incentiveSwitch;
    }

    public int getIncentiveTimes() {
        return incentiveTimes;
    }

    public int getIncentiveStartSwitch() {
        return incentiveStartSwitch;
    }

    @Override
    public String toString() {
        return "IncentiveModeConfigEntity{" +
                "incentiveStartSwitch=" + incentiveStartSwitch +
                ", incentiveSwitch=" + incentiveSwitch +
                ", incentiveTimes=" + incentiveTimes +
                '}';
    }
}
