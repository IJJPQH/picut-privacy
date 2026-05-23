package com.fenghuajueli.lib_pictureselect.dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.interfaces.OnRatioListener;

/**
 * 选择比例的对话框
 */
public class SelectRatioDialog extends Dialog implements View.OnClickListener {
    private static final int POINT16V9 = 1;
    private static final int POINT1V1 = 2;
    private static final int POINT9V16 = 4;
    private static final int POINT3V4 = 8;
    private static final int POINT4V3 = 16;
    private LinearLayout ratio_16v9_ll;
    private LinearLayout ratio_9v16_ll;
    private LinearLayout ratio_1v1_ll;
    private LinearLayout ratio_4v3_ll;
    private LinearLayout ratio_3v4_ll;
    private OnRatioListener onRatioListener;
    private ImageView ivCheck169;
    private ImageView ivCheck916;
    private ImageView ivCheck11;
    private ImageView ivCheck43;
    private ImageView ivCheck34;
    private TextView tvCancel;
    private TextView tvDetermine;

    private int currentRatio = POINT9V16;

    public SelectRatioDialog(@NonNull Context context, OnRatioListener onRatioListener) {
        super(context, R.style.StyleBaseDialog);
        this.onRatioListener = onRatioListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_fragment_select_ratio);
        ratio_16v9_ll = findViewById(R.id.ratio_16v9_ll);
        ratio_9v16_ll = findViewById(R.id.ratio_9v16_ll);
        ratio_1v1_ll = findViewById(R.id.ratio_1v1_ll);
        ratio_4v3_ll = findViewById(R.id.ratio_4v3_ll);
        ratio_3v4_ll = findViewById(R.id.ratio_3v4_ll);
        ivCheck169 = findViewById(R.id.ivCheck169);
        ivCheck916 = findViewById(R.id.ivCheck916);
        ivCheck11 = findViewById(R.id.ivCheck11);
        ivCheck43 = findViewById(R.id.ivCheck43);
        ivCheck34 = findViewById(R.id.ivCheck34);
        tvCancel = findViewById(R.id.tvCancel);
        tvDetermine = findViewById(R.id.tvDetermine);
        ratio_16v9_ll.setOnClickListener(this);
        ratio_9v16_ll.setOnClickListener(this);
        ratio_1v1_ll.setOnClickListener(this);
        ratio_4v3_ll.setOnClickListener(this);
        ratio_3v4_ll.setOnClickListener(this);
        tvCancel.setOnClickListener(this);
        tvDetermine.setOnClickListener(this);
    }

    @Override
    public void show() {
        super.show();
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
        getWindow().setAttributes(layoutParams);
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.ratio_16v9_ll) {
            currentRatio = POINT16V9;
            changeSelectStatus(ivCheck169, true);
            changeSelectStatus(ivCheck916, false);
            changeSelectStatus(ivCheck11, false);
            changeSelectStatus(ivCheck43, false);
            changeSelectStatus(ivCheck34, false);
        } else if (v.getId() == R.id.ratio_9v16_ll) {
            currentRatio = POINT9V16;
            changeSelectStatus(ivCheck169, false);
            changeSelectStatus(ivCheck916, true);
            changeSelectStatus(ivCheck11, false);
            changeSelectStatus(ivCheck43, false);
            changeSelectStatus(ivCheck34, false);
        } else if (v.getId() == R.id.ratio_1v1_ll) {
            currentRatio = POINT1V1;
            changeSelectStatus(ivCheck169, false);
            changeSelectStatus(ivCheck916, false);
            changeSelectStatus(ivCheck11, true);
            changeSelectStatus(ivCheck43, false);
            changeSelectStatus(ivCheck34, false);
        } else if (v.getId() == R.id.ratio_4v3_ll) {
            currentRatio = POINT4V3;
            changeSelectStatus(ivCheck169, false);
            changeSelectStatus(ivCheck916, false);
            changeSelectStatus(ivCheck11, false);
            changeSelectStatus(ivCheck43, true);
            changeSelectStatus(ivCheck34, false);
        } else if (v.getId() == R.id.ratio_3v4_ll) {
            currentRatio = POINT3V4;
            changeSelectStatus(ivCheck169, false);
            changeSelectStatus(ivCheck916, false);
            changeSelectStatus(ivCheck11, false);
            changeSelectStatus(ivCheck43, false);
            changeSelectStatus(ivCheck34, true);
        } else if (v.getId() == R.id.tvCancel) {
            dismiss();
        } else if (v.getId() == R.id.tvDetermine) {
            if (onRatioListener != null) {
                onRatioListener.onRatio(currentRatio);
            }
            dismiss();
        }
    }

    private void changeSelectStatus(ImageView checkView, boolean isSelect) {
        checkView.setImageResource(isSelect ? R.drawable.icon_checkbox_selection_02 : R.drawable.aa_icon_check_box_01);
    }
}
