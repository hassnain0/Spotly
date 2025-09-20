package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.models.Vehicle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class Act_16_Add_New_Vehicle extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_16_add_vehicle);
        EditText brandNameEditText = findViewById(R.id.brandName);
        ImageView backButton = findViewById(R.id.iv_backIcon);
        EditText carNameEditText = findViewById(R.id.carName);
        EditText carNumberEditText = findViewById(R.id.carNumber);
        EditText registrationYearEditText = findViewById(R.id.registrationYear);
        Button addButton = findViewById(R.id.addButton);
        // Set onClickListener on back button
        backButton.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });
        addButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String brandName = brandNameEditText.getText().toString();
                String carName = carNameEditText.getText().toString();
                String carNumber = carNumberEditText.getText().toString();
                String registrationYear = registrationYearEditText.getText().toString();

                if (brandName.isEmpty()) {
                    brandNameEditText.setError("Please Enter Brand name");
                    return;
                }

                if (carName.isEmpty()) {
                    carNameEditText.setError("Please Enter Car name");
                    return;
                }

                if (carNumber.isEmpty()) {
                    carNumberEditText.setError("Please Enter Car Number");
                    return;
                }

                if (registrationYear.isEmpty()) {
                    registrationYearEditText.setError("Please Enter Registration Year");
                    return;
                }
                // Add the new vehicle to the Firebase database
                Vehicle newVehicle = new Vehicle(R.drawable.icons8_car_rental_80, carName, carNumber,brandName,registrationYear);
                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Vehicles");
                String vehicleId = databaseReference.push().getKey();
                newVehicle.setUserId(userId);
                databaseReference.child(vehicleId).setValue(newVehicle);

                Toast.makeText(Act_16_Add_New_Vehicle.this, "Vehicle Added Successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    @Override
    protected void onResume() {
        super.onResume();

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            Query query = tempBookingRef.orderByChild("userId").equalTo(userId);
            query.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                        snapshot.getRef().removeValue();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    // Handle possible errors here
                }
            });
        }
    }

}