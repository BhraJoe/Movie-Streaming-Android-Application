package com.streamio.movieapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.streamio.movieapp.R;
import com.streamio.movieapp.activities.MovieDetailsActivity;
import com.streamio.movieapp.adapters.MovieAdapter;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.FragmentWatchlistBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.repositories.WatchlistRepository;

import java.util.Collections;
import java.util.List;

public class WatchlistFragment extends Fragment {

    public WatchlistFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return FragmentWatchlistBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentWatchlistBinding b = FragmentWatchlistBinding.bind(view);

        MovieAdapter adapter = new MovieAdapter();
        adapter.setOnMovieClickListener(new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = new Intent(requireContext(), MovieDetailsActivity.class);
                intent.putExtra(com.streamio.movieapp.utils.Constants.EXTRA_MOVIE, movie);
                startActivity(intent);
            }
        });
        b.recyclerWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerWatchlist.setAdapter(adapter);
        adapter.setMovies(Collections.emptyList());

        loadWatchlist(adapter);
    }

    private void loadWatchlist(final MovieAdapter adapter) {
        FirebaseAuthHelper.getInstance().getIdToken(new FirebaseAuthHelper.TokenCallback() {
            @Override
            public void onToken(String idToken) {
                if (!isAdded() || getContext() == null) {
                    return;
                }
                WatchlistRepository.getInstance().getWatchlist(idToken,
                        new WatchlistRepository.ListCallback() {
                            @Override
                            public void onSuccess(List<Movie> movies) {
                                if (!isAdded()) return;
                                adapter.setMovies(movies != null ? movies
                                        : Collections.emptyList());
                            }

                            @Override
                            public void onError(String error) {
                                if (!isAdded() || getContext() == null) return;
                                android.widget.Toast.makeText(getContext(), error,
                                        android.widget.Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onFailure(String error) {
            }
        });
    }
}
