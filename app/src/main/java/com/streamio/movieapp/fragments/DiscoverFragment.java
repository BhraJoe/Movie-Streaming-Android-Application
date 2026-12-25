package com.streamio.movieapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GetTokenResult;
import com.streamio.movieapp.R;
import com.streamio.movieapp.activities.MovieDetailsActivity;
import com.streamio.movieapp.adapters.MovieAdapter;
import com.streamio.movieapp.databinding.FragmentDiscoverBinding;
import com.streamio.movieapp.models.Movie;
import com.streamio.movieapp.repositories.MovieRepository;

import java.util.Collections;
import java.util.List;

public class DiscoverFragment extends Fragment {

    public DiscoverFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return FragmentDiscoverBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentDiscoverBinding b = FragmentDiscoverBinding.bind(view);

        RecyclerView.LayoutManager horizontal = new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false);

        MovieAdapter genreAdapter = new MovieAdapter();
        b.recyclerGenres.setLayoutManager(horizontal);
        b.recyclerGenres.setAdapter(genreAdapter);
        genreAdapter.setMovies(Collections.emptyList());

        MovieAdapter trendingAdapter = new MovieAdapter();
        trendingAdapter.setOnMovieClickListener(new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(Movie movie) {
                Intent intent = new Intent(requireContext(), MovieDetailsActivity.class);
                intent.putExtra(com.streamio.movieapp.utils.Constants.EXTRA_MOVIE, movie);
                startActivity(intent);
            }
        });
        b.recyclerTrending.setLayoutManager(horizontal);
        b.recyclerTrending.setAdapter(trendingAdapter);
        trendingAdapter.setMovies(Collections.emptyList());

        loadTrending(trendingAdapter);
    }

    private void loadTrending(final MovieAdapter adapter) {
        FirebaseAuth.getInstance().getCurrentUser().getIdToken(true)
                .addOnCompleteListener(new OnCompleteListener<GetTokenResult>() {
                    @Override
                    public void onComplete(@NonNull Task<GetTokenResult> task) {
                        if (!isAdded() || !task.isSuccessful()) {
                            return;
                        }
                        String idToken = task.getResult().getToken();
                        MovieRepository.getInstance().getMovies(idToken, null, null, null,
                                true, new MovieRepository.MovieCallback() {
                                    @Override
                                    public void onSuccess(List<Movie> movies) {
                                        if (!isAdded()) return;
                                        adapter.setMovies(movies != null ? movies
                                                : Collections.emptyList());
                                    }

                                    @Override
                                    public void onSuccess(Movie movie) {
                                    }

                                    @Override
                                    public void onError(String error) {
                                        if (!isAdded()) return;
                                        Toast.makeText(requireContext(), error,
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });
                    }
                });
    }
}
