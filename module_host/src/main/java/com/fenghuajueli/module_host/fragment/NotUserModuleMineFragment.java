package com.fenghuajueli.module_host.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.fenghuajueli.module_host.databinding.FragmentNotUserModuleMineBinding;

/**
 * 新包第一次一般都会没有用户系统的，所以新包就在这个基础上修改界面就行了
 */
public class NotUserModuleMineFragment extends Fragment {

    private FragmentNotUserModuleMineBinding binding;

    public static NotUserModuleMineFragment newInstance() {
        NotUserModuleMineFragment fragment = new NotUserModuleMineFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNotUserModuleMineBinding.inflate(getLayoutInflater());
        return binding.getRoot();
    }




}