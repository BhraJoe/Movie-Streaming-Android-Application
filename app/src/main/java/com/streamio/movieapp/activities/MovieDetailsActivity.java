package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityMovieDetailsBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.repositories.WatchlistRepository;
import com.streamio.movieapp.utils.Constants;

import java.util.Locale;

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

        b.txtTitle.setText(movie.getTitle() != null ? movie.getTitle() : "");
        String ageRating = movie.getAgeRating() != null ? movie.getAgeRating() : "";
        String meta = String.format(Locale.US, "%d  %d min  %s", movie.getReleaseYear(),
                movie.getDurationMinutes(), ageRating).trim();
        b.txtMeta.setText(meta);
        b.txtOverview.setText(movie.getOverview() != null ? movie.getOverview() : "");

        Glide.with(this).load(movie.getBackdropPath()).into((ImageView) b.imgBackdrop);
        Glide.with(this).load(movie.getPosterPath()).into((ImageView) b.imgPoster);

        updateWatchlistButton();
        WatchlistRepository.getInstance().isInWatchlist(movie.getId(), inWatchlist -> {
            if (!isFinishing() && !isDestroyed()) {
                isInWatchlist = inWatchlist;
                updateWatchlistButton();
            }
        });

        b.btnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = movie.getHlsPlaybackUrl();
                if (url == null || url.isEmpty()) {
                    showToast(getString(R.string.common_error));
                    return;
                }
                Intent intent = new Intent(MovieDetailsActivity.this, VideoPlayerActivity.class);
                intent.putExtra(Constants.EXTRA_MOVIE, movie);
                intent.putExtra(Constants.EXTRA_PLAYBACK_URL, url);
                startActivity(intent);
            }
        });

        b.btnTrailer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String url = movie.getTrailerUrl();
                if (url == null || url.isEmpty()) {
                    showToast(getString(R.string.common_error));
                    return;
                }
                Intent intent = new Intent(MovieDetailsActivity.this, VideoPlayerActivity.class);
                intent.putExtra(Constants.EXTRA_MOVIE, movie);
                intent.putExtra(Constants.EXTRA_PLAYBACK_URL, url);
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
        if (FirebaseAuthHelper.getInstance().isSignedIn()) {
            FirebaseAuthHelper.getInstance().getIdToken(new FirebaseAuthHelper.TokenCallback() {
                @Override
                public void onToken(String idToken) {
                    if (!isFinishing() && !isDestroyed()) {
                        doToggle(idToken);
                    }
                }

                @Override
                public void onFailure(String error) {
                    if (!isFinishing() && !isDestroyed()) {
                        showError(error);
                    }
                }
            });
        } else {
            doToggle(null);
        }
    }

    private void doToggle(String idToken) {
        if (idToken == null || idToken.isEmpty()) {
            showError(getString(R.string.common_error));
            return;
        }
        if (isInWatchlist) {
            WatchlistRepository.getInstance().removeFromWatchlist(idToken, movie.getId(),
                    new WatchlistRepository.Callback() {
                        @Override
                        public void onSuccess() {
                            if (isFinishing() || isDestroyed()) return;
                            isInWatchlist = false;
                            updateWatchlistButton();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isFinishing() && !isDestroyed()) {
                                showError(error);
                            }
                        }
                    });
        } else {
            WatchlistRepository.getInstance().addToWatchlist(idToken, movie.getId(),
                    movie.getTitle(), movie.getPosterPath(),
                    new WatchlistRepository.Callback() {
                        @Override
                        public void onSuccess() {
                            if (isFinishing() || isDestroyed()) return;
                            isInWatchlist = true;
                            updateWatchlistButton();
                        }

                        @Override
                        public void onError(String error) {
                            if (!isFinishing() && !isDestroyed()) {
                                showError(error);
                            }
                        }
                    });
        }
    }
}
