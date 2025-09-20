package com.example.spotmateAdmin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.spotmateAdmin.Adapters.ParkingSlotAdapter;
import com.example.spotmateAdmin.models.ParkingSlot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import android.widget.ImageButton;

import java.util.ArrayList;
import java.util.List;

public class Act_12_Edit_ParkingSlots extends AppCompatActivity {

    private EditText editTextNumberOfSlots;
    private RecyclerView recyclerViewParkingSlots;
    private AppCompatButton buttonContinue;
    private ParkingSlotAdapter adapter;



    private List<String> parkingSlots = new ArrayList<>();
    private String parkingLotId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_12_edit_parking_slots);

        editTextNumberOfSlots = findViewById(R.id.editTextNumberOfSlots);
        buttonContinue = findViewById(R.id.buttonContinue);
        recyclerViewParkingSlots = findViewById(R.id.recyclerViewParkingSlots);
        parkingLotId = getIntent().getStringExtra("PARKING_LOT_ID");
        buttonContinue.setVisibility(View.GONE);

        setupRecyclerView();

        editTextNumberOfSlots.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().isEmpty()) {
                    parkingSlots.clear();
                    adapter.notifyDataSetChanged();
                    recyclerViewParkingSlots.setVisibility(View.GONE);
                    buttonContinue.setVisibility(View.GONE);
                    return;
                }

                try {
                    int numSlots = Integer.parseInt(s.toString());
                    generateParkingSlots(numSlots);
                    recyclerViewParkingSlots.setVisibility(View.VISIBLE);
                    buttonContinue.setVisibility(View.VISIBLE);
                } catch (NumberFormatException e) {
                    // Handle invalid input
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });


        buttonContinue.setOnClickListener(v -> {
            // Check if the editTextNumberOfSlots has an integer greater than zero
            int numSlots = 0;
            try {
                numSlots = Integer.parseInt(editTextNumberOfSlots.getText().toString());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid number of slots!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (numSlots <= 0) {
                Toast.makeText(this, "Please enter a valid number of slots greater than zero!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (parkingSlots.size() != numSlots) {
                generateParkingSlots(numSlots);
                recyclerViewParkingSlots.setVisibility(View.VISIBLE);
                editTextNumberOfSlots.setVisibility(View.GONE);
                return;
            }
            for (String slotName : parkingSlots) {
                if (slotName.trim().isEmpty()) {
                    Toast.makeText(this, "Please fill all parking slots!", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            updateParkingSlotsToFirebase();



        });
    }


    private void setupRecyclerView() {
        adapter = new ParkingSlotAdapter(this, parkingSlots);
        recyclerViewParkingSlots.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewParkingSlots.setAdapter(adapter);
    }

    private void generateParkingSlots(int numSlots) {
        parkingSlots.clear();
        for (int i = 0; i < numSlots; i++) {
            parkingSlots.add("");  // initially all slots are empty
        }
        adapter.notifyDataSetChanged();
    }
    private String getNextValue(String currentValue) {
        if (currentValue.isEmpty()) return "";

        int idx = currentValue.length() - 1;
        // Traverse from the end to find where the number starts
        while (idx >= 0 && Character.isDigit(currentValue.charAt(idx))) {
            idx--;
        }

        // If there's a number at the end
        if (idx != currentValue.length() - 1) {
            String numberPart = currentValue.substring(idx + 1);
            int number = Integer.parseInt(numberPart);
            number++;  // Increment the number
            return currentValue.substring(0, idx + 1) + number;  // Combine prefix with incremented number
        } else {
            char lastChar = currentValue.charAt(currentValue.length() - 1);
            String prefix = currentValue.substring(0, currentValue.length() - 1);

            if (lastChar == 'Z') {
                return prefix + "A";
            } else {
                return prefix + (char)(lastChar + 1);
            }
        }
    }

    private void updateParkingSlotsToFirebase() {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("ParkingSlots");

        // Check if the parkingLotId exists
        reference.child(parkingLotId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Here, even if the parkingLotId does not exist, we're going to use it to create the slots.
                // Because the parkingLotId is either from the existing data or from the selected parking lot.

                DatabaseReference parkingSlotsRef = reference.child(parkingLotId);
                String adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                parkingSlotsRef.removeValue();  // Clearing previous slots if any

                for (String slotName : parkingSlots) {
                    ParkingSlot slot = new ParkingSlot(slotName, "available","No",adminId);
                    parkingSlotsRef.push().setValue(slot);
                }

                Toast.makeText(Act_12_Edit_ParkingSlots.this, "Parking slots updated successfully!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(Act_12_Edit_ParkingSlots.this, Act_5_Bottom_Nav_Bar.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(Act_12_Edit_ParkingSlots.this, "Error updating parking slots", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
