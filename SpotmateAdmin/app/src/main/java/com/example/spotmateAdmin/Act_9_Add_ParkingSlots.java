package com.example.spotmateAdmin;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmateAdmin.Adapters.ParkingSlotAdapter;
import com.example.spotmateAdmin.models.ParkingSlot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class Act_9_Add_ParkingSlots extends AppCompatActivity {

    private EditText editTextNumberOfSlots,primaryEditText;
    private RecyclerView recyclerViewParkingSlots;
    private AppCompatButton buttonContinue;


    private ParkingSlotAdapter adapter;
    private List<String> parkingSlots = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity9_add_parking_slots);

        editTextNumberOfSlots = findViewById(R.id.editTextNumberOfSlots);
        buttonContinue = findViewById(R.id.buttonContinue);
        recyclerViewParkingSlots=findViewById(R.id.recyclerViewParkingSlots);
        recyclerViewParkingSlots.setVisibility(View.GONE);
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

            saveParkingSlotsToFirebase();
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

        char lastChar = currentValue.charAt(currentValue.length() - 1);
        String prefix = currentValue.substring(0, currentValue.length() - 1);

        if (lastChar == 'Z') {
            return prefix + "A";
        } else if (lastChar == '9') {
            String nextPrefix = getNextValue(prefix);
            return nextPrefix + "0";
        } else {
            return prefix + (char)(lastChar + 1);
        }
    }

    private void saveParkingSlotsToFirebase() {
        String parkingLotId = getIntent().getStringExtra("PARKING_LOT_ID");
        String adminId = FirebaseAuth.getInstance().getCurrentUser().getUid(); // logged-in admin UID
        DatabaseReference reference = FirebaseDatabase.getInstance()
                .getReference("ParkingSlots")
                .child(parkingLotId);

        for (String slotName : parkingSlots) {
            ParkingSlot slot = new ParkingSlot(slotName, "available", "no", adminId);
            reference.push().setValue(slot);
        }

        Toast.makeText(this, "Parking slots added successfully!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, Act_5_Bottom_Nav_Bar.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
        finish();
    }
}