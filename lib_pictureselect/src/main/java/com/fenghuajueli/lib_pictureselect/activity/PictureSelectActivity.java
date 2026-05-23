package com.fenghuajueli.lib_pictureselect.activity;

import android.Manifest;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.core.view.WindowCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;

import com.blankj.utilcode.util.ConvertUtils;
import com.blankj.utilcode.util.FileUtils;
import com.blankj.utilcode.util.LogUtils;
import com.blankj.utilcode.util.ToastUtils;
import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.adapter.AlbumAdapter;
import com.fenghuajueli.lib_pictureselect.adapter.PictureBottomPreviewItemAdapter;
import com.fenghuajueli.lib_pictureselect.adapter.PicturePagerAdapter;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.constants.MediaType;
import com.fenghuajueli.lib_pictureselect.constants.PermissionExtKt;
import com.fenghuajueli.lib_pictureselect.dialog.HandlerVideoDialog;
import com.fenghuajueli.lib_pictureselect.dialog.SelectRatioDialog;
import com.fenghuajueli.lib_pictureselect.entity.AlbumEntity;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.fragment.LocalMediaContainerFragment;
import com.fenghuajueli.lib_pictureselect.fragment.SelectAllFragment;
import com.fenghuajueli.lib_pictureselect.fragment.SelectNetPicFragment;
import com.fenghuajueli.lib_pictureselect.fragment.SelectPhotoFragment;
import com.fenghuajueli.lib_pictureselect.fragment.SelectVideoFragment;
import com.fenghuajueli.lib_pictureselect.interfaces.OnListItemListener;
import com.fenghuajueli.lib_pictureselect.interfaces.OnRatioListener;
import com.fenghuajueli.lib_pictureselect.interfaces.OnRatioResultListener;
import com.fenghuajueli.lib_pictureselect.utils.FileQUtils;
import com.fenghuajueli.lib_pictureselect.utils.HorizontalItemDecoration;
import com.fenghuajueli.lib_pictureselect.utils.LoadThumbnailUtils;
import com.fenghuajueli.lib_pictureselect.utils.MediaLoadManager;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;
import com.ll.permission.AllowPermissionUseCase;
import com.ll.permission.data.PermissionCase;
import com.ll.permission.data.PermissionParis;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.ObservableOnSubscribe;
import io.reactivex.Observer;
import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.annotations.NonNull;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

public class PictureSelectActivity extends BaseSelectActivity implements MaterialPreviewActivity.ChoiceMaterialListener {

    private ViewPager viewPager;
    private List<Fragment> fragmentList = new ArrayList<>();
    private PicturePagerAdapter picturePagerAdapter;
    private SelectPhotoFragment selectPhotoFragment;
    private SelectNetPicFragment selectNetPicFragment;
    private SelectAllFragment selectAllFragment;
    private SelectVideoFragment selectVideoFragment;
    private TextView tvGoNext;
    private TextView tvCountTips;
    private TextView tvCanSelectCount;
    private ImageView ivClose;
    private RecyclerView bottomRecyclerView;
    private PictureBottomPreviewItemAdapter pictureBottomPreviewItemAdapter;
    private HandlerVideoDialog handlerVideoDialog;
    private String cachePath;
    // 两次点击按钮之间的点击间隔不能少于1000毫秒
    private static final int MIN_CLICK_DELAY_TIME = 500;
    private static long lastClickTime;
    private int currentRatio = -1;
    private SelectRatioDialog selectRatioDialog;
    private LocalMediaContainerFragment localMediaContainerFragment;
    private TextView tvAlbumName;
    private TextView tvSingleSelectName;
    private RecyclerView rvAlbumView;
    private AlbumAdapter albumAdapter;
    private int currentTabPosition = 0;


    private ActivityResultLauncher<Intent> allFileManaPermLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_picture_select);
        if (!TextUtils.isEmpty(PhotoConfig.getInstance().getStatusBarColor())) {
            Window window = getWindow();
            if (window != null) {
                window.setStatusBarColor(Color.parseColor(PhotoConfig.getInstance().getStatusBarColor()));
                WindowCompat.getInsetsController(window, window.getDecorView()).setAppearanceLightStatusBars(true);
            }
        }
        initView();

        PermissionExtKt.requestPermission(this, () -> {
            mainCode();
            return null;
        });
    }

    private void mainCode() {
        showLoadingDialog();
        LoadThumbnailUtils.getInstance().setApplication(getApplication());
        initAlbumAdapter();
        rvAlbumView.post(new Runnable() {
            @Override
            public void run() {
                loadMedia();
            }
        });
    }


    private void loadMedia() {
        Observable.create(new ObservableOnSubscribe<List<SelectMediaEntity>>() {

                    @Override
                    public void subscribe(@NonNull ObservableEmitter<List<SelectMediaEntity>> emitter) throws Exception {
                        cachePath = getExternalFilesDir(Environment.DIRECTORY_PICTURES).getPath() + File.separator;
                        FileUtils.createOrExistsDir(cachePath);
                        MediaSelectDataUtils.alreadySelectMediaEntityList.clear();
                        MediaSelectDataUtils.allSelectMediaEntityList.clear();
                        MediaSelectDataUtils.imageSelectMediaEntityList.clear();
                        MediaSelectDataUtils.videoSelectMediaEntityList.clear();
                        List<SelectMediaEntity> data = MediaLoadManager.loadAllMediaData(PictureSelectActivity.this,
                                PhotoConfig.getInstance().getMode());
                        if (PhotoConfig.getInstance().getFilterMediaList() != null) {
                            Iterator<SelectMediaEntity> iterator = data.iterator();
                            List<String> filterMediaList = PhotoConfig.getInstance().getFilterMediaList();
                            while (iterator.hasNext()) {
                                SelectMediaEntity selectMediaEntity = iterator.next();
                                for (String s : filterMediaList) {
                                    if (TextUtils.equals(selectMediaEntity.getUri(), s)) {
                                        iterator.remove();
                                    }
                                }
                            }
                        }
                        MediaSelectDataUtils.originAllMediaEntityList = data;
                        MediaSelectDataUtils.allSelectMediaEntityList.addAll(MediaSelectDataUtils.originAllMediaEntityList);
                        MediaSelectDataUtils.handlerAlbumData();
                        emitter.onNext(MediaSelectDataUtils.allSelectMediaEntityList);
                    }
                }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<List<SelectMediaEntity>>() {
                    @Override
                    public void onSubscribe(@NonNull Disposable d) {

                    }

                    @Override
                    public void onNext(@NonNull List<SelectMediaEntity> selectMediaEntities) {
                        initData();
                    }

                    @Override
                    public void onError(@NonNull Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }

    private void initData() {
        fragmentList.clear();
        if (PhotoConfig.getInstance().getMode() == PhotoConfig.Mode.VIDEO) {
            tvAlbumName.setVisibility(View.GONE);
            tvSingleSelectName.setVisibility(View.VISIBLE);
            MediaSelectDataUtils.videoSelectMediaEntityList.addAll(MediaSelectDataUtils.allSelectMediaEntityList);
            tvSingleSelectName.setText(getString(R.string.select_tab_video));
            selectVideoFragment = SelectVideoFragment.newInstance();
            fragmentList.add(selectVideoFragment);
        } else if (PhotoConfig.getInstance().getMode() == PhotoConfig.Mode.PHOTO || PhotoConfig.getInstance().getMode() == PhotoConfig.Mode.GIF) {
            tvAlbumName.setVisibility(View.GONE);
            tvSingleSelectName.setVisibility(View.VISIBLE);
            MediaSelectDataUtils.imageSelectMediaEntityList.addAll(MediaSelectDataUtils.allSelectMediaEntityList);
            tvSingleSelectName.setText(getString(R.string.select_tab_photo));
            selectPhotoFragment = SelectPhotoFragment.newInstance();
            fragmentList.add(selectPhotoFragment);
        } else if (PhotoConfig.getInstance().getMode() == PhotoConfig.Mode.NET_PIC) {
            tvAlbumName.setVisibility(View.GONE);
            tvSingleSelectName.setVisibility(View.VISIBLE);
            MediaSelectDataUtils.imageSelectMediaEntityList.addAll(MediaSelectDataUtils.allSelectMediaEntityList);
            tvSingleSelectName.setText(getString(R.string.select_tab_photo));
            selectNetPicFragment = SelectNetPicFragment.newInstance();
            fragmentList.add(selectNetPicFragment);
        } else {
            tvAlbumName.setVisibility(View.VISIBLE);
            tvSingleSelectName.setVisibility(View.GONE);
            localMediaContainerFragment = LocalMediaContainerFragment.newInstance();
            fragmentList.add(localMediaContainerFragment);
            tvAlbumName.setText(getString(R.string.select_tab_all));
            tvAlbumName.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (currentTabPosition != 0) {
                        currentTabPosition = 0;
                        viewPager.setCurrentItem(0, false);
                        changSelectStatus();
                    } else {
                        if (rvAlbumView.getVisibility() == View.VISIBLE) {
                            rvAlbumView.setVisibility(View.GONE);
                        } else {
                            rvAlbumView.setVisibility(View.VISIBLE);
                        }
                    }
                }
            });
            if (albumAdapter != null) {
                albumAdapter.refreshData(MediaSelectDataUtils.albumEntityList);
            }
        }
        if (PhotoConfig.getInstance().getBtnImportBg() > 0) {
            tvGoNext.setBackgroundResource(PhotoConfig.getInstance().getBtnImportBg());
        }
        if (!TextUtils.isEmpty(PhotoConfig.getInstance().getBtnImportText())) {
            tvGoNext.setText(PhotoConfig.getInstance().getBtnImportText());
        }
        if (PhotoConfig.getInstance().getBtnImportTextSelColor() != -1) {
            tvGoNext.setTextColor(PhotoConfig.getInstance().getBtnImportTextSelColor());
        } else {
            tvGoNext.setTextColor(Color.parseColor("#ffffff"));
        }
        viewPager.setOffscreenPageLimit(3);
        tvCountTips.setText(getString(R.string.select_count_photo_tips, PhotoConfig.getInstance().getMinCount()));
        tvCanSelectCount.setText(getString(R.string.select_can_count_photo_tips, PhotoConfig.getInstance().getMaxCount()));
        picturePagerAdapter = new PicturePagerAdapter(getSupportFragmentManager(), fragmentList,
                FragmentPagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        viewPager.setAdapter(picturePagerAdapter);
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                currentTabPosition = position;
                changSelectStatus();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        hideLoadingDialog();
        initBottomAdapter();
    }

    private void initView() {
        viewPager = findViewById(R.id.viewPager);
        tvGoNext = findViewById(R.id.tvGoNext);
        tvCountTips = findViewById(R.id.tvCountTips);
        tvCanSelectCount = findViewById(R.id.tvCanSelectCount);
        bottomRecyclerView = findViewById(R.id.bottomRecyclerView);
        ivClose = findViewById(R.id.ivClose);
        if (PhotoConfig.getInstance().getBtnCloseRes() > 0) {
            ivClose.setImageResource(PhotoConfig.getInstance().getBtnCloseRes());
        }
        tvAlbumName = findViewById(R.id.tvAlbumName);
        tvSingleSelectName = findViewById(R.id.tvSingleSelectName);
        rvAlbumView = findViewById(R.id.rvAlbumView);
        tvGoNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isFastClick()) {
                    return;
                }
                if (MediaSelectDataUtils.alreadySelectMediaEntityList.size() < PhotoConfig.getInstance().getMinCount()) {
                    ToastUtils.showShort(getString(R.string.select_count_small_mincount, PhotoConfig.getInstance().getMinCount()));
                    return;
                }
                if (PhotoConfig.getInstance().isShowSelectRatio()) {
                    showSelectRatioDialog();
                } else {
                    handlerClick();
                }
            }
        });
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void changSelectStatus() {
        if (currentTabPosition == 0) {
            tvAlbumName.setTextColor(Color.BLACK);
        } else {
            tvAlbumName.setTextColor(Color.parseColor("#999999"));
        }
    }

    private void showSelectRatioDialog() {
        hideRatioDialog();
        selectRatioDialog = new SelectRatioDialog(this, new OnRatioListener() {
            @Override
            public void onRatio(int ratio) {
                currentRatio = ratio;
                handlerClick();
            }
        });
        selectRatioDialog.show();
    }


    private void hideRatioDialog() {
        if (selectRatioDialog != null) {
            selectRatioDialog.dismiss();
            selectRatioDialog = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (rvAlbumView != null && rvAlbumView.getVisibility() == View.VISIBLE) {
            rvAlbumView.setVisibility(View.GONE);
            return;
        }
        super.onBackPressed();
    }

    private void handlerClick() {
        if (PhotoConfig.getInstance().getOnSelectResultListener() != null) {
            List<SelectMediaEntity> resultList = new ArrayList<>(MediaSelectDataUtils.alreadySelectMediaEntityList);
            if (PhotoConfig.getInstance().isCopyToPrivate()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    moveVideo(resultList);
                } else {
                    callBack(resultList);
                }
            } else {
                callBack(resultList);
            }
        }
    }

    /**
     * 不进行copy时 设置androidQpath为原始路径
     *
     * @param resultList
     */
    private void callBack(List<SelectMediaEntity> resultList) {
        for (SelectMediaEntity selectMediaEntity : resultList) {
            selectMediaEntity.setAndroidQPath(selectMediaEntity.getPath());
        }
        if (PhotoConfig.getInstance().getOnSelectResultListener() instanceof OnRatioResultListener) {
            ((OnRatioResultListener<List<SelectMediaEntity>>) PhotoConfig.getInstance().getOnSelectResultListener())
                    .onRatioResult(currentRatio, resultList);
        } else {
            PhotoConfig.getInstance().getOnSelectResultListener().onResult(resultList);
        }
        PhotoConfig.getInstance().setOnSelectResultListener(null);
        finish();
    }

    private void showHandlerDialog() {
        if (handlerVideoDialog != null) {
            handlerVideoDialog.dismiss();
            handlerVideoDialog = null;
        }
        handlerVideoDialog = new HandlerVideoDialog(PictureSelectActivity.this);
        handlerVideoDialog.setCancelable(false);
        handlerVideoDialog.show();
    }

    private void hideHandlerDialog() {
        if (handlerVideoDialog != null) {
            handlerVideoDialog.dismiss();
            handlerVideoDialog = null;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAllItem();
    }


    /**
     * 刷新所有的页面
     */
    public void refreshAllItem() {
        if (localMediaContainerFragment != null) {
            localMediaContainerFragment.refreshAllPosition();
        }
        refreshAllPosition();
        refreshPhotoPosition();
        refreshVideoPosition();
    }

    private void moveVideo(List<SelectMediaEntity> resultList) {
        showHandlerDialog();
        Observable.create(new ObservableOnSubscribe<Boolean>() {

                    @Override
                    public void subscribe(ObservableEmitter<Boolean> emitter) throws Exception {
                        boolean isSuccess = true;
                        //将文件拷贝到缓存目录使用
                        for (int i = 0; i < resultList.size(); i++) {
                            SelectMediaEntity selectMediaEntity = resultList.get(i);
//                    LogUtils.d("选择文件的地址：" + selectMediaEntity.getPath());
                            String filePath = cachePath + selectMediaEntity.getMediaName();
                            File file = new File(filePath);
                            if (!file.exists()) {
                                String path = FileQUtils.moveFileToPrivate(PictureSelectActivity.this, Uri.parse(resultList.get(i).getUri()), cachePath);
                                if (TextUtils.isEmpty(path)) {
                                    isSuccess = false;
                                    break;
                                } else {
                                    resultList.get(i).setAndroidQPath(path);
                                }
                            } else {
                                LogUtils.d("文件大小：" + file.length() + "---->" + selectMediaEntity.getSize());
                                if (file.length() == selectMediaEntity.getSize()) {
                                    resultList.get(i).setAndroidQPath(filePath);
                                    LogUtils.d("文件已经存在不需要在拷贝-------------》" + selectMediaEntity.getMediaName());
                                } else {
                                    String path = FileQUtils.moveFileToPrivate(PictureSelectActivity.this, Uri.parse(resultList.get(i).getUri()), cachePath);
                                    if (TextUtils.isEmpty(path)) {
                                        isSuccess = false;
                                        break;
                                    } else {
                                        resultList.get(i).setAndroidQPath(path);
                                    }
                                    LogUtils.d("文件已经存在但不完整-------------》" + selectMediaEntity.getMediaName());
                                }
                            }
                            setProgress((int) ((i / (double) resultList.size()) * 100), i);
                        }
                        emitter.onNext(isSuccess);
                    }
                }).subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(new Observer<Boolean>() {
                    @Override
                    public void onSubscribe(Disposable d) {

                    }

                    @Override
                    public void onNext(Boolean isSuccess) {
                        if (isSuccess) {
                            hideHandlerDialog();
                            if (PhotoConfig.getInstance().getOnSelectResultListener() instanceof OnRatioResultListener) {
                                ((OnRatioResultListener<List<SelectMediaEntity>>) PhotoConfig.getInstance().getOnSelectResultListener())
                                        .onRatioResult(currentRatio, resultList);
                            } else {
                                PhotoConfig.getInstance().getOnSelectResultListener().onResult(resultList);
                            }
                            PhotoConfig.getInstance().setOnSelectResultListener(null);
                            finish();
                        } else {
                            hideHandlerDialog();
                            ToastUtils.showShort(getString(R.string.material_select_error));
                        }
                    }

                    @Override
                    public void onError(Throwable e) {

                    }

                    @Override
                    public void onComplete() {

                    }
                });
    }


    /**
     * 设置进度
     *
     * @param progress
     * @param currentPosition
     */
    public void setProgress(int progress, int currentPosition) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (handlerVideoDialog != null) {
                    handlerVideoDialog.setProgress(progress, currentPosition);
                }
            }
        });
    }


    @Override
    protected void onDestroy() {
        MediaSelectDataUtils.clearAll();
        LoadThumbnailUtils.getInstance().removeListener();
//        PhotoSelectorBuilder.destroy();
        hideLoadingDialog();
        hideHandlerDialog();
        hideRatioDialog();
        super.onDestroy();
    }

    private void initBottomAdapter() {
        pictureBottomPreviewItemAdapter = new PictureBottomPreviewItemAdapter(this, MediaSelectDataUtils.alreadySelectMediaEntityList);
        pictureBottomPreviewItemAdapter.setOnItemClickListener(new OnListItemListener<SelectMediaEntity>() {
            @Override
            public void onItemClick(int position, SelectMediaEntity data) {
                refreshAllItem();
            }
        });
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setOrientation(RecyclerView.HORIZONTAL);
        bottomRecyclerView.addItemDecoration(new HorizontalItemDecoration(ConvertUtils.dp2px(12)));
        bottomRecyclerView.setLayoutManager(layoutManager);
        bottomRecyclerView.setAdapter(pictureBottomPreviewItemAdapter);
    }


    public void refreshAllPosition() {
        if (selectAllFragment != null) {
            selectAllFragment.refreshPosition();
        }
        setStatus();
    }


    public void refreshPhotoPosition() {
        if (selectPhotoFragment != null) {
            selectPhotoFragment.refreshPosition();
        }
        setStatus();
    }

    public void refreshNetPicPosition() {
        if (selectNetPicFragment != null) {
            selectNetPicFragment.refreshPosition();
        }
        setStatus();
    }


    public void refreshVideoPosition() {
        if (selectVideoFragment != null) {
            selectVideoFragment.refreshPosition();
        }
        setStatus();
    }

    private void setStatus() {
        if (MediaSelectDataUtils.alreadySelectMediaEntityList.size() > 0) {
            bottomRecyclerView.setVisibility(View.VISIBLE);
            tvGoNext.setSelected(true);
            tvGoNext.setAlpha(1.0f);
        } else {
            bottomRecyclerView.setVisibility(View.GONE);
            tvGoNext.setSelected(false);
            tvGoNext.setAlpha(0.5f);
        }
        if (pictureBottomPreviewItemAdapter != null) {
            pictureBottomPreviewItemAdapter.refreshData(MediaSelectDataUtils.alreadySelectMediaEntityList);
        }
    }

    public boolean isFastClick() {
        boolean flag = false;
        long curClickTime = System.currentTimeMillis();
        if ((curClickTime - lastClickTime) <= MIN_CLICK_DELAY_TIME) {
            flag = true;
        }
        lastClickTime = curClickTime;
        return flag;
    }

    public void goPreview(int type, int position) {
        MaterialPreviewActivity.choiceMaterialListener = this;
        MaterialPreviewActivity.start(this, type, position);
    }


    public void goMaterialLibPreview(int position, int categoryId) {
        MaterialPreviewActivity.choiceMaterialListener = this;
        MaterialPreviewActivity.startForMaterial(this, position, categoryId);
    }

    @Override
    public void onChoiceChange() {
        refreshAllItem();
        setStatus();
    }

    private void initAlbumAdapter() {
        rvAlbumView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        albumAdapter = new AlbumAdapter(this, new ArrayList<>());
        albumAdapter.setOnItemClickListener(new OnListItemListener<AlbumEntity>() {
            @Override
            public void onItemClick(int position, AlbumEntity data) {
                rvAlbumView.setVisibility(View.GONE);
                MediaSelectDataUtils.videoSelectMediaEntityList.clear();
                MediaSelectDataUtils.imageSelectMediaEntityList.clear();
                MediaSelectDataUtils.allSelectMediaEntityList.clear();
                if (data.getSelectMediaEntities() != null) {
                    MediaSelectDataUtils.allSelectMediaEntityList.addAll(data.getSelectMediaEntities());
                }
                for (SelectMediaEntity selectMediaEntity : MediaSelectDataUtils.allSelectMediaEntityList) {
                    if (selectMediaEntity.getType() == MediaType.Type.VIDEO) {
                        MediaSelectDataUtils.videoSelectMediaEntityList.add(selectMediaEntity);
                    } else {
                        MediaSelectDataUtils.imageSelectMediaEntityList.add(selectMediaEntity);
                    }
                }
                refreshAllItem();
                tvAlbumName.setText(data.getAlbumName());
            }
        });
        rvAlbumView.setAdapter(albumAdapter);
    }
}