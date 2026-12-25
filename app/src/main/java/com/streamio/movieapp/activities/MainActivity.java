package com.streamio.movieapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.streamio.movieapp.BaseActivity;
import com.streamio.movieapp.R;
import com.streamio.movieapp.auth.FirebaseAuthHelper;
import com.streamio.movieapp.databinding.ActivityMainBinding;
import com.streamio.movieapp.fragments.DiscoverFragment;
import com.streamio.movieapp.fragments.HomeFragment;
import com.streamio.movieapp.fragments.ProfileFragment;
import com.streamio.movieapp.fragments.SearchFragment;
import com.streamio.movieapp.fragments.WatchlistFragment;

public class MainActivity extends BaseActivity<ActivityMainBinding> {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityMainBinding b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b);

        bottomNavigation = b.bottomNavigation;
        bottomNavigation.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    loadFragment(new HomeFragment());
                    return true;
                } else if (id == R.id.nav_discover) {
                    loadFragment(new DiscoverFragment());
                    return true;
                } else if (id == R.id.nav_search) {
                    loadFragment(new SearchFragment());
                    return true;
                } else if (id == R.id.nav_watchlist) {
                    loadFragment(new WatchlistFragment());
                    return true;
                } else if (id == R.id.nav_profile) {
                    loadFragment(new ProfileFragment());
                    return true;
                }
                return false;
            }
        });

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    @Override
    protected void onDestroy() {
        FirebaseAuthHelper.getInstance().getFirebaseAuth();
        super.onDestroy();
    }
}
