package com.ll.permission;

import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.annotation.NonNull;

/**
 * 通用提示选择对话框
 */
public class PermissionAfterDialog extends Dialog {

    private TextView tvContent;
    private TextView tvConfirm;

    private View.OnClickListener cancelListener;
    private View.OnClickListener confirmListener;
    //是否点击按钮时自动关闭对话框
    private boolean isAutoDismiss = true;

    private String paris;

    public PermissionAfterDialog(@NonNull Context context, String paris) {
        super(context, R.style.StyleBaseDialog);
        this.paris = paris;
    }

    public void setConfirmListener(View.OnClickListener confirmListener) {
        this.confirmListener = confirmListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_permission_after);
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.copyFrom(getWindow().getAttributes());
        layoutParams.y = 0;//设置顶部出现
        layoutParams.width = WindowManager.LayoutParams.MATCH_PARENT; // 设置宽度为全屏
        layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
        getWindow().setAttributes(layoutParams);

        UiModeManager uiModeManager = (UiModeManager) getContext().getSystemService(Context.UI_MODE_SERVICE);
        if (uiModeManager.getNightMode() == UiModeManager.MODE_NIGHT_YES) {
            setDarkTheme();
        }

        initView();
    }

    public void setDarkTheme() {
        setCanceledOnTouchOutside(false);
        TextView tvContent = findViewById(R.id.tvContent);
        findViewById(R.id.dialogRoot).setBackgroundResource(R.drawable.dialog_bg_dark);
        tvContent.setTextColor(getContext().getResources().getColor(R.color.dialog_bg_color));
    }

    private void initView() {
        tvContent = findViewById(R.id.tvContent);
        tvConfirm = findViewById(R.id.tvConfirm);
        findViewById(R.id.ivClose).setOnClickListener(v -> dismiss());
        tvContent.setText(paris);
        tvConfirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAutoDismiss) {
                    dismiss();
                }
                if (confirmListener != null) {
                    confirmListener.onClick(v);
                }
            }
        });
    }
}

