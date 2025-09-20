package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity14ParkingDetailsBinding;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

public class Act_14_Parking_Details extends AppCompatActivity {

    Activity14ParkingDetailsBinding binding;
    DatabaseReference parkingLotRef;
    String imageUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity14ParkingDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();
        onclickListeners();
    }

    private void init() {
        fetchAndDisplayDetails();  // using hardcoded ID
    }

    private void onclickListeners() {
        binding.cancelButton.setOnClickListener(v -> onBackPressed());
        binding.ivBackIcon.setOnClickListener(view -> finish());

        binding.bookButton.setOnClickListener(view -> {
            Intent selectVehicleIntent = new Intent(Act_14_Parking_Details.this, Act_15_Select_Vehicle.class);
            selectVehicleIntent.putExtra("parkingLotId", getIntent().getStringExtra("parkingLotId"));
            startActivity(selectVehicleIntent);
        });
    }

    private void fetchAndDisplayDetails() {

        String parkingLotId = "-OYRTTvpColb_ZzV36hT";
        parkingLotRef = FirebaseDatabase.getInstance()
                .getReference("ParkingLots")
                .child(parkingLotId);

        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                try {
                    if (dataSnapshot.exists()) {
                        ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                        if (parkingLot == null) {
                            Log.e("ACT_14", "Parking lot object is null after parsing");
                            Toast.makeText(Act_14_Parking_Details.this, "Failed to load parking lot details", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (dataSnapshot.hasChild("isSaved")) {
                            Boolean isSaved = dataSnapshot.child("isSaved").getValue(Boolean.class);
                            if (isSaved != null) {
                                parkingLot.setSaved(isSaved);
                            }
                        }

                        imageUrl = parkingLot.getImageUrl();

                        // ✅ Handle empty or null imageUrl safely
                        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                            Picasso.get()
                                    .load(imageUrl)
                                    .networkPolicy(NetworkPolicy.OFFLINE)
                                    .into(binding.parkingLotCoverImage, new Callback() {
                                        @Override
                                        public void onSuccess() {
                                            // Loaded from cache
                                        }

                                        @Override
                                        public void onError(Exception e) {
                                            // Load from network
                                            Picasso.get()
                                                    .load(imageUrl)
                                                    .into(binding.parkingLotCoverImage);
                                        }
                                    });
                        } else {
                            // ✅ Use fallback image if no imageUrl is set
                            binding.parkingLotCoverImage.setImageResource(R.drawable._327781);
                            Log.w("ACT_14", "No image URL found, using placeholder.");
                        }

                        binding.parkingLotName.setText(parkingLot.getName() != null ? parkingLot.getName() : "N/A");
                        binding.parkingLotAddress.setText(parkingLot.getAddress() != null ? parkingLot.getAddress() : "N/A");
                        binding.descriptionText.setText(parkingLot.getDescription() != null ? parkingLot.getDescription() : "No Description Available");
                        binding.priceText.setText("PKR " + (parkingLot.getPerHourRate() != null ? parkingLot.getPerHourRate() : "0"));

                        binding.bookmarkIcon.setImageResource(parkingLot.isSaved() ?
                                R.drawable.bookmark_filled_blue :
                                R.drawable.bookmark_empty_blue);

                        binding.bookmarkIcon.setOnClickListener(v -> {
                            try {
                                Drawable currentDrawable = binding.bookmarkIcon.getDrawable();
                                Drawable emptyDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_empty_blue);
                                Drawable filledDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_filled_blue);

                                if (currentDrawable.getConstantState().equals(emptyDrawable.getConstantState())) {
                                    binding.bookmarkIcon.setImageResource(R.drawable.bookmark_filled_blue);
                                    parkingLotRef.child("isSaved").setValue(true);
                                    Toast.makeText(v.getContext(), "Parking Lot Saved to Bookmarks", Toast.LENGTH_SHORT).show();
                                } else if (currentDrawable.getConstantState().equals(filledDrawable.getConstantState())) {
                                    binding.bookmarkIcon.setImageResource(R.drawable.bookmark_empty_blue);
                                    parkingLotRef.child("isSaved").setValue(false);
                                    Toast.makeText(v.getContext(), "Parking Lot Removed from Bookmarks", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                Log.e("ACT_14", "Error handling bookmark toggle: " + e.getMessage(), e);
                                Toast.makeText(Act_14_Parking_Details.this, "Error updating bookmark", Toast.LENGTH_SHORT).show();
                            }
                        });

                    } else {
                        Log.d("ACT_14", "No matching parking lot found in Firebase");
                        Toast.makeText(Act_14_Parking_Details.this, "Parking lot not found", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception ex) {
                    Log.e("ACT_14", "Exception in onDataChange: " + ex.getMessage(), ex);
                    Toast.makeText(Act_14_Parking_Details.this, "Something went wrong. Please try again.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.d("ACT_14", "Error fetching parking lot from Firebase: " + databaseError.getMessage());
            }
        });
    }
}
