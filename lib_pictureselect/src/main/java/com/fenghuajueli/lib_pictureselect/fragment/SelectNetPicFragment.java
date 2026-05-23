package com.fenghuajueli.lib_pictureselect.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.ConvertUtils;
import com.blankj.utilcode.util.LogUtils;

import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.activity.PictureSelectActivity;
import com.fenghuajueli.lib_pictureselect.adapter.PictureCategoryAdapter;
import com.fenghuajueli.lib_pictureselect.adapter.PictureSelectItemAdapter;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.entity.CategoryUseCase;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.interfaces.OnListItemListener;
import com.fenghuajueli.lib_pictureselect.utils.GridSpacingItemDecoration;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 选择网络图片界面
 */
public class SelectNetPicFragment extends Fragment {
    private static String TAG = "SelectNetPicFragment";
    private RecyclerView recyclerView;
    private RecyclerView rvCategoryView;
    private View contentView;
    private PictureSelectItemAdapter pictureSelectItemAdapter;
    private PictureCategoryAdapter categoryAdapter;
    private GridLayoutManager gridLayoutManager;
    private Thread thread1;//用于获取图片分类
    private Thread thread2;//用于对应分类的网络图片

    public static SelectNetPicFragment newInstance() {
        SelectNetPicFragment fragment = new SelectNetPicFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.i(TAG, "onCreateView: ==========>");
        contentView = inflater.inflate(R.layout.fragment_select_net_pic, container, false);
        recyclerView = contentView.findViewById(R.id.recyclerView);
        pictureSelectItemAdapter = new PictureSelectItemAdapter(getActivity(), new ArrayList<>());
        pictureSelectItemAdapter.setOnItemClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ((PictureSelectActivity)getActivity()).refreshAllItem();
            }
        });
        pictureSelectItemAdapter.setPreviewListener(new OnListItemListener<SelectMediaEntity>() {
            @Override
            public void onItemClick(int position, SelectMediaEntity data) {
                ((PictureSelectActivity) getActivity()).goPreview(2, position);
            }
        });
        gridLayoutManager = new GridLayoutManager(getActivity(), 3);
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(3, ConvertUtils.dp2px(14), true));
        recyclerView.setAdapter(pictureSelectItemAdapter);

        rvCategoryView = contentView.findViewById(R.id.rvCategoryView);
        categoryAdapter = new PictureCategoryAdapter(requireContext(), new ArrayList<>());
        rvCategoryView.setAdapter(categoryAdapter);
        categoryAdapter.setOnItemClickListener(new PictureCategoryAdapter.ItemClick() {
            @Override
            public void onClick(String id) {
                getPicData(id);
            }
        });
        getCategoryData();
        return contentView;
    }

    private void getCategoryData() {
        if (thread1 != null && !thread1.isInterrupted()){
            thread1.interrupt();
        }
        thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                List<CategoryUseCase> list = PhotoConfig.getInstance().getNetDataStore().getCategoryList();
                Log.i(TAG, "run: getCategoryData list size = " + list.size());
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        categoryAdapter.refreshData(list);
                        if (list != null && list.size() > 0) {
                            getPicData(list.get(0).getSubject_id());
                        }
                    }
                });
            }
        });
        thread1.start();
    }

    private void getPicData(String subjectId) {
        if (thread2 != null && !thread2.isInterrupted()){
            thread2.interrupt();
        }
        thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                List<SelectMediaEntity> list = PhotoConfig.getInstance().getNetDataStore().getNetPicList(subjectId);
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        MediaSelectDataUtils.imageSelectMediaEntityList = list;
                        pictureSelectItemAdapter.refreshData(list);
                    }
                });
            }
        });
        thread2.start();
    }

    public void refreshPosition(){
        if (pictureSelectItemAdapter!=null) {
            pictureSelectItemAdapter.refreshData(MediaSelectDataUtils.imageSelectMediaEntityList);
        }
    }
}