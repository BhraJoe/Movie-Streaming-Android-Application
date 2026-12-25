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

        b.txtEmail.setText(FirebaseAuthHelper.getInstance().getEmail());

        b.btnWatchHistory.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().startActivity(new android.content.Intent(requireContext(),
                        WatchlistActivity.class));
            }
        });

        b.btnSettings.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().startActivity(new android.content.Intent(requireContext(),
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
}
