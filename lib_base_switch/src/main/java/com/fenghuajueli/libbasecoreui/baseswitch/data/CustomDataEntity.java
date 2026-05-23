package com.fenghuajueli.libbasecoreui.baseswitch.data;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @Author: ll
 * @CreateTime: 2022/06/11 17:25
 */
public class CustomDataEntity implements Parcelable {
    private String title;
    private String content;
    private String channel;

    protected CustomDataEntity(Parcel in) {
        title = in.readString();
        content = in.readString();
        channel = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(title);
        dest.writeString(content);
        dest.writeString(channel);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<CustomDataEntity> CREATOR = new Creator<CustomDataEntity>() {
        @Override
        public CustomDataEntity createFromParcel(Parcel in) {
            return new CustomDataEntity(in);
        }

        @Override
        public CustomDataEntity[] newArray(int size) {
            return new CustomDataEntity[size];
        }
    };

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }
}
