package com.streamio.movieapp.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

@Entity(tableName = "view_history",
        foreignKeys = @ForeignKey(
                entity = Movie.class,
                parentColumns = "id",
                childColumns = "movieId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@androidx.room.Index("movieId")})
public class ViewHistory {
    @PrimaryKey
    @NonNull
    public String id;

    public String movieId;
    public String movieTitle;
    public String moviePosterPath;
    public int resumePositionMs;
    public long watchedAt;

    public ViewHistory() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getMoviePosterPath() {
        return moviePosterPath;
    }

    public void setMoviePosterPath(String moviePosterPath) {
        this.moviePosterPath = moviePosterPath;
    }

    public int getResumePositionMs() {
        return resumePositionMs;
    }

    public void setResumePositionMs(int resumePositionMs) {
        this.resumePositionMs = resumePositionMs;
    }

    public long getWatchedAt() {
        return watchedAt;
    }

    public void setWatchedAt(long watchedAt) {
        this.watchedAt = watchedAt;
    }
}
