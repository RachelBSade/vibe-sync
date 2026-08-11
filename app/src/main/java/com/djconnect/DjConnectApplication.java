package com.djconnect;

import android.app.Application;

import com.google.android.material.color.DynamicColors;

/**
 * Application entry point. Dynamic color must be registered here (before any
 * Activity is created) — registering it inside an Activity's onCreate is too
 * late for that Activity itself.
 */
public class DjConnectApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        DynamicColors.applyToActivitiesIfAvailable(this);
    }
}
