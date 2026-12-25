package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivitySplashBinding;

public class SplashActivity extends BaseActivity<ActivitySplashBinding> {

    private static final int SPLASH_DELAY_MS = 1500;

    private FirebaseAuth.AuthStateListener authStateListener;
    private boolean navigationHandled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding b = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(b);
    }

    @Override
    protected void onStart() {
        super.onStart();
        try {
            authStateListener = new FirebaseAuth.AuthStateListener() {
                @Override
                public void onAuthStateChanged(@NonNull FirebaseAuth firebaseAuth) {
                    if (!navigationHandled) {
                        navigationHandled = true;
                        routeAfterDelay(firebaseAuth.getCurrentUser() != null);
                    }
                }
            };
            FirebaseAuthHelper.getInstance().addAuthStateListener(authStateListener);
        } catch (Exception e) {
            // Firebase not configured; fall back to welcome screen
            navigationHandled = true;
            routeAfterDelay(false);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (authStateListener != null) {
            FirebaseAuthHelper.getInstance().removeAuthStateListener(authStateListener);
        }
    }

    private void routeAfterDelay(boolean signedIn) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            Intent intent;
            if (signedIn) {
                FirebaseUser user = FirebaseAuthHelper.getInstance().getCurrentUser();
                if (user != null && user.isEmailVerified()) {
                    intent = new Intent(this, MainActivity.class);
                } else {
                    intent = new Intent(this, EmailVerificationActivity.class);
                }
            } else {
                intent = new Intent(this, WelcomeActivity.class);
            }
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }, SPLASH_DELAY_MS);
    }
}
