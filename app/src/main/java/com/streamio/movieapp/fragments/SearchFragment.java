package com.streamio.movieapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.streamio.movieapp.R;
import com.streamio.movieapp.activities.MovieDetailsActivity;
import com.streamio.movieapp.adapters.MovieAdapter;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.FragmentSearchBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.repositories.MovieRepository;

import java.util.Collections;
import java.util.List;

public class SearchFragment extends Fragment {

    public SearchFragment() {
    }

    private Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return FragmentSearchBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentSearchBinding b = FragmentSearchBinding.bind(view);

        MovieAdapter adapter = new MovieAdapter();
        adapter.setOnMovieClickListener(new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = new Intent(requireContext(), MovieDetailsActivity.class);
                intent.putExtra(com.streamio.movieapp.utils.Constants.EXTRA_MOVIE, movie);
                startActivity(intent);
            }
        });
        b.recyclerResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerResults.setAdapter(adapter);
        adapter.setMovies(Collections.emptyList());

        b.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                final String query = s != null ? s.toString().trim() : "";
                searchRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (!isAdded()) return;
                        if (!TextUtils.isEmpty(query) && query.length() >= 2) {
                            performSearch(query, adapter);
                        } else {
                            adapter.setMovies(Collections.emptyList());
                        }
                    }
                };
                searchHandler.postDelayed(searchRunnable, 500);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
    }

    private void performSearch(final String query, final MovieAdapter adapter) {
        FirebaseAuthHelper.getInstance().getIdToken(new FirebaseAuthHelper.TokenCallback() {
            @Override
            public void onToken(String idToken) {
                if (!isAdded() || getContext() == null) {
                    return;
                }
                MovieRepository.getInstance().searchMovies(idToken, query,
                        new MovieRepository.MovieCallback() {
                            @Override
                            public void onSuccess(List<Movie> movies) {
                                if (!isAdded() || getContext() == null) return;
                                adapter.setMovies(movies != null ? movies
                                        : Collections.emptyList());
                                if (movies == null || movies.isEmpty()) {
                                    Toast.makeText(getContext(),
                                            R.string.common_empty, Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onSuccess(Movie movie) {
                            }

                            @Override
                            public void onError(String error) {
                                if (!isAdded() || getContext() == null) return;
                                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onFailure(String error) {
            }
        });
    }
}
