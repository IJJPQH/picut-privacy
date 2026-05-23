package com.fenghuajueli.libbasecoreui.widget;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import android.widget.RelativeLayout;
import androidx.annotation.Nullable;
import com.blankj.utilcode.util.LogUtils;
import com.fenghuajueli.libbasecoreui.R;


@SuppressLint("AppCompatCustomView")
public class SelfAdaptionRelativeLayoutView extends RelativeLayout {
    private int WidthRatio, HeightRatio;
    private int benchmark = 0;//默认以宽为基准来计算自适应的高度

    public SelfAdaptionRelativeLayoutView(Context context) {
        this(context, null);
    }

    public SelfAdaptionRelativeLayoutView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }


    public SelfAdaptionRelativeLayoutView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        //获取到设置的宽高比，然后设置自己的值
        TypedArray array = context.obtainStyledAttributes(attrs, R.styleable.SelfAdaptionRelativeLayoutView);
        WidthRatio = array.getInt(R.styleable.SelfAdaptionRelativeLayoutView_RWidthRatio, 0);
        HeightRatio = array.getInt(R.styleable.SelfAdaptionRelativeLayoutView_RHeightRatio, 0);
        benchmark = array.getInt(R.styleable.SelfAdaptionRelativeLayoutView_RBenchmark, 0);
        array.recycle();
    }


    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        //在这里重写自己的宽高.设置的宽高比大于0才执行,我这里的需求一般是填充父view的宽度，高度要做修改
        if (benchmark == 0) {
            if (WidthRatio > 0 && HeightRatio > 0) {
                int width = getMeasuredWidth();
                int height = (width * HeightRatio) / WidthRatio;
                setMeasuredDimension(width, height);
                invalidate();
            }
        } else {
            if (WidthRatio > 0 && HeightRatio > 0) {
                int height = getMeasuredHeight();
                int width = (height * WidthRatio) / HeightRatio;
                setMeasuredDimension(width, height);
                invalidate();
            }
        }

    }
}
