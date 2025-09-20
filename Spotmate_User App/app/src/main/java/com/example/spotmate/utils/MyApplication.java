package com.example.spotmate.utils;

import android.app.Application;

import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.squareup.picasso.LruCache;
import com.squareup.picasso.Picasso;

import java.util.concurrent.TimeUnit;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Configure Picasso
        Picasso.Builder builder = new Picasso.Builder(this);
        builder.memoryCache(new LruCache(50 * 1024 * 1024)); // Use 50MB cache
        Picasso.setSingletonInstance(builder.build());

        scheduleBookingUpdateWork();

    }
    private void scheduleBookingUpdateWork() {
        PeriodicWorkRequest bookingUpdateWork =
                new PeriodicWorkRequest.Builder(BookingUpdateWorker.class, 1, TimeUnit.MINUTES)
                        .build();

        WorkManager.getInstance(this).enqueue(bookingUpdateWork);
    }
}