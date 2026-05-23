package com.fenghuajueli.module_user.activity.register;

import android.graphics.Color;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.alibaba.android.arouter.facade.annotation.Route;
import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.libbasecoreui.utils.QuickClickUtils;
import com.fenghuajueli.libbasecoreui.viewmodel.BaseViewModel;
import com.fenghuajueli.module_route.UserModuleRoute;
import com.fenghuajueli.module_user.R;
import com.fenghuajueli.module_user.activity.UserViewModelBaseActivity;
import com.fenghuajueli.module_user.databinding.ActivityRegisterBinding;
import com.fenghuajueli.module_user.model.UserViewModel;
import com.fenghuajueli.module_user.network.result.TemplateResult;


@Route(path = UserModuleRoute.USER_REGISTER)
public class RegisterActivity extends UserViewModelBaseActivity implements View.OnClickListener {

    ActivityRegisterBinding binding;
    private final UserViewModel userViewModel = new UserViewModel();

    private boolean pwdIsShow = false;
    private boolean pwdIsShow2 = false;

    @Override
    public BaseViewModel setBaseViewModel() {
        return userViewModel;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(this);
        binding.ivClose.setOnClickListener(this);
        binding.ivChangePwdStatus.setOnClickListener(this);
        binding.ivChangePwdStatus2.setOnClickListener(this);
        userViewModel.registerSuccess.observe(this, userInfoEntity -> {
            LogUtils.d("注册成功了--------------》");
//            UploadUtils.registerAction(RegisterActivity.this, getApplication(), false);
        });
        userViewModel.templateResult.observe(this, result -> {
            if (result instanceof TemplateResult.Success){
                String themeColors = ((TemplateResult.Success) result).getData().getTheme_color().getTheme_colors();
                binding.btnRegister.getBackground().setTint(Color.parseColor(themeColors));
            }
        });
    }

    @Override
    public void onClick(View view) {
        if (QuickClickUtils.isFastClick()) {
            return;
        }

        int viewId = view.getId();
        if (viewId == R.id.btnRegister) {
            register();
        } else if (viewId == R.id.ivClose) {
            finish();
        } else if (viewId == R.id.ivChangePwdStatus) {
            if (pwdIsShow) {
                binding.etInputPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.ivChangePwdStatus.setImageResource(R.mipmap.aa_icon_to_view);
            } else {
                binding.etInputPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.ivChangePwdStatus.setImageResource(R.mipmap.aa_icon_close_look_at);
            }
            pwdIsShow = !pwdIsShow;
            binding.etInputPassword.postInvalidate();
        } else if (viewId == R.id.ivChangePwdStatus2) {
            if (pwdIsShow2) {
                binding.etConfirmInputPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.ivChangePwdStatus2.setImageResource(R.mipmap.aa_icon_to_view);
            } else {
                binding.etConfirmInputPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                binding.ivChangePwdStatus2.setImageResource(R.mipmap.aa_icon_close_look_at);
            }
            pwdIsShow2 = !pwdIsShow2;
            binding.etConfirmInputPassword.postInvalidate();
        }
    }


    private void register() {
        if (userViewModel != null) {
            userViewModel.register(this, binding.etInputPhone.getText().toString().trim(),
                    binding.etInputPassword.getText().toString().trim(),
                    binding.etConfirmInputPhone.getText().toString().trim(),
                    binding.etConfirmInputPassword.getText().toString().trim());
        }
    }


}