package com.fenghuajueli.lib_pictureselect.activity;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.viewpager2.widget.ViewPager2;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import com.blankj.utilcode.util.ToastUtils;
import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.adapter.PreviewMaterialAdapter;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;
import com.fenghuajueli.lib_pictureselect.utils.QuickClickUtils;

import java.util.List;


/**
 * 素材预览页
 */
public class MaterialPreviewActivity extends BaseSelectActivity {

    private PreviewMaterialAdapter previewMaterialAdapter;

    private ViewPager2 materialPreviewContainer;
    private ConstraintLayout selectContainer;

    private ConstraintLayout rootView;
    private CheckBox checkbox;
    private TextView tvPosition;
    private ImageView ivClosePreview;
    private TextView tvSize, tvDpi;
    private int type = -1;// 0 全部分类 1 视频 2 图片  3 表示塑材库
    private int currentPosition = 0;
    private int categoryId = -1;
    private List<SelectMediaEntity> currentDataList;

    public static ChoiceMaterialListener choiceMaterialListener;

    public static void start(Context context, int type, int position) {
        Intent intent = new Intent(context, MaterialPreviewActivity.class);
        intent.putExtra("type", type);
        intent.putExtra("position", position);
        context.startActivity(intent);
    }

    public static void startForMaterial(Context context, int position, int categoryId) {
        Intent intent = new Intent(context, MaterialPreviewActivity.class);
        intent.putExtra("type", 3);
        intent.putExtra("position", position);
        intent.putExtra("categoryId", categoryId);
        context.startActivity(intent);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_material_preview);
        rootView = findViewById(R.id.rootView);
        materialPreviewContainer = findViewById(R.id.materialPreviewContainer);
        selectContainer = findViewById(R.id.selectContainer);
        checkbox = findViewById(R.id.checkbox);
        tvPosition = findViewById(R.id.tvPosition);
        tvSize = findViewById(R.id.tvSize);
        tvDpi = findViewById(R.id.tvDpi);
        ivClosePreview = findViewById(R.id.ivClosePreview);
        if (PhotoConfig.getInstance().getBtnCloseRes() > 0) {
            ivClosePreview.setImageResource(PhotoConfig.getInstance().getBtnCloseRes());
        }
        type = getIntent().getIntExtra("type", -1);
        currentPosition = getIntent().getIntExtra("position", 0);
        categoryId = getIntent().getIntExtra("categoryId", 0);
        if (type == 0) {
            initAdapter(MediaSelectDataUtils.allSelectMediaEntityList);
        } else if (type == 1) {
            initAdapter(MediaSelectDataUtils.videoSelectMediaEntityList);
        } else if (type == 2) {
            initAdapter(MediaSelectDataUtils.imageSelectMediaEntityList);
        } else if (type == 3) {
            if (categoryId != -1) {
                List<SelectMediaEntity> selectMediaEntities = MediaSelectDataUtils.materialLibMap.get(categoryId);
                if (selectMediaEntities != null) {
                    initAdapter(selectMediaEntities);
                } else {
                    finish();
                }

            } else {
                finish();
            }
        } else {
            finish();
        }
        ivClosePreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        if (PhotoConfig.getInstance().isDetailShowImgSize()) {
            findViewById(R.id.photoInfo).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.photoInfo).setVisibility(View.GONE);
            ConstraintSet set = new ConstraintSet();
            set.clone(rootView);
            set.connect(R.id.selectContainer, ConstraintSet.START, R.id.rootView, ConstraintSet.START);
            rootView.setConstraintSet(set);
        }
        if (PhotoConfig.getInstance().getDetailSelBtnBg() > 0) {
            selectContainer.setBackgroundResource(PhotoConfig.getInstance().getDetailSelBtnBg());
        }
        if (PhotoConfig.getInstance().getDetailSelBtnTxtColor() > 0) {
            checkbox.setTextColor(PhotoConfig.getInstance().getDetailSelBtnTxtColor());
        }
        if (PhotoConfig.getInstance().getDetailSelBtnCheckBoxBtn() > 0) {
            checkbox.setButtonDrawable(PhotoConfig.getInstance().getDetailSelBtnCheckBoxBtn());
        }
    }


    private void initAdapter(List<SelectMediaEntity> selectMediaEntities) {
        if (selectMediaEntities != null && selectMediaEntities.size() > 0) {
            currentDataList = selectMediaEntities;
            previewMaterialAdapter = new PreviewMaterialAdapter(this, selectMediaEntities);
            materialPreviewContainer.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
            materialPreviewContainer.setAdapter(previewMaterialAdapter);
            materialPreviewContainer.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                    super.onPageScrolled(position, positionOffset, positionOffsetPixels);
                }

                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    currentPosition = position;
                    tvPosition.setText(position + 1 + "/" + selectMediaEntities.size());
                    SelectMediaEntity entity = selectMediaEntities.get(position);
                    StringBuilder sb = new StringBuilder();
                    sb.append("(");
                    sb.append(entity.getSize()/1000);
                    sb.append("KB)");
                    tvSize.setText(sb.toString());
                    tvDpi.setText("(" + entity.getHeight() + " x " + entity.getWidth() + "px)");
                    checkIsSelected(position);
                    materialPreviewContainer.post(new Runnable() {
                        @Override
                        public void run() {
                            if (position - 1 >= 0) {
                                previewMaterialAdapter.notifyItemChanged(position - 1);
                            }
                            if (position + 1 < selectMediaEntities.size()) {
                                previewMaterialAdapter.notifyItemChanged(position + 1);
                            }
                        }
                    });
                }

                @Override
                public void onPageScrollStateChanged(int state) {
                    super.onPageScrollStateChanged(state);
                    previewMaterialAdapter.stopAllPlay();
                }
            });
            materialPreviewContainer.setCurrentItem(currentPosition, false);
            tvPosition.setText(currentPosition + 1 + "/" + selectMediaEntities.size());
            selectContainer.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (QuickClickUtils.isFastClick()) {
                        return;
                    }
                    if (currentPosition >= 0 && currentPosition < currentDataList.size()) {
                        SelectMediaEntity selectMediaEntity = currentDataList.get(currentPosition);
                        if (!selectMediaEntity.isChecked()) {
                            if (MediaSelectDataUtils.alreadySelectMediaEntityList.size() == PhotoConfig.getInstance().getMaxCount()) {
                                ToastUtils.showShort(getString(R.string.max_count_tips));
                                return;
                            }
                            selectMediaEntity.setChecked(true);
                            checkbox.setChecked(true);
                            MediaSelectDataUtils.alreadySelectMediaEntityList.add(selectMediaEntity);
                        } else {
                            selectMediaEntity.setChecked(false);
                            checkbox.setChecked(false);
                            MediaSelectDataUtils.alreadySelectMediaEntityList.remove(selectMediaEntity);
                        }
                    }
                }
            });
        } else {
            finish();
        }
    }

    private void checkIsSelected(int position) {
        if (position >= 0 && position < currentDataList.size()) {
            SelectMediaEntity selectMediaEntity = currentDataList.get(position);
            checkbox.setChecked(selectMediaEntity.isChecked());
            if (choiceMaterialListener != null) {
                choiceMaterialListener.onChoiceChange();
            }
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (previewMaterialAdapter != null) {
            previewMaterialAdapter.stopAllPlay();
        }
        choiceMaterialListener = null;
    }

    /**
     * 回调出去让主界面刷新
     */
    public interface ChoiceMaterialListener {
        void onChoiceChange();
    }
}