package com.streamio.movieapp.activities;

import android.os.Bundle;

import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;

public class VideoPlayerActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);
    }
}
