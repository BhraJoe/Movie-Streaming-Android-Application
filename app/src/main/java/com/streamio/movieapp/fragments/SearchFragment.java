package com.streamio.movieapp.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.streamio.movieapp.R;
import com.streamio.movieapp.adapters.MovieAdapter;
import com.streamio.movieapp.databinding.FragmentSearchBinding;

import java.util.Collections;

public class SearchFragment extends Fragment {

    public SearchFragment() {
    }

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
        b.recyclerResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.recyclerResults.setAdapter(adapter);
        adapter.setMovies(Collections.emptyList());

        b.edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (!TextUtils.isEmpty(query)) {
                    // search handled by repository layer; placeholder for now
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }
}
