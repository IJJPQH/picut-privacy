package com.fenghuajueli.libbasecoreui.mvp;

import android.content.res.Resources;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.blankj.utilcode.util.ToastUtils;

public abstract class LifecycleBaseActivity<P extends BasePresenter> extends BaseActivity implements BaseView {
    protected P presenter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        presenter = initPresenter();
        presenter.attachView(this);
        getLifecycle().addObserver(presenter);
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (presenter != null) {
            presenter.detachView();//在presenter中解绑释放view
            presenter = null;
        }
    }

    /**
     * 在子类中初始化对应的presenter
     *
     * @return 相应的presenter
     */
    public abstract P initPresenter();


    /**
     * 重写 getResource 方法，防止系统字体影响
     *
     * @return
     */
    @Override
    public Resources getResources() {//禁止app字体大小跟随系统字体大小调节
        Resources resources = super.getResources();
        if (resources != null && resources.getConfiguration().fontScale != 1.0f) {
            android.content.res.Configuration configuration = resources.getConfiguration();
            configuration.fontScale = 1.0f;
            resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        }
        return resources;
    }

    @Override
    public void showLoading() {
        showLoadingDialog();
    }

    @Override
    public void showLoading(String tips) {
        showLoadingDialog(tips);
    }

    @Override
    public void showShortToast(String tipsContent) {
        ToastUtils.showShort(tipsContent);
    }

    @Override
    public void showLongToast(String tipsContent) {
        ToastUtils.showLong(tipsContent);
    }

    @Override
    public void showEmptyContentView() {

    }

    @Override
    public void showEmptyContentView(String content) {

    }

    @Override
    public void hideLoading() {
        hideLoadingDialog();
    }

    @Override
    public void hideTipsDialog() {
        super.hideTipsDialog();
    }
}
