package com.streamio.movieapp.utils;

public final class Constants {
    private Constants() {
    }

    public static final String API_BASE_URL = "https://api.moviestreaming.example.com/";

    public static final int REQUEST_CODE_PERMISSIONS = 1001;
    public static final int REQUEST_CODE_POST_NOTIFICATIONS = 1002;

    public static final String EXTRA_MOVIE = "extra_movie";
    public static final String EXTRA_MOVIE_ID = "extra_movie_id";
    public static final String EXTRA_PLAYBACK_URL = "extra_playback_url";
    public static final String EXTRA_RESUME_POSITION = "extra_resume_position";

    public static final String PREF_LAST_MOVIE_POSITION = "last_movie_position_";

    public interface SubscriptionTier {
        String FREE = "free";
        String PREMIUM = "premium";
    }

    public interface UserRole {
        String USER = "user";
        String ADMIN = "admin";
    }
}
