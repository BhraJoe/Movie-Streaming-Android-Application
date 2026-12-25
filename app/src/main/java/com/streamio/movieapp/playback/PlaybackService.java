package com.streamio.movieapp.playback;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import com.streamio.movieapp.R;

public class PlaybackService extends Service {

    private ExoPlayer player;

    @Override
    public void onCreate() {
        super.onCreate();
        player = new ExoPlayer.Builder(this).build();
    }

    @Override
    public void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void loadMedia(String hlsUrl) {
        if (player == null) {
            return;
        }
        MediaItem mediaItem = MediaItem.fromUri(hlsUrl);
        player.setMediaItem(mediaItem);
        player.prepare();
        player.setPlayWhenReady(true);
    }

    public void play() {
        if (player != null) {
            player.setPlayWhenReady(true);
        }
    }

    public void pause() {
        if (player != null) {
            player.setPlayWhenReady(false);
        }
    }

    public boolean isPlaying() {
        return player != null && player.isPlaying();
    }

    public void seekTo(int positionMs) {
        if (player != null) {
            player.seekTo(positionMs);
        }
    }

    public int getCurrentPosition() {
        return player != null ? (int) player.getCurrentPosition() : 0;
    }

    public int getDuration() {
        return player != null ? (int) player.getDuration() : 0;
    }

    public void addListener(Player.Listener listener) {
        if (player != null) {
            player.addListener(listener);
        }
    }

    public void removeListener(Player.Listener listener) {
        if (player != null) {
            player.removeListener(listener);
        }
    }
}
