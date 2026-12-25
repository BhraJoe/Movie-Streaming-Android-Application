package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityEmailVerificationBinding;

public class EmailVerificationActivity extends BaseActivity<ActivityEmailVerificationBinding> {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityEmailVerificationBinding b = ActivityEmailVerificationBinding.inflate(getLayoutInflater());
        setContentView(b);

        b.btnResend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoading();
                FirebaseAuthHelper.getInstance().sendEmailVerification(
                        new FirebaseAuthHelper.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                hideLoading();
                                if (!isFinishing() && !isDestroyed()) {
                                    showToast("Verification email sent");
                                }
                            }

                            @Override
                            public void onFailure(String error) {
                                hideLoading();
                                if (!isFinishing() && !isDestroyed()) {
                                    showError(error);
                                }
                            }
                        });
            }
        });

        b.btnDone.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showLoading();
                FirebaseAuthHelper.getInstance().reloadUser(
                        new FirebaseAuthHelper.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                hideLoading();
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                if (user != null && user.isEmailVerified()) {
                                    Intent intent = new Intent(EmailVerificationActivity.this,
                                            MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    showToast("Please verify your email");
                                }
                            }

                            @Override
                            public void onFailure(String error) {
                                hideLoading();
                                if (!isFinishing() && !isDestroyed()) {
                                    showError(error);
                                }
                            }
                        });
            }
        });
    }
}
