package com.streamio.movieapp.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamio.movieapp.R;
import com.streamio.movieapp.adapters.MovieAdapter;
import com.streamio.movieapp.databinding.FragmentDiscoverBinding;

import java.util.Collections;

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

        MovieAdapter genreAdapter = new MovieAdapter();
        b.recyclerGenres.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false));
        b.recyclerGenres.setAdapter(genreAdapter);
        genreAdapter.setMovies(Collections.emptyList());

        MovieAdapter trendingAdapter = new MovieAdapter();
        b.recyclerTrending.setLayoutManager(new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false));
        b.recyclerTrending.setAdapter(trendingAdapter);
        trendingAdapter.setMovies(Collections.emptyList());
    }
}
