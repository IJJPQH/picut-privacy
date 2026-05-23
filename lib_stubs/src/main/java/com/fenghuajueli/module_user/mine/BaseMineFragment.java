package com.fenghuajueli.module_user.mine;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.fenghuajueli.module_user.network.result.TemplateResult;
import androidx.lifecycle.ViewModel;

public class BaseMineFragment extends Fragment {
    protected MineViewModel viewModel = new MineViewModel();
    public static class MineViewModel extends ViewModel {
        public UserUiState userUiState = new UserUiState();
        public TemplateResult templateResult = new TemplateResult.Default();
        public String getUserName() { return ""; }
    }
    public static class UserUiState {
        public boolean payStatus = true;
        public boolean isLocalHead = false;
        public boolean isLogin = false;
        public boolean isVip = false;
        public String headIcon = "";
    }
    protected void toUserInfoContainer() {}
    protected void toVipContainer() {}
    protected void toUserFeedBack() {}
    protected void toClearCache() {}
    protected void toAllAgreement() {}
    protected void toAboutUs() {}
    protected void toContactServer() {}
}
