package com.fenghuajueli.libbasecoreui.data.entity.ad;

import com.google.gson.annotations.SerializedName;

/**
 * Create by linyue
 * Time:2023/2/15 20:52
 */
public class AdModeConfig {

    private Integer type;
    private SubConfig banner;
    private SubConfig pay_model;
    private SubConfig excitation;
    private SubConfig information;
    private SubConfig open_screen;
    private SubConfig insert_screen_full;
    private SubConfig insert_screen_half;
    private SubConfig click_model_function1;
    private SubConfig click_model_function2;
    private SubConfig click_model_function3;
    private SubConfig click_model_function4;
    private SubConfig click_model_function5;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public SubConfig getBanner() {
        return banner;
    }

    public void setBanner(SubConfig banner) {
        this.banner = banner;
    }

    public SubConfig getPay_model() {
        return pay_model;
    }

    public void setPay_model(SubConfig pay_model) {
        this.pay_model = pay_model;
    }

    public SubConfig getExcitation() {
        return excitation;
    }

    public void setExcitation(SubConfig excitation) {
        this.excitation = excitation;
    }

    public SubConfig getInformation() {
        return information;
    }

    public void setInformation(SubConfig information) {
        this.information = information;
    }

    public SubConfig getOpen_screen() {
        return open_screen;
    }

    public void setOpen_screen(SubConfig open_screen) {
        this.open_screen = open_screen;
    }

    public SubConfig getInsert_screen_full() {
        return insert_screen_full;
    }

    public void setInsert_screen_full(SubConfig insert_screen_full) {
        this.insert_screen_full = insert_screen_full;
    }

    public SubConfig getInsert_screen_half() {
        return insert_screen_half;
    }

    public void setInsert_screen_half(SubConfig insert_screen_half) {
        this.insert_screen_half = insert_screen_half;
    }

    public SubConfig getClick_model_function1() {
        return click_model_function1;
    }

    public void setClick_model_function1(SubConfig click_model_function1) {
        this.click_model_function1 = click_model_function1;
    }

    public SubConfig getClick_model_function2() {
        return click_model_function2;
    }

    public void setClick_model_function2(SubConfig click_model_function2) {
        this.click_model_function2 = click_model_function2;
    }

    public SubConfig getClick_model_function3() {
        return click_model_function3;
    }

    public void setClick_model_function3(SubConfig click_model_function3) {
        this.click_model_function3 = click_model_function3;
    }

    public SubConfig getClick_model_function4() {
        return click_model_function4;
    }

    public void setClick_model_function4(SubConfig click_model_function4) {
        this.click_model_function4 = click_model_function4;
    }

    public SubConfig getClick_model_function5() {
        return click_model_function5;
    }

    public void setClick_model_function5(SubConfig click_model_function5) {
        this.click_model_function5 = click_model_function5;
    }

    @Override
    public String toString() {
        return "AdModeConfig{" +
                "type=" + type +
                ", banner=" + banner +
                ", pay_model=" + pay_model +
                ", excitation=" + excitation +
                ", information=" + information +
                ", open_screen=" + open_screen +
                ", insert_screen_full=" + insert_screen_full +
                ", insert_screen_half=" + insert_screen_half +
                ", click_model_function1=" + click_model_function1 +
                ", click_model_function2=" + click_model_function2 +
                ", click_model_function3=" + click_model_function3 +
                ", click_model_function4=" + click_model_function4 +
                ", click_model_function5=" + click_model_function5 +
                '}';
    }

    public static class SubConfig{
        @SerializedName("switch")
        private int _switch;
        private int time_interval;
        private int pay_switch;
        private String dialog_paper;
        private int dialog_switch;
        private int ad_type;
        private int click_times;
        private int first_click;

        public int get_switch() {
            return _switch;
        }

        public void set_switch(int _switch) {
            this._switch = _switch;
        }

        public int getTime_interval() {
            return time_interval;
        }

        public void setTime_interval(int time_interval) {
            this.time_interval = time_interval;
        }

        public int getPay_switch() {
            return pay_switch;
        }

        public void setPay_switch(int pay_switch) {
            this.pay_switch = pay_switch;
        }

        public String getDialog_paper() {
            return dialog_paper;
        }

        public void setDialog_paper(String dialog_paper) {
            this.dialog_paper = dialog_paper;
        }

        public int getDialog_switch() {
            return dialog_switch;
        }

        public void setDialog_switch(int dialog_switch) {
            this.dialog_switch = dialog_switch;
        }

        public int getAd_type() {
            return ad_type;
        }

        public void setAd_type(int ad_type) {
            this.ad_type = ad_type;
        }

        public int getClick_times() {
            return click_times;
        }

        public void setClick_times(int click_times) {
            this.click_times = click_times;
        }

        public int getFirst_click() {
            return first_click;
        }

        public void setFirst_click(int first_click) {
            this.first_click = first_click;
        }

        @Override
        public String toString() {
            return "SubConfig{" +
                    "_switch=" + _switch +
                    ", time_interval=" + time_interval +
                    ", pay_switch=" + pay_switch +
                    ", dialog_paper='" + dialog_paper + '\'' +
                    ", dialog_switch=" + dialog_switch +
                    ", ad_type=" + ad_type +
                    ", click_times=" + click_times +
                    ", first_click=" + first_click +
                    '}';
        }
    }
}
