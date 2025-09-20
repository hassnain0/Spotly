package com.example.spotmate.RecyclerViews.ItemVehicle;

import androidx.annotation.NonNull;

import com.example.spotmate.models.Vehicle;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class VehicleManager {
    private static VehicleManager instance = null;
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final DatabaseReference databaseReference;

    private VehicleManager() {
        databaseReference = FirebaseDatabase.getInstance().getReference("Vehicles");
    }

    public static VehicleManager getInstance() {
        if (instance == null) {
            instance = new VehicleManager();
        }
        return instance;
    }

    public void fetchVehicles(String userId, VehicleDataChangeListener listener) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Vehicles");
        databaseReference.orderByChild("userId").equalTo(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<Vehicle> newVehicles = new ArrayList<>();
                for (DataSnapshot vehicleSnapshot : dataSnapshot.getChildren()) {
                    Vehicle vehicle = vehicleSnapshot.getValue(Vehicle.class);
                    if (vehicle != null) {
                        vehicle.setId(vehicleSnapshot.getKey());  // Set the ID using the Firebase key
                        newVehicles.add(vehicle);
                    }
                }
                listener.onVehicleDataChanged(newVehicles);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }

    public interface VehicleDataChangeListener {
        void onVehicleDataChanged(List<Vehicle> newVehicles);
    }

}
