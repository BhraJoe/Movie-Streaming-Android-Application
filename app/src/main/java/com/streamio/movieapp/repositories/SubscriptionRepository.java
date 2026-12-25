package com.streamio.movieapp.repositories;

import com.streamio.movieapp.api.ApiService;
import com.streamio.movieapp.api.RetrofitClient;
import com.streamio.movieapp.models.User;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SubscriptionRepository {

    private static final SubscriptionRepository INSTANCE = new SubscriptionRepository();
    private final ApiService apiService = RetrofitClient.getApiService();

    private SubscriptionRepository() {
    }

    public static SubscriptionRepository getInstance() {
        return INSTANCE;
    }

    public void getSubscription(String idToken, final Callback callback) {
        apiService.getSubscription("Bearer " + idToken).enqueue(new retrofit2.Callback<ApiService.SubscriptionResponse>() {
            @Override
            public void onResponse(Call<ApiService.SubscriptionResponse> call,
                                   retrofit2.Response<ApiService.SubscriptionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body().tier, response.body().status);
                } else {
                    callback.onError("Failed to load subscription");
                }
            }

            @Override
            public void onFailure(Call<ApiService.SubscriptionResponse> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void getProfile(String idToken, final ProfileCallback callback) {
        apiService.getProfile("Bearer " + idToken).enqueue(new retrofit2.Callback<User>() {
            @Override
            public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load profile");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public void updateProfile(String idToken, String displayName, String photoUrl,
                              final ProfileCallback callback) {
        ApiService.UserProfileRequest request = new ApiService.UserProfileRequest();
        request.displayName = displayName;
        request.photoUrl = photoUrl;
        apiService.upsertProfile("Bearer " + idToken, request).enqueue(new retrofit2.Callback<User>() {
            @Override
            public void onResponse(Call<User> call, retrofit2.Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to update profile");
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                callback.onError(t.getMessage());
            }
        });
    }

    public interface Callback {
        void onSuccess(String tier, String status);
        void onError(String error);
    }

    public interface ProfileCallback {
        void onSuccess(User user);
        void onError(String error);
    }
}
