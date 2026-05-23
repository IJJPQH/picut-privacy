package com.fenghuajueli.lib_pictureselect.adapter;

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
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.fenghuajueli.lib_pictureselect.R;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import com.fenghuajueli.lib_pictureselect.constants.MediaType;
import com.fenghuajueli.lib_pictureselect.entity.AlbumEntity;
import com.fenghuajueli.lib_pictureselect.entity.SelectMediaEntity;
import com.fenghuajueli.lib_pictureselect.interfaces.OnListItemListener;
import com.fenghuajueli.lib_pictureselect.utils.GlideLoadUtils;
import com.fenghuajueli.lib_pictureselect.utils.LoadThumbnailUtils;
import com.fenghuajueli.lib_pictureselect.utils.MediaSelectDataUtils;
import com.fenghuajueli.lib_pictureselect.utils.VideoCoverCacheUtils;

import java.util.List;

public class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.ViewHolder> implements LoadThumbnailUtils.LoadCallBack  {

    private Context mContext;
    private List<AlbumEntity> selectMediaEntityList;
    private OnListItemListener<AlbumEntity> onItemClickListener;

    public AlbumAdapter(Context mContext, List<AlbumEntity> selectMediaEntityList) {
        this.mContext = mContext;
        this.selectMediaEntityList = selectMediaEntityList;
        LoadThumbnailUtils.getInstance().addListener(this);
    }

    public void setOnItemClickListener(OnListItemListener<AlbumEntity> onItemClickListener) {
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(mContext).inflate(R.layout.item_album_info_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AlbumEntity albumEntity = selectMediaEntityList.get(position);
        holder.tvAlbumName.setText(albumEntity.getAlbumName());
        holder.tvCount.setText(String.valueOf(albumEntity.getCount()));
        if (albumEntity.getSelectMediaEntities() != null && albumEntity.getSelectMediaEntities().size() > 0) {
            SelectMediaEntity selectMediaEntity = albumEntity.getSelectMediaEntities().get(0);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (selectMediaEntity.getType() == MediaType.Type.VIDEO) {
                    Bitmap bitmap = VideoCoverCacheUtils.getInstance().getBitmap(selectMediaEntity.getUri());
                    if (bitmap != null) {
                        holder.ivCover.setImageBitmap(bitmap);
                    } else {
                        LoadThumbnailUtils.getInstance().addToDecodeTask(selectMediaEntity);
                    }
                } else {
                    GlideLoadUtils.load(mContext, Uri.parse(selectMediaEntity.getUri()), holder.ivCover);
                }
            } else {
                GlideLoadUtils.load(mContext, selectMediaEntity.getPath(), holder.ivCover);
            }
        } else {
            holder.ivCover.setImageDrawable(null);
        }
        holder.itemContainer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onItemClickListener!=null) {
                    onItemClickListener.onItemClick(position,albumEntity);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return selectMediaEntityList.size();
    }


    public void refreshData(List<AlbumEntity> selectMediaEntityList){
        this.selectMediaEntityList = selectMediaEntityList;
        notifyDataSetChanged();
    }

    @Override
    public void loadRefresh(SelectMediaEntity selectMediaEntity) {
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public ConstraintLayout itemContainer;
        public ImageView ivCover;
        public TextView tvAlbumName;
        public TextView tvCount;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemContainer = itemView.findViewById(R.id.itemContainer);
            ivCover = itemView.findViewById(R.id.ivCover);
            tvAlbumName = itemView.findViewById(R.id.tvAlbumName);
            tvCount = itemView.findViewById(R.id.tvCount);
        }

    }

}
