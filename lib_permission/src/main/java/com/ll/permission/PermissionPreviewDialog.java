package com.ll.permission;

import android.app.Dialog;
import android.app.UiModeManager;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;

import com.ll.permission.data.PermissionParis;

/**
 * 通用提示选择对话框
 */
public class PermissionPreviewDialog extends Dialog {

    private View.OnClickListener cancelListener;
    private View.OnClickListener confirmListener;
    //是否点击按钮时自动关闭对话框
    private boolean isAutoDismiss = true;
    private boolean canceledOnTouchOutside = true;

    private final PermissionParis paris;

    public PermissionPreviewDialog(@NonNull Context context, PermissionParis paris) {
        super(context, R.style.StyleBaseDialog);
        this.paris = paris;
    }

    public PermissionPreviewDialog(@NonNull Context context, PermissionParis paris, boolean canceledOnTouchOutside) {
        super(context, R.style.StyleBaseDialog);
        this.paris = paris;
        this.canceledOnTouchOutside = canceledOnTouchOutside;
    }

    public void setCancelListener(View.OnClickListener cancelListener) {
        this.cancelListener = cancelListener;
    }

    public void setConfirmListener(View.OnClickListener confirmListener) {
        this.confirmListener = confirmListener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_permission_preview);
        UiModeManager uiModeManager = (UiModeManager) getContext().getSystemService(Context.UI_MODE_SERVICE);
        if (uiModeManager.getNightMode() == UiModeManager.MODE_NIGHT_YES) {
            setDarkTheme();
        }
        initView();
    }

    public void setDarkTheme() {
        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvTop = findViewById(R.id.tvTop);
        findViewById(R.id.dialogRoot).setBackgroundResource(R.drawable.dialog_bg_dark);
        tvTitle.setTextColor(getContext().getResources().getColor(R.color.dialog_bg_color));
        tvTop.setTextColor(getContext().getResources().getColor(R.color.dialog_bg_color));
    }

    private void initView() {
        TextView tvContent = findViewById(R.id.tvContent);
        TextView tvCancel = findViewById(R.id.tvCancel);
        TextView tvConfirm = findViewById(R.id.tvConfirm);
        ImageView ivIcon = findViewById(R.id.ivIcon);
        findViewById(R.id.ivClose).setOnClickListener(v -> dismiss());
        tvContent.setText(paris.getDescription());
        ivIcon.setImageResource(paris.getRes());
        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(paris.getName());
        tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAutoDismiss) {
                    dismiss();
                }
                if (cancelListener != null) {
                    cancelListener.onClick(v);
                }
            }
        });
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
        setCanceledOnTouchOutside(canceledOnTouchOutside);
    }
}

