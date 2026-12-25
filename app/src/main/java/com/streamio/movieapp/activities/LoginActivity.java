package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityLoginBinding;

public class LoginActivity extends BaseActivity<ActivityLoginBinding> {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityLoginBinding b = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(b);

        b.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = b.edtEmail.getText() != null
                        ? b.edtEmail.getText().toString().trim() : "";
                String password = b.edtPassword.getText() != null
                        ? b.edtPassword.getText().toString() : "";
                if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                    showToast(getString(R.string.val_required));
                    return;
                }
                showLoading();
                FirebaseAuthHelper.getInstance().login(email, password,
                        new FirebaseAuthHelper.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                hideLoading();
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                if (user != null && user.isEmailVerified()) {
                                    Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                    startActivity(intent);
                                    finish();
                                } else {
                                    startActivity(EmailVerificationActivity.class);
                                    finish();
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

        b.tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(ForgotPasswordActivity.class);
            }
        });

        b.tvSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(RegisterActivity.class);
                finish();
            }
        });
    }
}
