package com.streamio.movieapp.auth;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.ActionCodeSettings;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;
import com.streamio.movieapp.App;
import com.streamio.movieapp.R;
import com.streamio.movieapp.utils.Constants;

import java.util.regex.Pattern;

public class FirebaseAuthHelper {

    private static final int PASSWORD_MIN_LENGTH = 6;
    private static final FirebaseAuthHelper INSTANCE = new FirebaseAuthHelper();

    private final FirebaseAuth firebaseAuth;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private FirebaseAuthHelper() {
        FirebaseAuth auth = null;
        try {
            if (FirebaseApp.getApps(App.getInstance()).isEmpty()) {
                FirebaseApp.initializeApp(App.getInstance());
            }
            auth = FirebaseAuth.getInstance();
        } catch (Exception ignored) {
        }
        firebaseAuth = auth;
    }

    public static FirebaseAuthHelper getInstance() {
        return INSTANCE;
    }

    public FirebaseAuth getFirebaseAuth() {
        return firebaseAuth;
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth != null ? firebaseAuth.getCurrentUser() : null;
    }

    public boolean isSignedIn() {
        return getCurrentUser() != null;
    }

    public void addAuthStateListener(@NonNull FirebaseAuth.AuthStateListener listener) {
        if (firebaseAuth != null) {
            firebaseAuth.addAuthStateListener(listener);
        }
    }

    public void removeAuthStateListener(@NonNull FirebaseAuth.AuthStateListener listener) {
        if (firebaseAuth != null) {
            firebaseAuth.removeAuthStateListener(listener);
        }
    }

    public void register(@NonNull String email, @NonNull String password,
                         @NonNull final AuthCallback callback) {
        if (!isValidEmail(email)) {
            callback.onFailure(App.getInstance().getString(R.string.val_invalid_email));
            return;
        }
        if (!isValidPassword(password)) {
            callback.onFailure(App.getInstance().getString(R.string.val_password_too_short));
            return;
        }
        if (firebaseAuth == null) {
            callback.onFailure("Authentication service unavailable");
            return;
        }
        try {
            firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                FirebaseUser user = firebaseAuth.getCurrentUser();
                                callback.onSuccess(user);
                            } else {
                                callback.onFailure(getErrorMessage(task.getException()));
                            }
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public void login(@NonNull String email, @NonNull String password,
                      @NonNull final AuthCallback callback) {
        if (!isValidEmail(email)) {
            callback.onFailure(App.getInstance().getString(R.string.val_invalid_email));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            callback.onFailure(App.getInstance().getString(R.string.val_required));
            return;
        }
        if (firebaseAuth == null) {
            callback.onFailure("Authentication service unavailable");
            return;
        }
        try {
            firebaseAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                callback.onSuccess(firebaseAuth.getCurrentUser());
                            } else {
                                callback.onFailure(getErrorMessage(task.getException()));
                            }
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public void sendPasswordReset(@NonNull String email,
                                  @NonNull final AuthCallback callback) {
        if (!isValidEmail(email)) {
            callback.onFailure(App.getInstance().getString(R.string.val_invalid_email));
            return;
        }
        if (firebaseAuth == null) {
            callback.onFailure("Authentication service unavailable");
            return;
        }
        try {
            firebaseAuth.sendPasswordResetEmail(email)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            callback.onSuccess(null);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            callback.onFailure(getErrorMessage(e));
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public void sendEmailVerification(@NonNull final AuthCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onFailure("No signed-in user");
            return;
        }
        try {
            user.sendEmailVerification()
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            callback.onSuccess(null);
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            callback.onFailure(getErrorMessage(e));
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public void reloadUser(@NonNull final AuthCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onFailure("No signed-in user");
            return;
        }
        try {
            user.reload()
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            callback.onSuccess(getCurrentUser());
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            callback.onFailure(getErrorMessage(e));
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public boolean isEmailVerified() {
        FirebaseUser user = getCurrentUser();
        return user != null && user.isEmailVerified();
    }

    public void signOut() {
        if (firebaseAuth != null) {
            firebaseAuth.signOut();
        }
    }

    public void getIdToken(@NonNull final TokenCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onFailure("No signed-in user");
            return;
        }
        try {
            user.getIdToken(true)
                    .addOnSuccessListener(new OnSuccessListener<GetTokenResult>() {
                        @Override
                        public void onSuccess(GetTokenResult result) {
                            if (result != null && result.getToken() != null) {
                                callback.onToken(result.getToken());
                            } else {
                                callback.onFailure("Unable to retrieve ID token");
                            }
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            callback.onFailure(getErrorMessage(e));
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    public String getUid() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getEmail() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public String getDisplayName() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getDisplayName() : null;
    }

    public String getPhotoUrl() {
        FirebaseUser user = getCurrentUser();
        return user != null && user.getPhotoUrl() != null
                ? user.getPhotoUrl().toString() : null;
    }

    public void updateProfile(@NonNull String displayName,
                              @NonNull final AuthCallback callback) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            callback.onFailure("No signed-in user");
            return;
        }
        try {
            com.google.firebase.auth.UserProfileChangeRequest profileUpdates =
                    new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(displayName)
                            .build();
            user.updateProfile(profileUpdates)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {
                            callback.onSuccess(getCurrentUser());
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            callback.onFailure(getErrorMessage(e));
                        }
                    });
        } catch (Exception e) {
            callback.onFailure(getErrorMessage(e));
        }
    }

    private boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email)
                && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= PASSWORD_MIN_LENGTH;
    }

    private String getErrorMessage(Exception e) {
        if (e == null) {
            return App.getInstance().getString(R.string.common_error);
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No user found with this email";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Invalid email or password";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account already exists for this email";
        }
        String message = e.getMessage();
        return message != null ? message : App.getInstance().getString(R.string.common_error);
    }

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String error);
    }

    public interface TokenCallback {
        void onToken(String idToken);
        void onFailure(String error);
    }

    public interface AuthStateCallback {
        void onAuthStateChanged(FirebaseUser user);
    }
}
