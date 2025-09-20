package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.spotmate.RecyclerViews.ParkingSpot.ParkingSpotAdapter;
import com.example.spotmate.databinding.Activity18PickParkingSpotBinding;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Act_18_Pick_Parking_Spot extends AppCompatActivity {
    Activity18PickParkingSpotBinding binding;
    private ParkingSpotAdapter adapter;
    private String selectedParkingLotID, userId, bookingId;
    private long bookingStartTime, bookingEndTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity18PickParkingSpotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        BookingUtils.checkAndUpdateBookingStatus();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userId = user.getUid();
        } else {
            userId = null;
        }

        init();

        // Step 1: Get booking details (start & end time)
        bookingId = getIntent().getStringExtra("bookingId");
        fetchBookingDetailsThenSlots();

        onclickListeners();
    }

    private void init(){
        selectedParkingLotID = getIntent().getStringExtra("parkingLotId");
        adapter = new ParkingSpotAdapter();
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        binding.recyclerView.setLayoutManager(gridLayoutManager);
        binding.recyclerView.setAdapter(adapter);
    }

    private void onclickListeners()
    {
        binding.ivBackIcon.setOnClickListener(v -> finish());

        binding.continueButton.setOnClickListener(v -> {
            String selectedSlotId = adapter.getSelectedSlotId();

            if (selectedSlotId != null) {
                Log.d("SelectedSpot", "Selected Parking Slot ID: " + selectedSlotId);

                if (userId != null) {
                    saveSelectedSpotToTemporaryBooking(selectedSlotId);
                } else {
                    Toast.makeText(Act_18_Pick_Parking_Spot.this, "Cannot continue. User Authentication Failed.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(Act_18_Pick_Parking_Spot.this, "Please select an available parking spot first!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    /**
     * Step 1: Fetch booking details from TemporaryBooking
     */
    private void fetchBookingDetailsThenSlots() {
        DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking").child(bookingId);
        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                bookingStartTime = snapshot.child("startTime").getValue(Long.class);
                bookingEndTime = snapshot.child("endTime").getValue(Long.class);

                if (bookingStartTime > 0 && bookingEndTime > 0) {
                    // Once we have booking time, fetch parking slots
                    fetchDataFromFirebase();
                } else {
                    Toast.makeText(Act_18_Pick_Parking_Spot.this, "Error fetching booking time.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

    /**
     * Step 2: Fetch ParkingSlots & filter by time conflicts
     */
    private void fetchDataFromFirebase() {
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        DatabaseReference parkingSlotsRef = database.getReference("ParkingSlots");

        parkingSlotsRef.child(selectedParkingLotID).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Map<String, String>> parkingSpots = new ArrayList<>();

                for (DataSnapshot spotSnapshot : dataSnapshot.getChildren()) {
                    String spotId = spotSnapshot.getKey();
                    String status = spotSnapshot.child("status").getValue(String.class);
                    String slotName = spotSnapshot.child("slotName").getValue(String.class);

                    boolean isAvailable = true;

                    // Check if slot has existing bookings
                    if (spotSnapshot.hasChild("bookings")) {
                        for (DataSnapshot booking : spotSnapshot.child("bookings").getChildren()) {
                            long existingStart = booking.child("startTime").getValue(Long.class);
                            long existingEnd = booking.child("endTime").getValue(Long.class);

                            // Check overlap: (StartA < EndB && StartB < EndA)
                            if (bookingStartTime < existingEnd && existingStart < bookingEndTime) {
                                isAvailable = false;
                                break;
                            }
                        }
                    }

                    if ("available".equals(status) && isAvailable) {
                        Map<String, String> spotData = new HashMap<>();
                        spotData.put("id", spotId);
                        spotData.put("slotName", slotName);
                        spotData.put("status", "available");
                        parkingSpots.add(spotData);
                    }
                }

                adapter.setParkingSpots(parkingSpots);
            }

            @Override
            public void onCancelled(DatabaseError error) { }
        });
    }

    /**
     * Step 3: Save chosen slot into TemporaryBooking
     */
    private void saveSelectedSpotToTemporaryBooking(String selectedSlotId) {
        DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking")
                .child(bookingId);

        tempBookingRef.child("selectedSlotId").setValue(selectedSlotId)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("TemporaryBooking", "Selected parking slot ID updated successfully: " + selectedSlotId);

                        Intent intent = new Intent(Act_18_Pick_Parking_Spot.this, Act_19_Select_Payment_Method.class);
                        intent.putExtra("bookingId", bookingId);
                        startActivity(intent);
                    } else {
                        Log.e("TemporaryBooking", "Failed to update selected parking slot ID: " + task.getException());
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BookingUtils.checkAndUpdateBookingStatus();
    }
}
