package com.example.spotmate.Activities._5_Profile;//package com.example.spotmateAdmin.Activities._5_Profile;
//
//import androidx.annotation.NonNull;
//import androidx.annotation.Nullable;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.appcompat.widget.AppCompatButton;
//
//import android.app.DatePickerDialog;
//import android.content.Intent;
//import android.graphics.Bitmap;
//import android.net.Uri;
//import android.os.Bundle;
//import android.provider.MediaStore;
//import android.widget.ArrayAdapter;
//import android.widget.Toast;
//
////import com.example.spotmate.R;
////import com.example.spotmate.databinding.ActivityEditprofileBinding;
////import com.example.spotmate.models.User;
//import com.google.firebase.auth.FirebaseAuth;
//import com.google.firebase.database.DataSnapshot;
//import com.google.firebase.database.DatabaseError;
//import com.google.firebase.database.DatabaseReference;
//import com.google.firebase.database.FirebaseDatabase;
//import com.google.firebase.database.ValueEventListener;
//import com.google.firebase.storage.FirebaseStorage;
//import com.google.firebase.storage.StorageReference;
//import com.squareup.picasso.Callback;
//import com.squareup.picasso.NetworkPolicy;
//import com.squareup.picasso.Picasso;
//
//import java.io.IOException;
//import java.util.Calendar;
//
//public class Act___Edit_Profile extends AppCompatActivity {
//
////    ActivityEditprofileBinding binding;
//
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//        // Initialize the binding instance and set the content view
////        binding = ActivityEditprofileBinding.inflate(getLayoutInflater());
////        setContentView(binding.getRoot());
//
//
//        // Initialize Spinner here (outside the dateOfBirthEditText click listener)
//        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.genders, android.R.layout.simple_spinner_item);
//        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
//        binding.genderSpinner.setAdapter(adapter);
//
//        // Set onClickListener on back button
//        binding.backButton.setOnClickListener(view -> finish());
//
//        binding.dateOfBirth.setOnClickListener(view -> {
//            Calendar c = Calendar.getInstance();
//            int year = c.get(Calendar.YEAR);
//            int month = c.get(Calendar.MONTH);
//            int day = c.get(Calendar.DAY_OF_MONTH);
//            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, selectedYear, selectedMonth, selectedDay) -> {
//                String selectedDate = selectedDay + "-" + (selectedMonth + 1) + "-" + selectedYear;
//                binding.dateOfBirth.setText(selectedDate);
//            }, year, month, day);
//            datePickerDialog.show();
//        });
//
//        binding.editProfileButton.setOnClickListener(view -> {
//            Intent getIntent = new Intent(Intent.ACTION_GET_CONTENT);
//            getIntent.setType("image/*");
//            Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
//            pickIntent.setType("image/*");
//            Intent chooserIntent = Intent.createChooser(getIntent, "Select Image");
//            chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{pickIntent});
//            startActivityForResult(chooserIntent, 1);
//        });
//
//        // Fetch the user details from Firebase and set them to the corresponding fields
//        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("users").child(FirebaseAuth.getInstance().getCurrentUser().getUid());
//
//        databaseReference.addValueEventListener(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
//                if (dataSnapshot.exists()) {
//                    User user = dataSnapshot.getValue(User.class);
//                    if (user != null) {
//                        binding.firstName.setText(user.getFirstName());
//                        binding.lastName.setText(user.getLastName());
//                        binding.cnic.setText(user.getCnic());
//                        binding.dateOfBirth.setText(user.getDateOfBirth());
//                        binding.email.setText(user.getEmail());
//                        binding.phoneNumber.setText(user.getPhone());
//                        String gender = user.getGender();
//                        if (gender != null) {
//                            int spinnerPosition = adapter.getPosition(gender);
//                            binding.genderSpinner.setSelection(spinnerPosition);
//                        }
//                        String profileImageUrl = user.getProfileImage();
//                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
//                            Picasso.get()
//                                    .load(profileImageUrl)
//
//                                    .networkPolicy(NetworkPolicy.OFFLINE) // Try to load the image from the cache
//                                    .into(binding.profileImage, new Callback() {
//                                        @Override
//                                        public void onSuccess() {
//                                            // Image was loaded from cache
//                                        }
//
//                                        @Override
//                                        public void onError(Exception e) {
//                                            // Try again online, if cache loading failed
//                                            Picasso.get()
//                                                    .load(profileImageUrl)
//                                                    .into(binding.profileImage);
//                                        }
//                                    });
//
//                        }
//                    } else {
//                        Toast.makeText(Act___Edit_Profile.this, "Failed to retrieve user data", Toast.LENGTH_SHORT).show();
//                    }
//                } else {
//                    Toast.makeText(Act___Edit_Profile.this, "User does not exist", Toast.LENGTH_SHORT).show();
//                }
//            }
//            @Override
//            public void onCancelled(@NonNull DatabaseError databaseError) {
//                Toast.makeText(Act___Edit_Profile.this, "Failed to retrieve user data: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//
//        binding.updateButton.setOnClickListener(view -> {
//            databaseReference.child("firstName").setValue(binding.firstName.getText().toString());
//            databaseReference.child("lastName").setValue(binding.lastName.getText().toString());
//            databaseReference.child("cnic").setValue(binding.cnic.getText().toString());
//            databaseReference.child("dateOfBirth").setValue( binding.dateOfBirth.getText().toString());
//            databaseReference.child("email").setValue(binding.email.getText().toString());
//            databaseReference.child("phoneNumber").setValue(binding.phoneNumber.getText().toString());
//            databaseReference.child("gender").setValue(binding.genderSpinner.getSelectedItem().toString());
//
//            Toast.makeText(Act___Edit_Profile.this, "Information Updated Successfully", Toast.LENGTH_SHORT).show();
//            finish();
//        });
//
//    }
//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
//            Uri uri = data.getData();
//            try {
//                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
//                binding.profileImage.setImageBitmap(bitmap);
//                // Upload the new profile image to Firebase storage
//                StorageReference storageReference = FirebaseStorage.getInstance().getReference("profileImages").child(FirebaseAuth.getInstance().getCurrentUser().getUid());
//                storageReference.putFile(uri).addOnSuccessListener(taskSnapshot -> {
//                    // Get the download URL of the uploaded image
//                    storageReference.getDownloadUrl().addOnSuccessListener(uri1 -> {
//                        // Update the profile image URL in the Firebase database
//                        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("Users").child(FirebaseAuth.getInstance().getCurrentUser().getUid());
//                        databaseReference.child("profileImageUrl").setValue(uri1.toString());
//                    });
//                }).addOnFailureListener(e -> {
//                    Toast.makeText(Act___Edit_Profile.this, "Failed to upload profile image: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//                });
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
//    }
//}