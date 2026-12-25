package com.streamio.movieapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.streamio.movieapp.R;
import com.streamio.movieapp.activities.LoginActivity;
import com.streamio.movieapp.activities.SettingsActivity;
import com.streamio.movieapp.activities.WatchlistActivity;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.FragmentProfileBinding;
import com.streamio.movieapp.repositories.SubscriptionRepository;

public class ProfileFragment extends Fragment {

    public ProfileFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return FragmentProfileBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentProfileBinding b = FragmentProfileBinding.bind(view);

        String displayName = FirebaseAuthHelper.getInstance().getDisplayName();
        if (displayName != null && !displayName.isEmpty()) {
            b.txtName.setText(displayName);
        }

        String email = FirebaseAuthHelper.getInstance().getEmail();
        if (email != null) {
            b.txtEmail.setText(email);
        }

        loadSubscription(b);

        b.btnWatchHistory.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().startActivity(new Intent(requireContext(),
                        WatchlistActivity.class));
            }
        });

        b.btnSettings.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().startActivity(new Intent(requireContext(),
                        SettingsActivity.class));
            }
        });

        b.btnLogout.setOnClickListener(v -> {
            FirebaseAuthHelper.getInstance().signOut();
            if (getActivity() != null) {
                Intent intent = new Intent(requireContext(), LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                getActivity().finish();
            }
        });
    }

    private void loadSubscription(final FragmentProfileBinding b) {
        FirebaseAuthHelper.getInstance().getIdToken(new FirebaseAuthHelper.TokenCallback() {
            @Override
            public void onToken(String idToken) {
                if (!isAdded() || getView() == null) {
                    return;
                }
                SubscriptionRepository.getInstance().getSubscription(idToken,
                        new SubscriptionRepository.Callback() {
                            @Override
                            public void onSuccess(String tier, String status) {
                                if (!isAdded() || getView() == null) return;
                                b.txtSubscriptionTier.setText(
                                        tier != null ? tier : "Free");
                            }

                            @Override
                            public void onError(String error) {
                                if (!isAdded() || getView() == null) return;
                                b.txtSubscriptionTier.setText("Free");
                            }
                        });
            }

            @Override
            public void onFailure(String error) {
                if (!isAdded() || getView() == null) return;
                b.txtSubscriptionTier.setText("Free");
            }
        });
    }
}
