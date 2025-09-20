package com.example.spotmate.Activities._4_Booking._3_Saved;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spotmate.R;
import com.example.spotmate.Activities._2_Home.Act_14_Parking_Details;
import com.example.spotmate.RecyclerViews.ItemsSaved.savedParkingAdapter;
import com.example.spotmate.databinding.Activity26BottomNavSavedBinding;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Act_26_Saved_Fragment extends Fragment {

    private savedParkingAdapter saved_parkinglot;
    private DatabaseReference mDatabase;
    private final List<ParkingLot> savedParkingList = new ArrayList<>();
    private @NonNull Activity26BottomNavSavedBinding binding;
    private static final String TAG = "SavedFragment";

    public Act_26_Saved_Fragment() {
        // required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = Activity26BottomNavSavedBinding.inflate(inflater, container, false);
            View view = binding.getRoot();
            init();
            clickListeners();
            return view;
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: ", e);
            return new View(requireContext());
        }
    }

    private void init() {
        try {
            binding.savedParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
            mDatabase = FirebaseDatabase.getInstance().getReference("ParkingLots");
            fetchSavedParkingLocations();
        } catch (Exception e) {
            Log.e(TAG, "Initialization failed: ", e);
        }
    }

    private void clickListeners() {
        binding.searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    filter(s.toString());
                } catch (Exception e) {
                    Log.e(TAG, "Search filtering failed: ", e);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchSavedParkingLocations() {
        try {
            mDatabase.orderByChild("isSaved").equalTo(true).addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    try {
                        savedParkingList.clear();
                        for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                            ParkingLot parkingLot = snapshot.getValue(ParkingLot.class);
                            if (parkingLot != null) {
                                savedParkingList.add(parkingLot);
                            }
                        }

                        saved_parkinglot = new savedParkingAdapter(getContext(), savedParkingList);
                        binding.savedParkingList.setAdapter(saved_parkinglot);

                        saved_parkinglot.setOnItemClickListener(position -> {
                            try {
                                if (position >= 0 && position < savedParkingList.size()) {
                                    ParkingLot selectedLot = savedParkingList.get(position);
                                    if (selectedLot != null && selectedLot.getName() != null) {
                                        Intent intent = new Intent(getContext(), Act_14_Parking_Details.class);
                                        DatabaseReference parkingLotsRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
                                        Query query = parkingLotsRef.orderByChild("name").equalTo(selectedLot.getName());

                                        query.addListenerForSingleValueEvent(new ValueEventListener() {
                                            @Override
                                            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                                                if (dataSnapshot.exists()) {
                                                    DataSnapshot parkingLotSnapshot = dataSnapshot.getChildren().iterator().next();
                                                    String parkingLotId = parkingLotSnapshot.getKey();
                                                    if (parkingLotId != null) {
                                                        intent.putExtra("parkingLotId", parkingLotId);
                                                        startActivity(intent);
                                                    } else {
                                                        Toast.makeText(getContext(), "Parking ID not found", Toast.LENGTH_SHORT).show();
                                                    }
                                                } else {
                                                    Log.d(TAG, "Parking lot not found for selected name");
                                                    Toast.makeText(getContext(), "Parking lot not found", Toast.LENGTH_SHORT).show();
                                                }
                                            }

                                            @Override
                                            public void onCancelled(@NonNull DatabaseError error) {
                                                Log.e(TAG, "Query cancelled: ", error.toException());
                                            }
                                        });
                                    } else {
                                        Toast.makeText(getContext(), "Invalid parking lot selected", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error handling item click: ", e);
                            }
                        });

                    } catch (Exception e) {
                        Log.e(TAG, "Error processing fetched data: ", e);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Firebase fetch cancelled: ", error.toException());
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error fetching saved parking: ", e);
        }
    }

    private void filter(String text) {
        ArrayList<ParkingLot> filteredList = new ArrayList<>();
        for (ParkingLot item : savedParkingList) {
            if (item.getName() != null && item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (saved_parkinglot != null) {
            saved_parkinglot.filterList(filteredList);
        }
    }
}
