package com.streamio.movieapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.WatchlistItem;

import java.util.List;

@Dao
public interface WatchlistDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(WatchlistItem item);

    @Query("SELECT * FROM watchlist_items ORDER BY addedAt DESC")
    List<WatchlistItem> getAll();

    @Query("SELECT * FROM watchlist_items WHERE movieId = :movieId")
    WatchlistItem getByMovieId(String movieId);

    @Query("SELECT COUNT(*) FROM watchlist_items WHERE movieId = :movieId")
    int countByMovieId(String movieId);

    @Delete
    int delete(WatchlistItem item);

    @Query("DELETE FROM watchlist_items WHERE movieId = :movieId")
    int deleteByMovieId(String movieId);
}
