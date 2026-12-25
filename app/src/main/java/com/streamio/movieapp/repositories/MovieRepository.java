package com.streamio.movieapp.repositories;

import com.streamio.movieapp.api.ApiResponse;
import com.streamio.movieapp.api.ApiService;
import com.streamio.movieapp.api.RetrofitClient;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {

    private static final MovieRepository INSTANCE = new MovieRepository();
    private final ApiService apiService = RetrofitClient.getApiService();

    private MovieRepository() {
    }

    public static MovieRepository getInstance() {
        return INSTANCE;
    }

    public void getMovies(String idToken, String genre, String country,
                          String language, Boolean trending,
                          final MovieCallback callback) {
        Call<List<Movie>> call = apiService.getMovies("Bearer " + idToken, genre, country, language, trending);
        call.enqueue(new Callback<List<Movie>>() {
            @Override
            public void onResponse(Call<List<Movie>> call, Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load movies");
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getMovie(String idToken, String movieId, final MovieCallback callback) {
        Call<Movie> call = apiService.getMovie("Bearer " + idToken, movieId);
        call.enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Movie not found");
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void searchMovies(String idToken, String query, final MovieCallback callback) {
        Call<List<Movie>> call = apiService.searchMovies("Bearer " + idToken, query);
        call.enqueue(new Callback<List<Movie>>() {
            @Override
            public void onResponse(Call<List<Movie>> call, Response<List<Movie>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Search failed");
                }
            }

            @Override
            public void onFailure(Call<List<Movie>> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public interface MovieCallback {
        void onSuccess(List<Movie> movies);
        void onSuccess(Movie movie);
        void onError(String error);
    }
}
