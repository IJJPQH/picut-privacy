package com.fenghuajueli.module_user.wxapi;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import com.blankj.utilcode.util.ToastUtils;
import com.fenghuajueli.lib_user_core.R;
import com.fenghuajueli.libbasecoreui.BaseApplication;
import com.fenghuajueli.libbasecoreui.constants.AppConfigInfo;
import com.fenghuajueli.libbasecoreui.constants.EventBusConstants;
import com.fenghuajueli.libbasecoreui.data.entity.eventbus.EventEntity;
import com.fenghuajueli.libbasecoreui.data.entity.goods.PayConfigManager;
import com.fenghuajueli.module_user.constants.PayConstant;
import com.fenghuajueli.module_user.utils.GoodsPriceUtil;
import com.tencent.mm.opensdk.modelbase.BaseReq;
import com.tencent.mm.opensdk.modelbase.BaseResp;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.IWXAPIEventHandler;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

import org.greenrobot.eventbus.EventBus;

public class WXPaymentActivity extends Activity implements IWXAPIEventHandler {

    private static final String TAG = "WXPayEntryActivity";

    private IWXAPI api;

    public static int pay = 1;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.wxpay_result_layout);
        System.out.println("onPayFinish===============");
        api = WXAPIFactory.createWXAPI(this, AppConfigInfo.WECHAT_APP_ID);
        api.handleIntent(getIntent(), this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        api.handleIntent(intent, this);
    }

    @Override
    public void onReq(BaseReq req) {
        System.out.println("onPayFinish==============="+ req.getType());
    }

    @Override
    public void onResp(BaseResp baseResp) {
        System.out.println("onPayFinish==============="+ baseResp.errCode);
        Log.d(TAG, "onPayFinish, errCode = " + baseResp.errCode);
        switch (baseResp.errCode) {
            case 0:
                //成功
                BaseApplication.getApplication().onPay(GoodsPriceUtil.goodsPrice);
                PayConfigManager.setConvertPayAmount(GoodsPriceUtil.goodsPrice);
                PayConfigManager.onPay();
                ToastUtils.showShort( "支付成功");
                PayConstant.goPay = false;
                EventBus.getDefault().post(new EventEntity(EventBusConstants.PAY_SUCCESS, null));
                break;
            case -1:
                //失败
                ToastUtils.showShort( "支付失败");
                EventBus.getDefault().post(new EventEntity(EventBusConstants.PAY_ERROR, null));
                break;
            case -2:
                //用户取消
                PayConstant.pay = 0;
                ToastUtils.showShort( "支付取消");
                EventBus.getDefault().post(new EventEntity(EventBusConstants.PAY_ERROR, null));
                break;
        }
        finish();
    }
}