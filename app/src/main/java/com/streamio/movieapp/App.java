package com.streamio.movieapp;

import android.app.Application;
import androidx.multidex.MultiDexApplication;

import com.google.firebase.FirebaseApp;

public class App extends MultiDexApplication {
    private static App instance;

    public static App getInstance() {
        return instance;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }
    }
}
