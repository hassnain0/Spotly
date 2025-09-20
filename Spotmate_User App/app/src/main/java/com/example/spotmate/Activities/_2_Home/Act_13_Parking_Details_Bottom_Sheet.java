package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity13ParkingDetailsBottomBinding;
import com.example.spotmate.models.ParkingLot;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

public class Act_13_Parking_Details_Bottom_Sheet extends BottomSheetDialogFragment {
    private Activity13ParkingDetailsBottomBinding binding;
    String  parkingLotId,parkingLotName,imageUrl;

    private DatabaseReference mDatabase;
    Bundle args ;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = Activity13ParkingDetailsBottomBinding.inflate(getLayoutInflater());
        mDatabase = FirebaseDatabase.getInstance().getReference();
        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        args = getArguments();

        if (args != null) {
            parkingLotName = args.getString("parkingLotName");
        }
        fetchAndDisplayDetails(parkingLotName);

    }

    @Override
    public void onResume() {
        super.onResume();
        if (parkingLotName != null) {
            fetchAndDisplayDetails(parkingLotName);
        }
    }
    public static Act_13_Parking_Details_Bottom_Sheet newInstance(String parkingLotName) {
        Act_13_Parking_Details_Bottom_Sheet fragment = new Act_13_Parking_Details_Bottom_Sheet();
        Bundle args = new Bundle();
        args.putString("parkingLotName", parkingLotName);
        fragment.setArguments(args);
        return fragment;
    }
    private void fetchAndDisplayDetails(String parkingLotName) {
        DatabaseReference parkingLotsRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
        Query query = parkingLotsRef.orderByChild("name").equalTo(parkingLotName);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    DataSnapshot parkingLotSnapshot = dataSnapshot.getChildren().iterator().next();
                    ParkingLot parkingLot = parkingLotSnapshot.getValue(ParkingLot.class);
                    parkingLotId = parkingLotSnapshot.getKey();
                    if (parkingLotSnapshot.hasChild("isSaved")) {
                        parkingLot.setSaved(parkingLotSnapshot.child("isSaved").getValue(Boolean.class));
                    }
                    if (parkingLot != null) {
                        String imageUrl = parkingLot.getImageUrl();

                        // Check that the imageUrl is not null or empty before loading
                        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                            Picasso.get()
                                    .load(imageUrl)
                                    .networkPolicy(NetworkPolicy.OFFLINE) // Try cache first
                                    .into(binding.parkingLotCoverImage, new Callback() {
                                        @Override
                                        public void onSuccess() {
                                            // Image loaded from cache
                                        }

                                        @Override
                                        public void onError(Exception e) {
                                            // Load online if cache fails
                                            Picasso.get()
                                                    .load(imageUrl)
                                                    .into(binding.parkingLotCoverImage);
                                        }
                                    });
                        } else {
                            // Optionally set a placeholder or hide the image view
                            binding.parkingLotCoverImage.setImageResource(R.drawable.booking_back); // make sure to add this drawable
                        }

                        binding.parkingLotName.setText(parkingLot.getName());
                        binding.parkingLotAddress.setText(parkingLot.getAddress());

                        // Set bookmark icon based on isSaved attribute
                        if (Boolean.TRUE.equals(parkingLot.isSaved())) {
                            binding.bookmarkIcon.setImageResource(R.drawable.bookmark_filled_blue);
                        } else {
                            binding.bookmarkIcon.setImageResource(R.drawable.bookmark_empty_blue);
                        }

                        binding.cancelButton.setOnClickListener(v -> dismiss());

                        binding.bookmarkIcon.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Drawable currentDrawable = binding.bookmarkIcon.getDrawable();
                                Drawable emptyDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_empty_blue);
                                Drawable filledDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_filled_blue);

                                DatabaseReference parkingLotRef = mDatabase.child("ParkingLots").child(parkingLotSnapshot.getKey());

                                if (currentDrawable.getConstantState().equals(emptyDrawable.getConstantState())) {
                                    binding.bookmarkIcon.setImageResource(R.drawable.bookmark_filled_blue);
                                    parkingLotRef.child("isSaved").setValue(true);
                                    Toast.makeText(v.getContext(), "Parking Lot Saved to Bookmarks", Toast.LENGTH_SHORT).show();
                                } else if (currentDrawable.getConstantState().equals(filledDrawable.getConstantState())) {
                                    binding.bookmarkIcon.setImageResource(R.drawable.bookmark_empty_blue);
                                    parkingLotRef.child("isSaved").setValue(false);
                                    Toast.makeText(v.getContext(), "Parking Lot Removed from Bookmarks", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });

                        binding.detailsButton.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(requireContext(), Act_14_Parking_Details.class);
                                intent.putExtra("parkingLotId", parkingLotId);
                                startActivity(intent);
                            }
                        });

                    } else {
                        Log.d("ACT_14", "Parsed parking lot object is null");
                    }

                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FIREBASE_ERROR", databaseError.getMessage());
            }
        });
    }

}
