package com.fenghuajueli.module_host;

import android.os.Bundle;

import com.alibaba.android.arouter.facade.annotation.Route;
import com.fenghuajueli.module_host.databinding.ActivityMainBinding;
import com.fenghuajueli.module_route.CommonRoute;

@Route(path = CommonRoute.COMMON_MAIN)
public class MainActivity extends BaseMainActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}