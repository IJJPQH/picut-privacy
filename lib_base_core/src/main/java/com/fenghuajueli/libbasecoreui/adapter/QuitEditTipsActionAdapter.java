package com.fenghuajueli.libbasecoreui.adapter;

import android.content.Context;
import android.view.View;

import com.fenghuajueli.libbasecoreui.R;

import java.util.List;

/**
 * ===========================================================
 * author：songpeng on 12/15/20 17:43
 * email：fenghuajueli@gmail.com
 * ===========================================================
 */
public class QuitEditTipsActionAdapter extends CommonBaseAdapter<String> {


    public QuitEditTipsActionAdapter(Context context, List<String> data) {
        super(context, data);
    }

    @Override
    public int getLayoutId() {
        return R.layout.quit_edit_tips_item_layout;
    }

    @Override
    protected void convert(CommonBaseViewHolder baseViewHolder, String data, int position) {
        baseViewHolder.setText(R.id.tvMenuName, data);
    }
}
