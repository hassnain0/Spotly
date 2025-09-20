package com.example.spotmate.Activities._2_Home;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.widget.SeekBar;
import android.widget.Toast;
import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity17BookParkingDetailsBinding;
import com.example.spotmate.models.TemporaryBooking;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Act_17_Book_Parking_Details extends AppCompatActivity {
    private Activity17BookParkingDetailsBinding binding;
    private int startHour, startMinute, pricePerHour;
    private String parkingLotId, selectedVehicleId, userId;
    long startTimestamp, endTimestamp, dateTimestamp; // Added timestamps for start, end, and date
    private Calendar selectedDateCalendar ;
    private String currentBookingId = null;
    private String formattedDate;
    private boolean isNavigatedToAct18 = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity17BookParkingDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        BookingUtils.checkAndUpdateBookingStatus();


        init();
        setTimeNow();
        setClickListeners();
    }

    private void init() {
        selectedDateCalendar = Calendar.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        userId = user.getUid();
        initDatePicker();
        initParkingDetails();
        handleDurationChange(); // Calling the function inside init
        handleStartHourSelection(); // Calling the function inside init
        handleEndHourSelection(); // Calling the function inside init
    }

    private void initDatePicker() {
        Calendar calendar = Calendar.getInstance();
        long currentTimeInMillis = calendar.getTimeInMillis();
        binding.datePicker.setMinDate(currentTimeInMillis);
        dateTimestamp = currentTimeInMillis;  // Add this line to set dateTimestamp to the current date

        binding.datePicker.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            handleDateChange(year, month, dayOfMonth); // Using the refactored function
        });
    }

    private void initParkingDetails() {
        parkingLotId = getIntent().getStringExtra("parkingLotId");
        selectedVehicleId = getIntent().getStringExtra("selectedVehicleId");
        fetchParkingLotDetails(parkingLotId);
    }

    private void handleDurationChange() {
        binding.durationSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (progress < 1) {
                    binding.durationSeekBar.setProgress(1);
                } else {
                    updateEndTime();
                    updateTotalCost();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });
    }

    private void handleStartHourSelection() {
        binding.startLayout.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(dateTimestamp); // Use the selected date
            int currentHour = c.get(Calendar.HOUR_OF_DAY);
            int currentMinute = c.get(Calendar.MINUTE);
            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view1, hourOfDay, minute) -> {

                // Set the time into the selectedDateCalendar object
                selectedDateCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                selectedDateCalendar.set(Calendar.MINUTE, minute);

                long selectedTimestamp = selectedDateCalendar.getTimeInMillis();
                Calendar currentCalendar = Calendar.getInstance();
                long currentTimeInMillis = currentCalendar.getTimeInMillis();
                if (selectedTimestamp < currentTimeInMillis) {
                    Toast.makeText(Act_17_Book_Parking_Details.this, "Start time cannot be before the current time.", Toast.LENGTH_SHORT).show();
                    startHour = currentCalendar.get(Calendar.HOUR_OF_DAY);
                    startMinute = currentCalendar.get(Calendar.MINUTE);
                    String time = String.format("%02d:%02d %s", startHour % 12 == 0 ? 12 : startHour % 12, startMinute, startHour < 12 ? "AM" : "PM");
                    binding.startHourText.setText(time);

                    startTimestamp = currentTimeInMillis;  // Setting the startTimestamp to the current time
                    updateEndTime();
                    updateTotalCost();
                    return;
                }
                startHour = hourOfDay;
                startMinute = minute;
                String time = String.format("%02d:%02d %s", hourOfDay % 12 == 0 ? 12 : hourOfDay % 12, minute, hourOfDay < 12 ? "AM" : "PM");
                binding.startHourText.setText(time);
                startTimestamp = selectedTimestamp;  // Setting the startTimestamp here
                updateEndTime();
                updateTotalCost();

            }, currentHour, currentMinute, false);
            timePickerDialog.show();
        });
    }

    private void handleEndHourSelection() {
        binding.endLayout.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            c.setTimeInMillis(dateTimestamp); // Use the selected date
            c.set(Calendar.HOUR_OF_DAY, startHour);
            c.set(Calendar.MINUTE, startMinute);
            c.add(Calendar.HOUR_OF_DAY, binding.durationSeekBar.getProgress());

            int initialHour = c.get(Calendar.HOUR_OF_DAY);
            int initialMinute = c.get(Calendar.MINUTE);


            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view1, hourOfDay, selectedMinute) -> {
                c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                c.set(Calendar.MINUTE, selectedMinute);
                endTimestamp = c.getTimeInMillis(); // This now includes the date + time

                int duration = hourOfDay - startHour;
                if (duration < 0) {
                    duration += 24;
                }
                if (duration < 1) {
                    duration = 1;
                } else if (duration > 8) {
                    duration = 8;
                }
                binding.durationSeekBar.setProgress(duration);
                updateEndTime();
                updateTotalCost();
            }, initialHour, initialMinute, false);  // use initialHour and initialMinute here

            timePickerDialog.show();
        });
    }



    private void setClickListeners() {
        binding.ivBackIcon.setOnClickListener(view -> finish());
        binding.continueButton.setOnClickListener(view -> handleContinueClick());
    }

    private void setTimeNow() {
        Calendar c = Calendar.getInstance();
        int currentHour = c.get(Calendar.HOUR_OF_DAY);
        int currentMinute = c.get(Calendar.MINUTE);
        // Update the class level variables here
        startHour = currentHour;
        startMinute = currentMinute;
        startTimestamp = c.getTimeInMillis();  // Add this line to update startTimestamp

        // Setting the end time to be one hour ahead of current time
        c.add(Calendar.HOUR, 1); // Add 1 hour to current time
        int endHour = c.get(Calendar.HOUR_OF_DAY);
        int endMinute = c.get(Calendar.MINUTE);
        endTimestamp = c.getTimeInMillis();  // Update the endTimestamp here

        String startTime = String.format("%02d:%02d %s", currentHour % 12 == 0 ? 12 : currentHour % 12, currentMinute, currentHour < 12 ? "AM" : "PM");
        binding.startHourText.setText(startTime);

        String endTime = String.format("%02d:%02d %s", endHour % 12 == 0 ? 12 : endHour % 12, endMinute, endHour < 12 ? "AM" : "PM");
        binding.endHourText.setText(endTime);
    }

    private void handleDateChange(int year, int month, int dayOfMonth) {
        selectedDateCalendar.set(year, month, dayOfMonth);
        dateTimestamp = selectedDateCalendar.getTimeInMillis();

        // Save formatted date string (e.g., "2025-09-01")
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        formattedDate = sdf.format(selectedDateCalendar.getTime());
    }



    private void updateEndTime() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, startHour);
        c.set(Calendar.MINUTE, startMinute);
        c.add(Calendar.HOUR_OF_DAY, binding.durationSeekBar.getProgress());
        int hour = c.get(Calendar.HOUR_OF_DAY);
        int minute = c.get(Calendar.MINUTE);
        endTimestamp = c.getTimeInMillis(); // Update the endTimestamp here
        String time = String.format("%02d:%02d %s", hour % 12 == 0 ? 12 : hour % 12, minute, hour < 12 ? "AM" : "PM");
        binding.endHourText.setText(time);
    }

    private void updateTotalCost() {
        String totalCostText = "PKR " + (pricePerHour * binding.durationSeekBar.getProgress()) + " / " + binding.durationSeekBar.getProgress() + " hours";
        SpannableString spannable = new SpannableString(totalCostText);
        int startOfBlueSpan = 0;
        int endOfBlueSpan = 4 + String.valueOf(pricePerHour * binding.durationSeekBar.getProgress()).length();

        spannable.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.blue)), startOfBlueSpan, endOfBlueSpan, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        spannable.setSpan(new StyleSpan(Typeface.BOLD), startOfBlueSpan, endOfBlueSpan, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        binding.totalCost.setText(spannable);
    }
    private void fetchParkingLotDetails(String parkingLotId) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("ParkingLots"); // Assuming "ParkingLots" is the name of the node
        databaseReference.child(parkingLotId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                String hourlyRateStr = dataSnapshot.child("perHourRate").getValue(String.class);
                if (hourlyRateStr != null) {
                    hourlyRateStr = hourlyRateStr.replaceAll("[^0-9]", "");
                    pricePerHour = Integer.parseInt(hourlyRateStr);
                    updateTotalCost();
                } else {
                    Toast.makeText(Act_17_Book_Parking_Details.this, "Error fetching per hour rate", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle possible errors here
                Toast.makeText(Act_17_Book_Parking_Details.this, "Error fetching parking lot details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void handleContinueClick() {
        int duration = binding.durationSeekBar.getProgress();
        String totalCostText = binding.totalCost.getText().toString().trim();
        if (totalCostText.isEmpty()) {
            Toast.makeText(Act_17_Book_Parking_Details.this, "Please select duration and start/end time first.", Toast.LENGTH_SHORT).show();
            return;
        }

        int totalPrice = pricePerHour * duration;

        if (formattedDate == null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            formattedDate = sdf.format(selectedDateCalendar.getTime());
        }
        TemporaryBooking booking = new TemporaryBooking(
                userId,
                parkingLotId,
                selectedVehicleId,
                dateTimestamp,
                formattedDate,
                duration,
                startTimestamp,
                endTimestamp,
                totalPrice
        );

        DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
        String bookingId = tempBookingRef.push().getKey();
        currentBookingId = bookingId;
        if (bookingId != null) {
            tempBookingRef.child(bookingId).setValue(booking)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            isNavigatedToAct18 = true;

                            // Start the new activity with the newly generated booking ID
                            Intent intent = new Intent(Act_17_Book_Parking_Details.this, Act_18_Pick_Parking_Spot.class);
                            intent.putExtra("parkingLotId", getIntent().getStringExtra("parkingLotId"));
                            intent.putExtra("bookingId", bookingId); // Pass the newly generated booking ID
                            intent.putExtra("bookingDate", formattedDate);
                            startActivity(intent);
                        } else {
                            Toast.makeText(Act_17_Book_Parking_Details.this, "Failed to save booking details. Try again.", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            Toast.makeText(Act_17_Book_Parking_Details.this, "Failed to generate booking ID. Try again.", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (!isNavigatedToAct18 && currentBookingId != null) {
            // Remove the temporary booking from the database
            DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            tempBookingRef.child(currentBookingId).removeValue();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentBookingId != null) {
            // Remove the temporary booking from the database
            DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            tempBookingRef.child(currentBookingId).removeValue();
        }
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (!isNavigatedToAct18 && currentBookingId != null) {
            // Remove the temporary booking from the database
            DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            tempBookingRef.child(currentBookingId).removeValue();
            currentBookingId = null;

        }
        isNavigatedToAct18 = false;
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (!isNavigatedToAct18 && currentBookingId != null) {
            // Remove the temporary booking from the database
            DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            tempBookingRef.child(currentBookingId).removeValue();
            currentBookingId = null;
        }
    }


}