package com.streamio.movieapp.repositories;

import android.os.Handler;
import android.os.Looper;

import com.streamio.movieapp.api.ApiService;
import com.streamio.movieapp.api.RetrofitClient;
import com.streamio.movieapp.api.ApiService.WatchlistRequest;
import com.streamio.movieapp.database.AppDatabase;
import com.streamio.movieapp.database.WatchlistDao;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.WatchlistItem;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class WatchlistRepository {

    private static final WatchlistRepository INSTANCE = new WatchlistRepository();
    private final ApiService apiService = RetrofitClient.getApiService();
    private final WatchlistDao dao;
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private WatchlistRepository() {
        this.dao = AppDatabase.getInstance(com.streamio.movieapp.App.getInstance()).watchlistDao();
    }

    public static WatchlistRepository getInstance() {
        return INSTANCE;
    }

    public void addToWatchlist(String idToken, String movieId, String title, String posterPath,
                               final Callback callback) {
        if (movieId == null || movieId.isEmpty()) {
            callback.onError("Invalid movie");
            return;
        }
        WatchlistRequest request = new WatchlistRequest();
        request.movieId = movieId;
        apiService.addToWatchlist("Bearer " + idToken, request).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    final WatchlistItem item = new WatchlistItem();
                    item.id = movieId;
                    item.movieId = movieId;
                    item.movieTitle = title;
                    item.moviePosterPath = posterPath;
                    item.addedAt = System.currentTimeMillis();
                    dbExecutor.execute(() -> dao.insert(item));
                    callback.onSuccess();
                } else {
                    callback.onError("Failed to add to watchlist");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void removeFromWatchlist(String idToken, String movieId, final Callback callback) {
        if (movieId == null || movieId.isEmpty()) {
            callback.onError("Invalid movie");
            return;
        }
        WatchlistRequest request = new WatchlistRequest();
        request.movieId = movieId;
        apiService.removeFromWatchlist("Bearer " + idToken, request).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    dbExecutor.execute(() -> dao.deleteByMovieId(movieId));
                    callback.onSuccess();
                } else {
                    callback.onError("Failed to remove from watchlist");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getWatchlist(String idToken, final ListCallback callback) {
        apiService.getWatchlist("Bearer " + idToken).enqueue(new retrofit2.Callback<List<Movie>>() {
            @Override
            public void onResponse(Call<List<Movie>> call, retrofit2.Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load watchlist");
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void isInWatchlist(String movieId, final BooleanCallback callback) {
        if (movieId == null || movieId.isEmpty()) {
            mainHandler.post(() -> callback.onResult(false));
            return;
        }
        dbExecutor.execute(() -> {
            final boolean result = dao.countByMovieId(movieId) > 0;
            mainHandler.post(() -> callback.onResult(result));
        });
    }

    public interface BooleanCallback {
        void onResult(boolean result);
    }

    public interface Callback {
        void onSuccess();
        void onError(String error);
    }

    public interface ListCallback {
        void onSuccess(List<Movie> movies);
        void onError(String error);
    }
}
