package com.streamio.movieapp.repositories;

import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.api.ApiResponse;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.models.User;

import java.util.List;

public class AuthRepository {

    private static final AuthRepository INSTANCE = new AuthRepository();
    private final FirebaseAuthHelper authHelper = FirebaseAuthHelper.getInstance();

    private AuthRepository() {
    }

    public static AuthRepository getInstance() {
        return INSTANCE;
    }

    public FirebaseAuthHelper getAuthHelper() {
        return authHelper;
    }

    public boolean isSignedIn() {
        return authHelper.isSignedIn();
    }

    public FirebaseUser getCurrentUser() {
        return authHelper.getCurrentUser();
    }

    public String getUid() {
        return authHelper.getUid();
    }

    public boolean isEmailVerified() {
        return authHelper.isEmailVerified();
    }
}
