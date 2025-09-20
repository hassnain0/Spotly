package com.example.spotmateAdmin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.spotmateAdmin.databinding.Activity10EditParkingLotBinding;
import com.example.spotmateAdmin.models.ParkingLot;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.Map;

public class Act_10_EditParkingLot extends AppCompatActivity {
    private String parkingLotId;
    private Activity10EditParkingLotBinding binding;
    private DatabaseReference parkingLotRef;
    private Uri selectedImageUri = null;

    private static final int SELECT_IMAGE_REQUEST_CODE = 1001;
    private ImageButton imageButton;

    ProgressDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity10EditParkingLotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        imageButton=findViewById(R.id.backButton);
        dialog = new ProgressDialog(this);
        dialog.setMessage("Please wait");
        dialog.setCancelable(false);

        parkingLotId = getIntent().getStringExtra("PARKING_LOT_ID");
        parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);

        fetchParkingLotDetails();


        imageButton.setOnClickListener(view->finish());
        binding.continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.show();

                updateImageAndDetails();            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == SELECT_IMAGE_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.getData();

        }
    }

    private void fetchParkingLotDetails() {
        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                if (parkingLot != null) {
                    binding.ParkingSpaceName.setText(parkingLot.getName());
                    binding.address.setText(parkingLot.getAddress());
                    binding.perHourRate.setText(parkingLot.getPerHourRate());
                    binding.description.setText(parkingLot.getDescription());

                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(Act_10_EditParkingLot.this, "Error fetching details", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void updateImageAndDetails() {
        if (selectedImageUri != null) {  // Assuming the user has selected a new image


            StorageReference storageReference = FirebaseStorage.getInstance().getReference("ParkingLotImages/" + parkingLotId);
            storageReference.putFile(selectedImageUri).addOnSuccessListener(taskSnapshot -> {
                taskSnapshot.getStorage().getDownloadUrl().addOnSuccessListener(uri -> {
                    String newImageUrl = uri.toString();
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("imageUrl", newImageUrl);
                    parkingLotRef.updateChildren(updates);

                    updateParkingLotDetails(); // This is your original method to update other details
                });
            }).addOnFailureListener(e -> {
                dialog.dismiss();
                Toast.makeText(Act_10_EditParkingLot.this, "Failed to upload image", Toast.LENGTH_SHORT).show();
            });
        } else {
            updateParkingLotDetails(); // If no new image is selected, update only the details
        }
    }

    private void updateParkingLotDetails() {
        Map<String, Object> updates = new HashMap<>();

        String updatedName = binding.ParkingSpaceName.getText().toString();
        if (updatedName != null && !updatedName.isEmpty()) {
            updates.put("name", updatedName);
        }

        String updatedAddress = binding.address.getText().toString();
        if (updatedAddress != null && !updatedAddress.isEmpty()) {
            updates.put("address", updatedAddress);
        }

        String updatedRate = binding.perHourRate.getText().toString();
        if (updatedRate != null && !updatedRate.isEmpty()) {
            updates.put("perHourRate", updatedRate);
        }

        String updatedDescription = binding.description.getText().toString();
        if (updatedDescription != null && !updatedDescription.isEmpty()) {
            updates.put("description", updatedDescription);
        }



        Log.d("UpdateParkingLot", "Updating name: " + updatedName);
        Log.d("UpdateParking", "Updating name: " + updates);

        parkingLotRef.updateChildren(updates).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
                dialog.dismiss();
                Toast.makeText(Act_10_EditParkingLot.this, "Parking Lot Updated Successfully", Toast.LENGTH_SHORT).show();

//                Intent intent = new Intent(Act_10_EditParkingLot.this, Act_12_Edit_ParkingSlots.class);
//                intent.putExtra("PARKING_LOT_ID", parkingLotId); // Replace 'yourParkingLotId' with the appropriate ID you want to pass
//                startActivity(intent);
//
//                finish(); // optional, if you want to remove this activity from the back stack
                showUpdateSlotsDialog(); // New code to show the dialog

            }


    }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                dialog.dismiss();
                Toast.makeText(Act_10_EditParkingLot.this, "Error updating parking lot", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUpdateSlotsDialog() {
        new AlertDialog.Builder(Act_10_EditParkingLot.this)
                .setTitle("Update Parking Slots")
                .setMessage("Do you want to update the parking slots too?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public
                    void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(Act_10_EditParkingLot.this, Act_12_Edit_ParkingSlots.class);
                        intent.putExtra("PARKING_LOT_ID", parkingLotId);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        // Return to Act_5
                        Intent intent = new Intent(Act_10_EditParkingLot.this, Act_5_Bottom_Nav_Bar.class);
                        startActivity(intent);
                        finish();
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

}