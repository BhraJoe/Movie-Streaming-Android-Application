package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityRegisterBinding;

public class RegisterActivity extends BaseActivity<ActivityRegisterBinding> {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityRegisterBinding b = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(b);

        b.btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = b.edtName.getText() != null
                        ? b.edtName.getText().toString().trim() : "";
                String email = b.edtEmail.getText() != null
                        ? b.edtEmail.getText().toString().trim() : "";
                String password = b.edtPassword.getText() != null
                        ? b.edtPassword.getText().toString() : "";
                String confirm = b.edtConfirmPassword.getText() != null
                        ? b.edtConfirmPassword.getText().toString() : "";
                if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email)
                        || TextUtils.isEmpty(password) || TextUtils.isEmpty(confirm)) {
                    showToast(getString(R.string.val_required));
                    return;
                }
                if (!password.equals(confirm)) {
                    showToast(getString(R.string.val_passwords_do_not_match));
                    return;
                }
                showLoading();
                FirebaseAuthHelper.getInstance().register(email, password,
                        new FirebaseAuthHelper.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                FirebaseAuthHelper.getInstance().updateProfile(name,
                                        new FirebaseAuthHelper.AuthCallback() {
                                            @Override
                                            public void onSuccess(FirebaseUser u) {
                                                hideLoading();
                                                if (isFinishing() || isDestroyed()) {
                                                    return;
                                                }
                                                FirebaseAuthHelper.getInstance().sendEmailVerification(
                                                        new FirebaseAuthHelper.AuthCallback() {
                                                            @Override
                                                            public void onSuccess(FirebaseUser verifiedUser) {
                                                            }

                                                            @Override
                                                            public void onFailure(String error) {
                                                            }
                                                        });
                                                startActivity(EmailVerificationActivity.class);
                                                finish();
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

        b.tvSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(LoginActivity.class);
                finish();
            }
        });
    }
}
