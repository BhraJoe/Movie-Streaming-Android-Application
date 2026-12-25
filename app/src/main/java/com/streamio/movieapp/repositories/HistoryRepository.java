package com.streamio.movieapp.repositories;

import android.os.Handler;
import android.os.Looper;

import com.streamio.movieapp.api.ApiService;
import com.streamio.movieapp.api.ApiService.HistoryRequest;
import com.streamio.movieapp.api.RetrofitClient;
import com.streamio.movieapp.database.AppDatabase;
import com.streamio.movieapp.database.HistoryDao;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.ViewHistory;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryRepository {

    private static final HistoryRepository INSTANCE = new HistoryRepository();
    private final ApiService apiService = RetrofitClient.getApiService();
    private final HistoryDao dao;
    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private HistoryRepository() {
        this.dao = AppDatabase.getInstance(com.streamio.movieapp.App.getInstance()).historyDao();
    }

    public static HistoryRepository getInstance() {
        return INSTANCE;
    }

    public void recordHistory(String idToken, String movieId, String title, String posterPath,
                              int resumePositionMs, final Callback callback) {
        if (movieId == null || movieId.isEmpty()) {
            callback.onError("Invalid movie");
            return;
        }
        HistoryRequest request = new HistoryRequest();
        request.movieId = movieId;
        request.resumePositionMs = resumePositionMs;
        apiService.recordHistory("Bearer " + idToken, request).enqueue(new retrofit2.Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, retrofit2.Response<Void> response) {
                if (response.isSuccessful()) {
                    final ViewHistory item = new ViewHistory();
                    item.id = movieId;
                    item.movieId = movieId;
                    item.movieTitle = title;
                    item.moviePosterPath = posterPath;
                    item.resumePositionMs = resumePositionMs;
                    item.watchedAt = System.currentTimeMillis();
                    dbExecutor.execute(() -> dao.insert(item));
                    callback.onSuccess();
                } else {
                    callback.onError("Failed to record history");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getHistory(String idToken, final ListCallback callback) {
        apiService.getHistory("Bearer " + idToken).enqueue(new retrofit2.Callback<List<Movie>>() {
            @Override
            public void onResponse(Call<List<Movie>> call, retrofit2.Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load history");
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getHistory(String movieId, final HistoryCallback callback) {
        if (movieId == null || movieId.isEmpty()) {
            mainHandler.post(() -> callback.onResult(null));
            return;
        }
        dbExecutor.execute(() -> {
            final ViewHistory history = dao.getByMovieId(movieId);
            mainHandler.post(() -> callback.onResult(history));
        });
    }

    public interface HistoryCallback {
        void onResult(ViewHistory history);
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
