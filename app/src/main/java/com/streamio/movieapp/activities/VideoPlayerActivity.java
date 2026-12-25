package com.streamio.movieapp.activities;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.databinding.ActivityVideoPlayerBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.playback.PlaybackService;
import com.streamio.movieapp.repositories.HistoryRepository;
import com.streamio.movieapp.utils.Constants;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackException;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

public class VideoPlayerActivity extends BaseActivity<ActivityVideoPlayerBinding> {

    private ExoPlayer player;
    private PlayerView playerView;
    private ProgressBar progressBar;
    private MaterialButton btnPlayPause;
    private ImageButton btnFullscreen;
    private SeekBar seekBar;
    private TextView txtCurrent, txtDuration;

    private Movie movie;
    private String playbackUrl;
    private boolean isFullscreen = false;
    private Handler progressHandler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityVideoPlayerBinding b = ActivityVideoPlayerBinding.inflate(getLayoutInflater());
        setContentView(b);

        playerView = b.playerView;
        progressBar = b.progressLoading;
        btnPlayPause = b.btnPlayPause;
        btnFullscreen = b.btnFullscreen;
        seekBar = b.seekBar;
        txtCurrent = b.txtCurrent;
        txtDuration = b.txtDuration;

        movie = getIntent().getParcelableExtra(Constants.EXTRA_MOVIE);
        playbackUrl = getIntent().getStringExtra(Constants.EXTRA_PLAYBACK_URL);

        if (playbackUrl == null && movie != null) {
            playbackUrl = movie.getHlsPlaybackUrl();
        }

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    player.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnPlayPause.setOnClickListener(v -> {
            if (player == null) return;
            if (player.isPlaying()) {
                player.setPlayWhenReady(false);
            } else {
                player.setPlayWhenReady(true);
            }
            updatePlayPauseIcon();
        });

        btnFullscreen.setOnClickListener(v -> toggleFullscreen());

        initializePlayer();
    }

    private void initializePlayer() {
        if (player == null) {
            player = new ExoPlayer.Builder(this).build();
            playerView.setPlayer(player);
            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int state) {
                    boolean playing = state == Player.STATE_READY && player.isPlaying();
                    progressBar.setVisibility(state == Player.STATE_BUFFERING ? View.VISIBLE : View.GONE);
                    updatePlayPauseIcon();
                    if (state == Player.STATE_READY) {
                        txtDuration.setText(formatTime((int) player.getDuration()));
                        seekBar.setMax((int) player.getDuration());
                        startProgressUpdates();
                    } else if (state == Player.STATE_ENDED) {
                        stopProgressUpdates();
                    } else if (state == Player.STATE_IDLE) {
                        stopProgressUpdates();
                    }
                }

                @Override
                public void onPlayerError(@NonNull PlaybackException error) {
                    progressBar.setVisibility(View.GONE);
                    showError("Playback error: " + error.getMessage());
                }
            });
        }

        if (playbackUrl != null) {
            MediaItem mediaItem = MediaItem.fromUri(playbackUrl);
            player.setMediaItem(mediaItem);
            player.prepare();
            player.setPlayWhenReady(true);
        }

        // Resume position from history
        if (movie != null) {
            int resumePos = HistoryRepository.getInstance().getHistory(movie.getId()) != null
                    ? HistoryRepository.getInstance().getHistory(movie.getId()).getResumePositionMs()
                    : 0;
            if (resumePos > 0) {
                player.seekTo(resumePos);
            }
        }
    }

    private void updatePlayPauseIcon() {
        if (player == null) return;
        btnPlayPause.setText(player.isPlaying()
                ? getString(R.string.details_pause)
                : getString(R.string.details_play));
    }

    private void startProgressUpdates() {
        stopProgressUpdates();
        progressRunnable = new Runnable() {
            @Override
            public void run() {
                if (player != null) {
                    int pos = (int) player.getCurrentPosition();
                    seekBar.setProgress(pos);
                    txtCurrent.setText(formatTime(pos));
                    progressHandler.postDelayed(this, 1000);
                }
            }
        };
        progressHandler.post(progressRunnable);
    }

    private void stopProgressUpdates() {
        if (progressRunnable != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }

    private String formatTime(int ms) {
        int totalSeconds = ms / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    private void toggleFullscreen() {
        isFullscreen = !isFullscreen;
        if (isFullscreen) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        }
    }

    private void saveHistory() {
        if (movie == null || player == null) return;
        int pos = (int) player.getCurrentPosition();
        HistoryRepository.getInstance().recordHistory(
                FirebaseAuth.getInstance().getUid(), movie.getId(),
                movie.getTitle(), movie.getPosterPath(), pos,
                new HistoryRepository.Callback() {
                    @Override
                    public void onSuccess() {
                    }

                    @Override
                    public void onError(String error) {
                    }
                });
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) {
            player.setPlayWhenReady(false);
            saveHistory();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (player != null) {
            player.setPlayWhenReady(true);
            updatePlayPauseIcon();
        }
    }

    @Override
    protected void onDestroy() {
        stopProgressUpdates();
        saveHistory();
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}
