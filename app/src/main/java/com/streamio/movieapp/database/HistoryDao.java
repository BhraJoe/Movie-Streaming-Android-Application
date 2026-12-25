package com.streamio.movieapp.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.streamio.movieapp.models.ViewHistory;

import java.util.List;

@Dao
public interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ViewHistory item);

    @Query("SELECT * FROM view_history ORDER BY watchedAt DESC")
    List<ViewHistory> getAll();

    @Query("SELECT * FROM view_history WHERE movieId = :movieId")
    ViewHistory getByMovieId(String movieId);

    @Query("DELETE FROM view_history WHERE movieId = :movieId")
    int deleteByMovieId(String movieId);

    @Query("DELETE FROM view_history")
    int clearAll();
}
