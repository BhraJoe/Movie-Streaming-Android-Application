package com.streamio.movieapp.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityForgotPasswordBinding;

public class ForgotPasswordActivity extends BaseActivity<ActivityForgotPasswordBinding> {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityForgotPasswordBinding b = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(b);

        b.btnSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = b.edtEmail.getText() != null
                        ? b.edtEmail.getText().toString().trim() : "";
                if (TextUtils.isEmpty(email)) {
                    showToast(getString(R.string.val_required));
                    return;
                }
                showLoading();
                FirebaseAuthHelper.getInstance().sendPasswordReset(email,
                        new FirebaseAuthHelper.AuthCallback() {
                            @Override
                            public void onSuccess(FirebaseUser user) {
                                hideLoading();
                                if (!isFinishing() && !isDestroyed()) {
                                    showToast("Password reset email sent");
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
    }
}
