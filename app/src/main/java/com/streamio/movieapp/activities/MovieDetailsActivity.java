package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.databinding.ActivityMovieDetailsBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.repositories.WatchlistRepository;
import com.streamio.movieapp.utils.Constants;

public class MovieDetailsActivity extends BaseActivity<ActivityMovieDetailsBinding> {

    private Movie movie;
    private boolean isInWatchlist = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMovieDetailsBinding b = ActivityMovieDetailsBinding.inflate(getLayoutInflater());
        setContentView(b);

        movie = getIntent().getParcelableExtra(Constants.EXTRA_MOVIE);
        if (movie == null) {
            finish();
            return;
        }

        b.txtTitle.setText(movie.getTitle());
        String meta = String.format("%d  %d min  %s", movie.getReleaseYear(),
                movie.getDurationMinutes(), movie.getAgeRating());
        b.txtMeta.setText(meta);
        b.txtOverview.setText(movie.getOverview());

        Glide.with(this).load(movie.getBackdropPath()).into((ImageView) b.imgBackdrop);
        Glide.with(this).load(movie.getPosterPath()).into((ImageView) b.imgPoster);

        isInWatchlist = WatchlistRepository.getInstance().isInWatchlist(movie.getId());
        updateWatchlistButton();

        b.btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MovieDetailsActivity.this, VideoPlayerActivity.class);
                intent.putExtra(Constants.EXTRA_MOVIE, movie);
                intent.putExtra(Constants.EXTRA_PLAYBACK_URL, movie.getHlsPlaybackUrl());
                startActivity(intent);
            }
        });

        b.btnTrailer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MovieDetailsActivity.this, VideoPlayerActivity.class);
                intent.putExtra(Constants.EXTRA_MOVIE, movie);
                intent.putExtra(Constants.EXTRA_PLAYBACK_URL, movie.getTrailerUrl());
                startActivity(intent);
            }
        });

        b.btnWatchlist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleWatchlist();
            }
        });
    }

    private void updateWatchlistButton() {
        ActivityMovieDetailsBinding b = binding;
        if (b == null) return;
        b.btnWatchlist.setText(isInWatchlist
                ? getString(R.string.details_remove_from_watchlist)
                : getString(R.string.details_add_to_watchlist));
    }

    private void toggleWatchlist() {
        if (movie == null) return;
        com.google.firebase.auth.FirebaseUser user =
                com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            user.getIdToken(true).addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    final String idToken = task.getResult().getToken();
                    doToggle(idToken);
                }
            });
        } else {
            doToggle(null);
        }
    }

    private void doToggle(String idToken) {
        if (isInWatchlist) {
            WatchlistRepository.getInstance().removeFromWatchlist(idToken, movie.getId(),
                    new WatchlistRepository.Callback() {
                        @Override
                        public void onSuccess() {
                            isInWatchlist = false;
                            updateWatchlistButton();
                        }

                        @Override
                        public void onError(String error) {
                            showError(error);
                        }
                    });
        } else {
            WatchlistRepository.getInstance().addToWatchlist(idToken, movie.getId(),
                    movie.getTitle(), movie.getPosterPath(),
                    new WatchlistRepository.Callback() {
                        @Override
                        public void onSuccess() {
                            isInWatchlist = true;
                            updateWatchlistButton();
                        }

                        @Override
                        public void onError(String error) {
                            showError(error);
                        }
                    });
        }
    }
}
