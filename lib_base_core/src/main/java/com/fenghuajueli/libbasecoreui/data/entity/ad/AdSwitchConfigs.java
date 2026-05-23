package com.fenghuajueli.libbasecoreui.data.entity.ad;

import java.util.List;

/**
 * Create by linyue
 * Time:2023/2/15 20:47
 *
 * val里面的数据模型
 */
public class AdSwitchConfigs {

    private List<AdTypeConfig> list;
    private int type;
    private List<AdModeConfig> mode;
    private int mode_type;

    public List<AdTypeConfig> getList() {
        return list;
    }

    public void setList(List<AdTypeConfig> list) {
        this.list = list;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<AdModeConfig> getMode() {
        return mode;
    }

    public void setMode(List<AdModeConfig> mode) {
        this.mode = mode;
    }

    public int getMode_type() {
        return mode_type;
    }

    public void setMode_type(int mode_type) {
        this.mode_type = mode_type;
    }

    @Override
    public String toString() {
        return "AdSwitchConfigs{" +
                "list=" + list +
                ", type=" + type +
                ", mode=" + mode +
                ", mode_type=" + mode_type +
                '}';
    }
}
