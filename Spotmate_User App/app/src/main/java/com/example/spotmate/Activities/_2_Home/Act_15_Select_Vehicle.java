package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity15SelectVehicleBinding;
import com.example.spotmate.models.Vehicle;
import com.example.spotmate.RecyclerViews.ItemVehicle.VehicleAdapter;
import com.example.spotmate.RecyclerViews.ItemVehicle.VehicleManager;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Act_15_Select_Vehicle extends AppCompatActivity {

    private Activity15SelectVehicleBinding binding;
    private VehicleAdapter adapter;
    private List<Vehicle> vehicles = new ArrayList<>();
    private VehicleManager vehicleManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity15SelectVehicleBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();
        onclickListeners();
    }

    private void init()
    {
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VehicleAdapter(vehicles, this);
        binding.recyclerView.setAdapter(adapter);
        vehicleManager = VehicleManager.getInstance();

    }
    private void onclickListeners()
    {
        binding.ivBackIcon.setOnClickListener(view -> finish());
        binding.addVehicleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Act_15_Select_Vehicle.this, Act_16_Add_New_Vehicle.class);
                startActivity(intent);
            }
        });

        binding.continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (adapter.getSelectedItem() == -1) {
                    Toast.makeText(Act_15_Select_Vehicle.this, "Select a vehicle", Toast.LENGTH_SHORT).show();
                } else {
                    // Get the selected vehicle
                    Vehicle selectedVehicle = vehicles.get(adapter.getSelectedItem());
                    if (getIntent() != null) {
                        Intent outgoingIntent = new Intent(Act_15_Select_Vehicle.this, Act_17_Book_Parking_Details.class);
                        // Only pass the selected car's ID and the parking lot ID to the next activity
                        outgoingIntent.putExtra("selectedVehicleId", selectedVehicle.getId());
                        outgoingIntent.putExtra("parkingLotId", getIntent().getStringExtra("parkingLotId"));
                        startActivity(outgoingIntent);
                    }
                }
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        vehicleManager.fetchVehicles(userId, new VehicleManager.VehicleDataChangeListener() {
            @Override
            public void onVehicleDataChanged(List<Vehicle> newVehicles) {
                vehicles.clear();
                vehicles.addAll(newVehicles);
                adapter.notifyDataSetChanged();
            }
        });
    }
}