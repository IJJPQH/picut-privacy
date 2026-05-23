package com.fenghuajueli.libbasecoreui.feedback;

public class FeedbackBean {
    private int feedback_type;
    private String feedback_msg;
    private String feedback_img;
    private String feedback_contact;

    public int getFeedback_type() {
        return feedback_type;
    }

    public void setFeedback_type(int feedback_type) {
        this.feedback_type = feedback_type;
    }

    public String getFeedback_msg() {
        return feedback_msg;
    }

    public void setFeedback_msg(String feedback_msg) {
        this.feedback_msg = feedback_msg;
    }

    public String getFeedback_img() {
        return feedback_img;
    }

    public void setFeedback_img(String feedback_img) {
        this.feedback_img = feedback_img;
    }

    public String getFeedback_contact() {
        return feedback_contact;
    }

    public void setFeedback_contact(String feedback_contact) {
        this.feedback_contact = feedback_contact;
    }
}
