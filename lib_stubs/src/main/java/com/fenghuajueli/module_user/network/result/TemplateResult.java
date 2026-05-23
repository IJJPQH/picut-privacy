package com.fenghuajueli.module_user.network.result;

public class TemplateResult {
    public static class Default extends TemplateResult {
        public Default() {}
    }
    public static class Success extends TemplateResult {
        public DataModel data;
        public static class DataModel {
            public Images images;
            public static class Images {
                public int user_pic_member_opened;
                public int user_pic_member_notopened;
            }
        }
    }
}
