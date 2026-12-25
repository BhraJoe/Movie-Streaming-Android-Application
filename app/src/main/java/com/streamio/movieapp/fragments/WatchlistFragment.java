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
import com.streamio.movieapp.databinding.FragmentWatchlistBinding;

import java.util.Collections;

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
        b.recyclerWatchlist.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerWatchlist.setAdapter(adapter);
        adapter.setMovies(Collections.emptyList());
    }
}
