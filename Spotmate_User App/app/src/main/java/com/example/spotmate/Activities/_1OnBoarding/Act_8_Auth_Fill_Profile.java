package com.example.spotmate.Activities._1OnBoarding;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity8AuthFillProfileBinding;
import com.example.spotmate.models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;


import java.io.IOException;
import java.util.Calendar;

public class Act_8_Auth_Fill_Profile extends AppCompatActivity {
    private Activity8AuthFillProfileBinding binding;
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    private Uri imageUri;
    ProgressDialog dialog;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity8AuthFillProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Set the email from the intent extras


    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
    private void init() {
        binding.email.setText(getIntent().getStringExtra("email"));
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.genders, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.genderSpinner.setAdapter(adapter);
        dialog = new ProgressDialog(Act_8_Auth_Fill_Profile.this);
        dialog.setMessage("Please wait");
        dialog.setCancelable(false);
        clickListeners();
    }
    private void clickListeners() {
        // Set onClickListener on back button
        binding.ivBackIcon.setOnClickListener(view -> {
            onBackPressed();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        binding.dateOfBirth.setOnClickListener(view -> {
            Calendar c = Calendar.getInstance();
            int year = c.get(Calendar.YEAR);
            int month = c.get(Calendar.MONTH);
            int day = c.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, selectedYear, selectedMonth, selectedDay) -> {
                String selectedDate = selectedDay + "-" + (selectedMonth + 1) + "-" + selectedYear;
                binding.dateOfBirth.setText(selectedDate);
            }, year, month, day);
            datePickerDialog.show();

        });

        binding.profileImage.setOnClickListener(view -> {
            Intent getIntent = new Intent(Intent.ACTION_GET_CONTENT);
            getIntent.setType("image/*");

            Intent pickIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            pickIntent.setType("image/*");

            Intent chooserIntent = Intent.createChooser(getIntent, "Select Image");
            chooserIntent.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{pickIntent});

            startActivityForResult(chooserIntent, 1);
        });

        binding.continueButton.setOnClickListener(view -> {
            dialog.show();

            String firstName = binding.firstName.getText().toString().trim();
            String lastName = binding.lastName.getText().toString().trim();
            String cnic = binding.cnic.getText().toString().trim();
            String email = binding.email.getText().toString().trim();
            String phone = binding.phoneNumber.getText().toString().trim();
            String gender = binding.genderSpinner.getSelectedItem().toString();
            String dateOfBirth = binding.dateOfBirth.getText().toString().trim();

            if (firstName.isEmpty() || lastName.isEmpty() || cnic.isEmpty() || email.isEmpty() || phone.isEmpty() || dateOfBirth.isEmpty()) {
                Toast.makeText(Act_8_Auth_Fill_Profile.this, "All fields are required", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            } else {
                Toast.makeText(Act_8_Auth_Fill_Profile.this, "Please Wait...We are Authenticating Your Data",
                        Toast.LENGTH_SHORT).show();
                createUser(email, firstName, lastName, cnic, phone, dateOfBirth, gender);
            }
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData(); // Assign the selected image URI to imageUri
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                binding.profileImage.setImageBitmap(bitmap);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    private void createUser(final String email, final String firstName, final String lastName, final String cnic, final String phone, final String dateOfBirth, final String gender) {
        mAuth.createUserWithEmailAndPassword(email, getIntent().getStringExtra("password"))
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                String userId = user.getUid();
                                User newUser = new User(firstName, lastName, cnic, email, phone, dateOfBirth, gender);
                                mDatabase.child("users").child(userId).setValue(newUser);
                                if(!(imageUri==null)) {
                                    uploadProfileImage(userId);
                                }
                                else {
                                    sendEmailVerification();
                                }
                            }
                        } else {
                            dialog.dismiss();
                            Toast.makeText(Act_8_Auth_Fill_Profile.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
    private void uploadProfileImage(final String userId) {
        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
        final StorageReference profileImageRef = storageRef.child("profileImages").child(userId + ".jpg");

        profileImageRef.putFile(imageUri).addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
            @Override
            public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                profileImageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                    @Override
                    public void onSuccess(Uri uri) {
                        String imageUrl = uri.toString();
                        mDatabase.child("users").child(userId).child("profileImage").setValue(imageUrl);
                        sendEmailVerification();
                    }
                });
            }
        });
    }
    private void sendEmailVerification() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            user.sendEmailVerification()
                    .addOnCompleteListener(this, new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(Act_8_Auth_Fill_Profile.this,
                                        "Verification email sent to " + user.getEmail(),
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();

                                startActivity(new Intent(Act_8_Auth_Fill_Profile.this, Act_9_Auth_Login3.class));
                                // Finish the current activity
                                finish();
                            } else {
                                Toast.makeText(Act_8_Auth_Fill_Profile.this,
                                        "Failed to send verification email.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

}