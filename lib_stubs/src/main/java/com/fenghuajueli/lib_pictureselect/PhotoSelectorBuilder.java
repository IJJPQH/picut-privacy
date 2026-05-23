package com.fenghuajueli.lib_pictureselect;

import android.content.Context;
import com.fenghuajueli.lib_pictureselect.config.PhotoConfig;
import kotlin.jvm.functions.Function1;

public class PhotoSelectorBuilder {
    private final Context context;
    private PhotoSelectorBuilder(Context context) { this.context = context; }
    public static PhotoSelectorBuilder builder(Context context) { return new PhotoSelectorBuilder(context); }
    public PhotoSelectorBuilder mode(PhotoConfig.Mode mode) { return this; }
    public PhotoSelectorBuilder isCopyToPrivate(boolean copy) { return this; }
    public PhotoSelectorBuilder maxCount(int max) { return this; }
    public PhotoSelectorBuilder minCount(int min) { return this; }
    public PhotoSelectorBuilder listener(Object listener) { return this; }
    public PhotoSelectorBuilder listener(Function1<? super Object, ? extends Object> listener) { return this; }
}
