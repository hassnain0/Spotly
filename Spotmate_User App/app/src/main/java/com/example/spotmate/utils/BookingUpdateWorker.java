package com.example.spotmate.utils;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

public class BookingUpdateWorker extends Worker {
    public BookingUpdateWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        // Insert the logic to check and update bookings here
        BookingUtils.checkAndUpdateBookingStatus();

        // Indicate whether the work finished successfully with the Result
        return Result.success();
    }
}
