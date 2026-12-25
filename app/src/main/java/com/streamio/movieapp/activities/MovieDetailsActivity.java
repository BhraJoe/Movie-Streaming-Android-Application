package com.streamio.movieapp.activities;

import android.os.Bundle;

import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.utils.Constants;

public class MovieDetailsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_details);
        Movie movie = getIntent().getParcelableExtra(Constants.EXTRA_MOVIE);
    }
}
