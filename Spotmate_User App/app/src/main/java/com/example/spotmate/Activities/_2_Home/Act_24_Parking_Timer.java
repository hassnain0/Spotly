package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity24ParkingTimerBinding;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Act_24_Parking_Timer extends AppCompatActivity {

    DatabaseReference bookingRef;
    String bookingId,userId;
    Activity24ParkingTimerBinding binding;
    private CountDownTimer countDownTimer;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity24ParkingTimerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        BookingUtils.checkAndUpdateBookingStatus();
        bookingId = getIntent().getStringExtra("bookingId");
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        init();
        onClickListeners();
        populateFields();


    }

    private void init()
    {
        bookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId).child(bookingId);
        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                long endTime = dataSnapshot.child("endTime").getValue(Long.class);
                long startTime = dataSnapshot.child("startTime").getValue(Long.class);

                // Now, initiate the countdown timer
                initCountdownTimer(endTime,startTime);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors here
            }
        });
    }
    private void onClickListeners() {
        binding.ivBackIcon.setOnClickListener(view -> finish());

        binding.extentTimerButton.setOnClickListener(v -> {
            Intent intent = new Intent(Act_24_Parking_Timer.this, Act_25_Extend_Parking_Time.class);
            intent.putExtra("bookingId", bookingId);
            startActivity(intent);
        });
    }
    private void initCountdownTimer(long endTime,long startTime) {
        long currentTime = System.currentTimeMillis();
        long totalTime = endTime - currentTime; // Remaining duration of the timer
        long elapsedDuration = currentTime - startTime; // Elapsed time since the start
        long totalDuration = endTime - startTime; // Total duration from start to end

        if (totalTime <= 0) {
            // If the end time is in the past, set the progress to 0 and display "00:00:00"
            binding.progressText.setText("00:00:00");
            binding.progressBar.setProgress(0);
            return;
        }

        // Set progress bar's max value to total duration in seconds
        binding.progressBar.setMax((int) (totalDuration / 1000));

        // Calculate initial progress
        int initialProgress = (int) ((totalDuration - elapsedDuration) / 1000);
        binding.progressBar.setProgress(initialProgress);

        // Cancel the existing timer (if any) before initializing a new one
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer=new CountDownTimer(totalTime, 1000) {
            public void onTick(long millisUntilFinished) {
                int totalSeconds = (int) (millisUntilFinished / 1000);
                int hours = totalSeconds / 3600;
                int minutes = (totalSeconds % 3600) / 60;
                int seconds = totalSeconds % 60;

                String timeLeftFormatted = String.format("%02d:%02d:%02d", hours, minutes, seconds);
                binding.progressText.setText(timeLeftFormatted);

                // Decrease progress for the progress bar
                binding.progressBar.setProgress(binding.progressBar.getProgress() - 1);
            }

            public void onFinish() {
                binding.progressText.setText("00:00:00");
                binding.progressBar.setProgress(0);
            }
        }.start();
    }

    private void populateFields() {
        if (bookingId != null) {
            bookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking");
            bookingRef.child(userId).child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        binding.duration.setText(String.valueOf(dataSnapshot.child("duration").getValue(Long.class)));
                        long startTimeTimestamp = dataSnapshot.child("startTime").getValue(Long.class);
                        long endTimeTimestamp = dataSnapshot.child("endTime").getValue(Long.class);
                        long selectedDateTimestamp = dataSnapshot.child("selectedDate").getValue(Long.class);

                        String startTime = convertTimestampToTime(startTimeTimestamp);
                        String endTime = convertTimestampToTime(endTimeTimestamp);
                        String formattedDate = convertTimestampToDate(selectedDateTimestamp);

                        String hoursFormat = startTime + " - " + endTime;
                        binding.hours.setText(hoursFormat);
                        binding.selectedDate.setText(formattedDate);


                        String parkingLotId = dataSnapshot.child("parkingLotId").getValue(String.class);
                        String selectedVehicleId = dataSnapshot.child("selectedVehicleId").getValue(String.class);
                        String selectedSlotId = dataSnapshot.child("selectedSlotId").getValue(String.class);
                        String selectedPaymentMethodId= getIntent().getStringExtra("selectedPaymentMethodId");

                        populateParkingLotDetails(parkingLotId);
                        populateParkingSpotDetails(parkingLotId,selectedSlotId);
                        populateVehicleDetails(selectedVehicleId);

                    }
                }
                @Override
                public void onCancelled(DatabaseError databaseError) {
                }
            });
        }
        else {
            Log.e("populateFields", "bookingId is null");
        }
    }

    private void populateParkingLotDetails(String selectedParkingLot) {
        DatabaseReference parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(selectedParkingLot);
        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String parkingLotName = dataSnapshot.child("name").getValue(String.class);
                    String parkingLotAddress = dataSnapshot.child("address").getValue(String.class);
                    // Update TextViews with parking spot details
                    binding.ParkingLotName.setText(parkingLotName);
                    binding.ParkingLotAddress.setText(parkingLotAddress);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

    }

    private String convertTimestampToTime(long timestamp) {
        // Convert timestamp to Calendar object
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // Format the time in AM/PM format (e.g., 09:00 AM)
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return timeFormat.format(calendar.getTime());
    }
    private String convertTimestampToDate(long timestamp) {
        // Convert timestamp to Calendar object
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // Format the date (e.g., December 20, 2023)
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        return dateFormat.format(calendar.getTime());
    }
    private void populateParkingSpotDetails(String selectedParkingLot,String selectedSlotId) {
        DatabaseReference parkingSpotRef = FirebaseDatabase.getInstance().getReference("ParkingSlots").child(selectedParkingLot).child(selectedSlotId);
        parkingSpotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String SelectedSpot = dataSnapshot.child("slotName").getValue(String.class);
                    // Update TextViews with parking spot details
                    binding.selectedParkingSpot.setText(SelectedSpot);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors if any
            }
        });
    }
    private void populateVehicleDetails(String selectedVehicleId) {
        // Reference to the Firebase node containing vehicle details
        DatabaseReference vehicleRef = FirebaseDatabase.getInstance().getReference("Vehicles").child(selectedVehicleId);

        vehicleRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String brandName = dataSnapshot.child("brandName").getValue(String.class);
                    String carName = dataSnapshot.child("name").getValue(String.class);
                    String carNumber = dataSnapshot.child("number").getValue(String.class);

                    // Combine brand name, car name, and car number
                    String vehicleDetails = brandName + " " + carName + " (" + carNumber + ")";

                    // Update TextView with vehicle details
                    binding.selectedVehicle.setText(vehicleDetails);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors if any
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();


        BookingUtils.checkAndUpdateBookingStatus();
        init();
        populateFields();
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

}
