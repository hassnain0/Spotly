package com.example.spotmateAdmin;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.spotmateAdmin.databinding.Activity8AddParkingDetailsBinding;
import com.example.spotmateAdmin.models.ParkingLot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

public class Act_8_Add_ParkingLot extends AppCompatActivity {

    private Activity8AddParkingDetailsBinding binding;
    private static final int SELECT_IMAGE_REQUEST_CODE = 1001;
    private Uri selectedImageUri = null;
    ProgressDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding=Activity8AddParkingDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();
        findViewById(R.id.backButton).setOnClickListener(new View.OnClickListener() {
        @Override
        public void onClick(View v)
        {
            onBackPressed();
        }
        });
    }
    @Override
    public void onBackPressed()
    {
finish();
    }
    private void init() {
        dialog=new ProgressDialog(Act_8_Add_ParkingLot.this);
        dialog.setMessage("Please wait");
        dialog.setCancelable(false);

        clickListeners();
    }
    private void clickListeners()
    {
        // Set onClickListener on back button
        binding.backButton.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });

        binding.continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.show();

                if (!validateDetails()) {
                    dialog.dismiss();
                    return;
                }

                Toast.makeText(Act_8_Add_ParkingLot.this, "Please Wait while we authenticate your details.", Toast.LENGTH_SHORT).show();

                // Generate a unique ID for the parking lot
                String parkingLotId = FirebaseDatabase.getInstance().getReference("ParkingLots").push().getKey();

                if (selectedImageUri != null) {
                    StorageReference storageRef = FirebaseStorage.getInstance().getReference("ParkingLotImages/" + parkingLotId + ".jpg");
                    storageRef.putFile(selectedImageUri).addOnSuccessListener(taskSnapshot -> {
                        storageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            saveParkingLotDetailsToFirebase(uri.toString(), parkingLotId);
                        }).addOnFailureListener(e -> {
                            dialog.dismiss();
                            Toast.makeText(Act_8_Add_ParkingLot.this, "Failed to get image URL.", Toast.LENGTH_SHORT).show();
                        });
                    }).addOnFailureListener(e -> {
                        dialog.dismiss();
                        Toast.makeText(Act_8_Add_ParkingLot.this, "Image upload failed.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    saveParkingLotDetailsToFirebase("", parkingLotId); // Proceed without image
                }
            }
        });

    }

    private boolean validateDetails()
    {
        if (binding.ParkingSpaceName.getText().toString().isEmpty()) {
            binding.ParkingSpaceName.setError("Please Enter Parking Lot Name");
            Toast.makeText(Act_8_Add_ParkingLot.this, "Please Enter Parking Lot Name", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.address.getText().toString().isEmpty()) {
            binding.address.setError("Please Enter Address");
            Toast.makeText(Act_8_Add_ParkingLot.this, "Please Enter Address.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.perHourRate.getText().toString().isEmpty()) {
            binding.perHourRate.setError("Please Enter Hourly Rate");
            Toast.makeText(Act_8_Add_ParkingLot.this, "Please Enter Hourly Rate.", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.description.getText().toString().isEmpty()) {
            binding.description.setError("Please Enter Description of this Parking Lot");
            Toast.makeText(Act_8_Add_ParkingLot.this, "Please Enter Description of this Parking Lot.", Toast.LENGTH_SHORT).show();
            return false;
        }
        String phone = binding.phoneNumber.getText().toString().trim();

        if (phone.isEmpty()) {
            binding.phoneNumber.setError("Please enter phone number.");
            Toast.makeText(this, "Please enter phone number.", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!phone.matches("^\\+?[0-9]{10,15}$")) {
            binding.phoneNumber.setError("Invalid phone number.");
            Toast.makeText(this, "Please enter a valid phone number (with or without country code).", Toast.LENGTH_SHORT).show();
            return false;
        }


        return true;
    }


    private void saveParkingLotDetailsToFirebase(String imageUrl,String parkingLotId) {
        String ParkingName = binding.ParkingSpaceName.getText().toString();
        String Address = binding.address.getText().toString();
        String Rate = binding.perHourRate.getText().toString();
        String Description = binding.description.getText().toString();
        String Phone = binding.phoneNumber.getText().toString();
        String adminUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        double latitude = getIntent().getDoubleExtra("LATITUDE", 0);
        double longitude = getIntent().getDoubleExtra("LONGITUDE", 0);

        ParkingLot newParkingLot = new ParkingLot(ParkingName, Address,Phone, Rate, Description, imageUrl, adminUid,latitude,longitude);
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("ParkingLots");
        databaseReference.child(parkingLotId).setValue(newParkingLot);

        Toast.makeText(Act_8_Add_ParkingLot.this, "Parking Lot Added Successfully", Toast.LENGTH_SHORT).show();
        setResult(Activity.RESULT_OK);

        Intent intent = new Intent(Act_8_Add_ParkingLot.this, Act_9_Add_ParkingSlots.class);
        intent.putExtra("PARKING_LOT_ID", parkingLotId);
        dialog.dismiss();
        startActivity(intent);


    }
}