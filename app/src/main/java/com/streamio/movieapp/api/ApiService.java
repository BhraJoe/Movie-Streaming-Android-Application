package com.streamio.movieapp.api;

import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("movies")
    Call<List<Movie>> getMovies(@Header("Authorization") String authorization,
                                @Query("genre") String genre,
                                @Query("country") String country,
                                @Query("language") String language,
                                @Query("trending") Boolean trending);

    @GET("movies/{id}")
    Call<Movie> getMovie(@Header("Authorization") String authorization,
                         @Path("id") String movieId);

    @GET("search")
    Call<List<Movie>> searchMovies(@Header("Authorization") String authorization,
                                   @Query("q") String query);

    @GET("genres")
    Call<List<GenreDto>> getGenres(@Header("Authorization") String authorization);

    @POST("watchlist")
    Call<Void> addToWatchlist(@Header("Authorization") String authorization,
                              @Body WatchlistRequest request);

    @POST("watchlist/remove")
    Call<Void> removeFromWatchlist(@Header("Authorization") String authorization,
                                   @Body WatchlistRequest request);

    @GET("watchlist")
    Call<List<Movie>> getWatchlist(@Header("Authorization") String authorization);

    @POST("history")
    Call<Void> recordHistory(@Header("Authorization") String authorization,
                             @Body HistoryRequest request);

    @GET("history")
    Call<List<Movie>> getHistory(@Header("Authorization") String authorization);

    @GET("playback/{movieId}")
    Call<PlaybackAccessResponse> getPlaybackAccess(@Header("Authorization") String authorization,
                                                   @Path("movieId") String movieId);

    @GET("subscription")
    Call<SubscriptionResponse> getSubscription(@Header("Authorization") String authorization);

    @POST("users/profile")
    Call<User> upsertProfile(@Header("Authorization") String authorization,
                             @Body UserProfileRequest request);

    @GET("users/profile")
    Call<User> getProfile(@Header("Authorization") String authorization);

    class GenreDto {
        public String id;
        public String name;
        public int color;
    }

    class WatchlistRequest {
        public String movieId;
    }

    class HistoryRequest {
        public String movieId;
        public int resumePositionMs;
    }

    class PlaybackAccessResponse {
        public String playbackUrl;
        public String token;
        public boolean entitled;
        public String message;
    }

    class SubscriptionResponse {
        public String tier;
        public String status;
    }

    class UserProfileRequest {
        public String displayName;
        public String photoUrl;
    }
}
