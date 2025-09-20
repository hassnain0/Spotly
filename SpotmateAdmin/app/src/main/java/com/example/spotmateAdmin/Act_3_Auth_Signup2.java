package com.example.spotmateAdmin;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.spotmateAdmin.models.Admin;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.regex.Pattern;

public class Act_3_Auth_Signup2 extends AppCompatActivity {


    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity3_auth_signup);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();


        // Get references to the buttons
        TextView signinTextView = findViewById(R.id.signinTextView);
        AppCompatButton signupButton = findViewById(R.id.signupButton);
        ImageView backButton = findViewById(R.id.backButton);

        EditText fullnameEditText = findViewById(R.id.fullnameEditText);
        EditText cnicEditText = findViewById(R.id.cnic);
        EditText emailEditText = findViewById(R.id.email);
        EditText passwordEditText = findViewById(R.id.password);
        EditText confirmPasswordEditText = findViewById(R.id.repeatPassword);



        // Set onClickListener on back button
        backButton.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });

        // Set the onClick listener for the Next button
        signinTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_3_Auth_Signup2.this, Act_4_Auth_Login3.class);
                startActivity(intent);
            }
        });

        // Set the onClick listener for the Next button
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailEditText.getText().toString().trim();
                String password = passwordEditText.getText().toString().trim();
                String confirmPassword = confirmPasswordEditText.getText().toString().trim();
                String cnic_et = cnicEditText.getText().toString().trim();
                String fullname = fullnameEditText.getText().toString().trim();

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(Act_3_Auth_Signup2.this, "Please Enter a Valid Email", Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirmPassword)) {
                    Toast.makeText(Act_3_Auth_Signup2.this, "Passwords Do Not Match", Toast.LENGTH_SHORT).show();
                } else if (!Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=]).{8,}$").matcher(password).matches()) {
                    Toast.makeText(Act_3_Auth_Signup2.this, "Password must be at least 8 characters long, include at least one number, one alphabet, and one special character", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(Act_3_Auth_Signup2.this, "Please Wait...We are Autheticating Your Data",
                            Toast.LENGTH_SHORT).show();
                    mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(Act_3_Auth_Signup2.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        FirebaseUser user = mAuth.getCurrentUser();
                                        if (user != null) {
                                            String userId = user.getUid();
                                            Admin newAdmin = new Admin(fullname,cnic_et, email);
                                            mDatabase.child("Admin").child(userId).setValue(newAdmin);
                                            sendEmailVerification();

                                        }
                                    } else {
                                        Toast.makeText(Act_3_Auth_Signup2.this, "Authentication failed.",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                }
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
                                Toast.makeText(Act_3_Auth_Signup2.this,
                                        "Verification email sent to " + user.getEmail(),
                                        Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(Act_3_Auth_Signup2.this, Act_4_Auth_Login3.class));
                            } else {
                                Toast.makeText(Act_3_Auth_Signup2.this,
                                        "Failed to send verification email.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }


}