package com.streamio.movieapp.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.WatchlistItem;
import com.streamio.movieapp.models.ViewHistory;

@Database(entities = {Movie.class, WatchlistItem.class, ViewHistory.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static final String DB_NAME = "moviestreaming.db";
    private static volatile AppDatabase instance;

    public abstract WatchlistDao watchlistDao();
    public abstract HistoryDao historyDao();

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
