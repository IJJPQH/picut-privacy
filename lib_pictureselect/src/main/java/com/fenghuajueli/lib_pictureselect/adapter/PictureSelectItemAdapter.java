package com.fenghuajueli.lib_pictureselect.adapter;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.util.Size;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.lib_pictureselect.constants.MediaType;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.interfaces.OnListItemListener;
import com.fenghuajueli.lib_pictureselect.utils.GlideLoadUtils;
import com.fenghuajueli.lib_pictureselect.utils.LoadThumbnailUtils;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;
import com.fenghuajueli.lib_pictureselect.utils.VideoCoverCacheUtils;

import java.io.IOException;
import java.util.List;

public class PictureSelectItemAdapter extends RecyclerView.Adapter<PictureSelectItemAdapter.ViewHolder> implements LoadThumbnailUtils.LoadCallBack {

    private Context mContext;
    private List<SelectMediaEntity> selectMediaEntityList;
    private View.OnClickListener onItemClickListener;
    private OnListItemListener<SelectMediaEntity> previewListener;

    public PictureSelectItemAdapter(Context mContext, List<SelectMediaEntity> selectMediaEntityList) {
        this.mContext = mContext;
        this.selectMediaEntityList = selectMediaEntityList;
        LoadThumbnailUtils.getInstance().addListener(this);
    }

    public void setOnItemClickListener(View.OnClickListener onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    public void setPreviewListener(OnListItemListener<SelectMediaEntity> previewListener) {
        this.previewListener = previewListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.picture_select_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        SelectMediaEntity selectMediaEntity = selectMediaEntityList.get(position);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (selectMediaEntity.getType() == MediaType.Type.VIDEO) {
                Bitmap bitmap = VideoCoverCacheUtils.getInstance().getBitmap(selectMediaEntity.getUri());
                if (bitmap != null) {
                    holder.ivPreviewImg.setImageBitmap(bitmap);
                } else {
                    LoadThumbnailUtils.getInstance().addToDecodeTask(selectMediaEntity);
                }
            } else {
                GlideLoadUtils.load(mContext, Uri.parse(selectMediaEntity.getUri()), holder.ivPreviewImg);
            }
        } else {
            GlideLoadUtils.load(mContext, selectMediaEntity.getPath(), holder.ivPreviewImg);
        }
        if (selectMediaEntity.getType() == MediaType.Type.VIDEO) {
            holder.tvVideoDuration.setVisibility(View.VISIBLE);
            holder.tvVideoDuration.setText(msecToTime(selectMediaEntity.getDuration()));
        } else {
            holder.tvVideoDuration.setVisibility(View.GONE);
            holder.tvVideoDuration.setText("");
        }
        if (PhotoConfig.getInstance().getImgSelectorCover() > 0) {
            holder.selectBgView.setBackgroundResource(PhotoConfig.getInstance().getImgSelectorCover());
        }
        if (selectMediaEntity.isChecked()) {
            holder.selectBgView.setVisibility(View.VISIBLE);
            holder.tvSelectNum.setVisibility(View.VISIBLE);
            holder.tvSelectNum.setText(MediaSelectDataUtils.alreadySelectMediaEntityList.indexOf(selectMediaEntity) + 1 + "");
        } else {
            holder.selectBgView.setVisibility(View.GONE);
            holder.tvSelectNum.setVisibility(View.GONE);
            holder.tvSelectNum.setText("");
        }
        holder.ivPreviewImg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectMediaEntity.isChecked()) {
                    selectMediaEntity.setChecked(false);
                    MediaSelectDataUtils.alreadySelectMediaEntityList.remove(selectMediaEntity);
                } else {
                    if (MediaSelectDataUtils.alreadySelectMediaEntityList.size() == PhotoConfig.getInstance().getMaxCount()) {
                        return;
                    }
                    selectMediaEntity.setChecked(true);
                    MediaSelectDataUtils.alreadySelectMediaEntityList.add(selectMediaEntity);
                }
                notifyDataSetChanged();
                if (onItemClickListener != null) {
                    onItemClickListener.onClick(v);
                }
            }
        });
        holder.ivPreviewBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (previewListener != null) {
                    previewListener.onItemClick(position, selectMediaEntity);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return selectMediaEntityList.size();
    }

    @Override
    public void loadRefresh(SelectMediaEntity selectMediaEntity) {
        if (selectMediaEntity != null && selectMediaEntityList != null) {
            int index = selectMediaEntityList.indexOf(selectMediaEntity);
            if (index != -1) {
                notifyItemChanged(index);
            }
        }
    }


    public void refreshData(List<SelectMediaEntity> selectMediaEntityList) {
        this.selectMediaEntityList = selectMediaEntityList;
        notifyDataSetChanged();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        public CardView itemContainer;
        public ImageView ivPreviewImg;
        public TextView tvVideoDuration;
        public View selectBgView;
        public TextView tvSelectNum;
        private ImageView ivPreviewBtn;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemContainer = itemView.findViewById(R.id.itemContainer);
            ivPreviewImg = itemView.findViewById(R.id.ivPreviewImg);
            tvVideoDuration = itemView.findViewById(R.id.tvVideoDuration);
            selectBgView = itemView.findViewById(R.id.selectBgView);
            tvSelectNum = itemView.findViewById(R.id.tvSelectNum);
            ivPreviewBtn = itemView.findViewById(R.id.ivPreviewBtn);
        }

    }

    /**
     * 将int类型数字转换成时分秒毫秒的格式数据
     *
     * @param time long类型的数据
     * @return HH:mm:ss.SSS
     */
    public String msecToTime(long time) {
        String timeStr = null;
        long hour = 0;
        long minute = 0;
        long second = 0;
        long millisecond = 0;
        if (time <= 0)
            return "00:00";
        else {
            second = time / 1000;
            minute = second / 60;
            millisecond = time % 1000;
            if (second < 60) {
                timeStr = "00:" + unitFormat(second);
            } else if (minute < 60) {
                second = second % 60;
                timeStr = unitFormat(minute) + ":" + unitFormat(second);
            } else {// 数字>=3600 000的时候
                hour = minute / 60;
                minute = minute % 60;
                second = second - hour * 3600 - minute * 60;
                timeStr = unitFormat(hour) + ":" + unitFormat(minute) + ":" + unitFormat(second);
            }
        }
        return timeStr;
    }


    public static String unitFormat(long i) {// 时分秒的格式转换
        String retStr = null;
        if (i >= 0 && i < 10)
            retStr = "0" + i;
        else
            retStr = "" + i;
        return retStr;
    }

}
