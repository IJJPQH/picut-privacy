package com.fenghuajueli.lib_pictureselect.fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.adapter.PicturePagerAdapter;
import com.fenghuajueli.lib_pictureselect.adapter.SelectMediaTabAdapter;
import com.fenghuajueli.lib_pictureselect.constants.MediaType;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;

import net.lucode.hackware.magicindicator.MagicIndicator;
import net.lucode.hackware.magicindicator.ViewPagerHelper;
import net.lucode.hackware.magicindicator.buildins.commonnavigator.CommonNavigator;

import java.util.ArrayList;
import java.util.List;

/**
 * 本地相册媒体容器页
 */
public class LocalMediaContainerFragment extends Fragment {
    private List<String> tabTitleList;
    private ViewPager localViewPager;
    private MagicIndicator localTabView;
    private List<Fragment> fragmentList = new ArrayList<>();
    private PicturePagerAdapter picturePagerAdapter;
    private SelectPhotoFragment selectPhotoFragment;
    private SelectAllFragment selectAllFragment;
    private SelectVideoFragment selectVideoFragment;
    private SelectMediaTabAdapter selectMediaTabAdapter;

    public LocalMediaContainerFragment() {
    }

    public static LocalMediaContainerFragment newInstance() {
        return new LocalMediaContainerFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_local_media_container, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        localViewPager = view.findViewById(R.id.localViewPager);
        localTabView = view.findViewById(R.id.localTabView);
        initData();
    }

    private void initData() {
        for (SelectMediaEntity selectMediaEntity : MediaSelectDataUtils.allSelectMediaEntityList) {
            if (selectMediaEntity.getType() == MediaType.Type.VIDEO) {
                MediaSelectDataUtils.videoSelectMediaEntityList.add(selectMediaEntity);
            } else {
                MediaSelectDataUtils.imageSelectMediaEntityList.add(selectMediaEntity);
            }
        }
        tabTitleList = new ArrayList<>();
        tabTitleList.add(getString(R.string.select_tab_all));
        tabTitleList.add(getString(R.string.select_tab_video));
        tabTitleList.add(getString(R.string.select_tab_photo));
        selectAllFragment = SelectAllFragment.newInstance();
        selectPhotoFragment = SelectPhotoFragment.newInstance();
        selectVideoFragment = SelectVideoFragment.newInstance();
        fragmentList.add(selectAllFragment);
        fragmentList.add(selectVideoFragment);
        fragmentList.add(selectPhotoFragment);
        selectMediaTabAdapter = new SelectMediaTabAdapter(tabTitleList);
        selectMediaTabAdapter.setViewPager(localViewPager);
        CommonNavigator navigator = new CommonNavigator(getContext());
        navigator.setAdapter(selectMediaTabAdapter);
        navigator.setAdjustMode(true);
        localTabView.setNavigator(navigator);
        localViewPager.setOffscreenPageLimit(3);
        picturePagerAdapter = new PicturePagerAdapter(getChildFragmentManager(), fragmentList, FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        localViewPager.setAdapter(picturePagerAdapter);
        ViewPagerHelper.bind(localTabView, localViewPager);
    }


    public void refreshAllPosition() {
        if (selectAllFragment != null) {
            selectAllFragment.refreshPosition();
        }
        if (selectPhotoFragment != null) {
            selectPhotoFragment.refreshPosition();
        }
        if (selectVideoFragment != null) {
            selectVideoFragment.refreshPosition();
        }
    }

}