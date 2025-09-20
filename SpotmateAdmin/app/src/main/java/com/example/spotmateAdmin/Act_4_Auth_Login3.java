package com.example.spotmateAdmin;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Act_4_Auth_Login3 extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity4_auth_login);

        // Get references to the buttons
        AppCompatButton signInButton = findViewById(R.id.signinButton);
        TextView signUpTextView = findViewById(R.id.signupTextView);
        ImageView backButton = findViewById(R.id.backButton);
        ImageView login_fb= findViewById(R.id.facebookButton);
        ImageView login_gmail= findViewById(R.id.gmailButton);
        ImageView login_apple= findViewById(R.id.appleButton);


        mAuth = FirebaseAuth.getInstance();

        EditText emailField = findViewById(R.id.email);
        EditText passwordField = findViewById(R.id.password);

        // Set onClickListener on back button
        backButton.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });

        // Set the onClick listener for the Next button
        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = emailField.getText().toString();
                String password = passwordField.getText().toString();
                loginUser(email, password);
            }
        });


        // Set the onClick listener for the Next button
        signUpTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_4_Auth_Login3.this, Act_3_Auth_Signup2.class);
                startActivity(intent);
            }
        });


        // Set the onClick listener for the Next button
        login_fb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_4_Auth_Login3.this, "Login with Facebook API Not Given", Toast.LENGTH_SHORT).show();
            }
        });
        // Set the onClick listener for the Next button
        login_gmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_4_Auth_Login3.this, "Login with Gmail API Not Given", Toast.LENGTH_SHORT).show();

            }
        });
        // Set the onClick listener for the Next button
        login_apple.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_4_Auth_Login3.this, "Login with Apple API Not Given", Toast.LENGTH_SHORT).show();

            }
        });

    }
    private void loginUser(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(Act_4_Auth_Login3.this, "Please enter email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(Act_4_Auth_Login3.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(Act_4_Auth_Login3.this, "Please enter password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign in success
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user.isEmailVerified()) {
                                Intent intent = new Intent(Act_4_Auth_Login3.this, Act_5_Bottom_Nav_Bar.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(Act_4_Auth_Login3.this, "Please verify your email address", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            // If sign in fails, display a message to the user.
                            Toast.makeText(Act_4_Auth_Login3.this, "Authentication Failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

}