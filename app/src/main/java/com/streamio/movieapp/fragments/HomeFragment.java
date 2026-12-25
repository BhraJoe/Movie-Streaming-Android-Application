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
import com.streamio.movieapp.databinding.FragmentHomeBinding;

import java.util.Collections;

public class HomeFragment extends Fragment {

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return FragmentHomeBinding.inflate(inflater, container, false).getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FragmentHomeBinding b = FragmentHomeBinding.bind(view);

        RecyclerView.LayoutManager horizontal = new LinearLayoutManager(requireContext(),
                LinearLayoutManager.HORIZONTAL, false);

        MovieAdapter trendingAdapter = new MovieAdapter();
        b.recyclerTrending.setLayoutManager(horizontal);
        b.recyclerTrending.setAdapter(trendingAdapter);
        trendingAdapter.setMovies(Collections.emptyList());

        MovieAdapter popularAdapter = new MovieAdapter();
        b.recyclerPopular.setLayoutManager(horizontal);
        b.recyclerPopular.setAdapter(popularAdapter);
        popularAdapter.setMovies(Collections.emptyList());

        MovieAdapter recentAdapter = new MovieAdapter();
        b.recyclerRecent.setLayoutManager(horizontal);
        b.recyclerRecent.setAdapter(recentAdapter);
        recentAdapter.setMovies(Collections.emptyList());
    }
}
