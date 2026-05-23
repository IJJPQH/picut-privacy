package com.fenghuajueli.lib_pictureselect.adapter;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.fenghuajueli.lib_pictureselect.R;

import com.fenghuajueli.lib_pictureselect.entity.CategoryUseCase;
import com.fenghuajueli.lib_pictureselect.utils.GlideLoadUtils;
import com.fenghuajueli.lib_pictureselect.utils.LoadThumbnailUtils;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;
import com.fenghuajueli.lib_pictureselect.utils.VideoCoverCacheUtils;

import java.util.List;

public class PictureCategoryAdapter extends RecyclerView.Adapter<PictureCategoryAdapter.ViewHolder> {

    private Context mContext;
    private List<CategoryUseCase> selectMediaEntityList;
    private ItemClick onItemClickListener;

    int mPos = 0;

    public PictureCategoryAdapter(Context mContext, List<CategoryUseCase> entityList) {
        this.mContext = mContext;
        this.selectMediaEntityList = entityList;
    }

    public void setOnItemClickListener(ItemClick onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_net_pic_info_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        CategoryUseCase entity = selectMediaEntityList.get(position);
        GlideLoadUtils.load(mContext, entity.getCover(), holder.ivCategory);
        if (position == mPos) {
            holder.ivCategory.setBackgroundResource(R.drawable.shape_category_bg_sel);
        } else {
            holder.ivCategory.setBackgroundResource(R.drawable.shape_category_bg);
        }
        holder.ivCategory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onItemClickListener != null) {
                    onItemClickListener.onClick(entity.getSubject_id());
                }
                mPos = position;
                notifyDataSetChanged();
            }
        });
    }

    @Override
    public int getItemCount() {
        return selectMediaEntityList.size();
    }

    public void refreshData(List<CategoryUseCase> selectMediaEntityList) {
        this.selectMediaEntityList = selectMediaEntityList;
        notifyDataSetChanged();
    }


    public static class ViewHolder extends RecyclerView.ViewHolder {

        private ImageView ivCategory;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCategory = itemView.findViewById(R.id.ivCategory);
        }
    }

    public interface ItemClick {
        void onClick(String id);
    }
}
