package com.example.spotmateAdmin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spotmateAdmin.databinding.Activity13StatusBinding;
import com.example.spotmateAdmin.models.ParkingLot;
import com.example.spotmateAdmin.models.ParkingSlot;
import com.example.spotmateAdmin.Adapters.ParkingLotAdapter; // Ensure you have this adapter
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

public class Act_13_Status extends Fragment {

    private ParkingLotAdapter parkingLotAdapter;
    private DatabaseReference mDatabase;
    private Activity13StatusBinding binding;

    public Act_13_Status() {
        // Empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = Activity13StatusBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        init();
        clickListeners();
        return view;
    }

    private void init() {
        // Initialize RecyclerView
        binding.savedParkingList.setLayoutManager(new LinearLayoutManager(getContext()));
// Initialize the adapter with an empty list
        parkingLotAdapter = new ParkingLotAdapter(getContext(), new ArrayList<>());
        binding.savedParkingList.setAdapter(parkingLotAdapter);

        // Initialize Firebase Database reference
        mDatabase = FirebaseDatabase.getInstance().getReference("ParkingLots");

        fetchSavedParkingLocations();

    }

    private void clickListeners() {
        binding.searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {}

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                filter(charSequence.toString());
            }

            @Override
            public void afterTextChanged(Editable editable) {}
        });


    }

    private void fetchSavedParkingLocations() {
        String currentAdminUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        mDatabase.orderByChild("adminUid").equalTo(currentAdminUid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<ParkingLot> parkingLots = new ArrayList<>();
                for (DataSnapshot lotSnapshot : dataSnapshot.getChildren()) {
                    ParkingLot parkingLot = lotSnapshot.getValue(ParkingLot.class);
                    if (parkingLot != null) {
                        parkingLot.setId(lotSnapshot.getKey());
                        calculateSlotCounts(parkingLot, parkingLots);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void calculateSlotCounts(ParkingLot parkingLot, List<ParkingLot> parkingLots) {
        DatabaseReference slotsRef = FirebaseDatabase.getInstance().getReference("ParkingSlots").child(parkingLot.getId());
        slotsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int available = 0, occupied = 0;
                for (DataSnapshot slotSnapshot : dataSnapshot.getChildren()) {
                    ParkingSlot slot = slotSnapshot.getValue(ParkingSlot.class);
                    if (slot != null && "available".equals(slot.getStatus())) {
                        available++;
                    } else if (slot != null) {
                        occupied++;
                    }
                }
                updateRecyclerView(parkingLot, available, occupied, parkingLots);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void updateRecyclerView(ParkingLot parkingLot, int available, int occupied, List<ParkingLot> parkingLots) {
        parkingLot.setAvailableCount(available);
        parkingLot.setOccupiedCount(occupied);

        if (!parkingLots.contains(parkingLot)) {
            parkingLots.add(parkingLot);
        }

        if (parkingLotAdapter == null) {
            parkingLotAdapter = new ParkingLotAdapter(getContext(), parkingLots);
            binding.savedParkingList.setAdapter(parkingLotAdapter);
        } else {
            parkingLotAdapter.updateList(parkingLots);
        }
            parkingLotAdapter.setParkingLotClickListener(clickedParkingLot -> {

            Act_11_Edit_Delete_BottomSheet bottomSheet = Act_11_Edit_Delete_BottomSheet.newInstance(clickedParkingLot.getName(), clickedParkingLot.getAddress(),false,false,true);

            bottomSheet.setOptionsListener(new Act_11_Edit_Delete_BottomSheet.OptionsListener() {
                @Override
                public void onEdit(String parkingLotId) {
                    // Handle the edit action
                    Intent intent = new Intent(getContext(), Act_10_EditParkingLot.class);
                    intent.putExtra("PARKING_LOT_ID", parkingLotId);
                    startActivity(intent);
                }

                @Override
                public void onDelete(String parkingLotId) {
                    // Handle the delete action
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete Parking Lot")
                            .setMessage("Are you sure you want to permanently delete this parking lot?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                DatabaseReference ref = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
                                ref.removeValue();
                                Toast.makeText(getContext(), "Parking lot deleted", Toast.LENGTH_SHORT).show();
                                // Refresh data or reload fragment as needed
                            })
                            .setNegativeButton("No", null)
                            .show();
                }
            });
            bottomSheet.show(getParentFragmentManager(), bottomSheet.getTag());
        });

    }

    private void filter(String text) {
        ArrayList<ParkingLot> filteredList = new ArrayList<>();
        for (ParkingLot item : parkingLotAdapter.getParkingLots()) { // Assuming this method exists in your adapter
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        parkingLotAdapter.updateList(filteredList);
    }
}
