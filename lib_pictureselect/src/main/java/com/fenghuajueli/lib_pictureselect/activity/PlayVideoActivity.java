package com.fenghuajueli.lib_pictureselect.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.VideoView;

import com.fenghuajueli.lib_pictureselect.R;

public class PlayVideoActivity extends BaseSelectActivity {

    private VideoView videoView;
    private ImageView ivClose;

    public static void start(Context context,String uri){
        Intent intent = new Intent(context,PlayVideoActivity.class);
        intent.putExtra("uri", uri);
        context.startActivity(intent);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStatusBarWhite(this,"#000000");
        setContentView(R.layout.activity_play_video);
        videoView = findViewById(R.id.videoView);
        ivClose = findViewById(R.id.ivClose);
        ivClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        String uri = getIntent().getStringExtra("uri");
        if (!TextUtils.isEmpty(uri)) {
            videoView.setVideoURI(Uri.parse(uri));
            videoView.start();
        }else {
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoView!=null) {
            videoView.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}