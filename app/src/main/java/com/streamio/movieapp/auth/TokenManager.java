package com.streamio.movieapp.auth;

public interface TokenManager {
    String getIdToken();
    void saveIdToken(String idToken);
    void clearIdToken();
}
