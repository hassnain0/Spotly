package com.example.spotmateAdmin;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class Act_2_Auth_Choose extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity2_auth_choose);
        // Get references to the buttons
        ImageView backButton = findViewById(R.id.backButton);
        Button login_fb= findViewById(R.id.facebookButton);
        Button login_gmail= findViewById(R.id.googleButton);
        Button login_apple= findViewById(R.id.appleButton);
        Button signInButton= findViewById(R.id.signInButton);
        TextView signupButton= findViewById(R.id.signupButton);

        // Set onClickListener on back button
        backButton.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });

        // Set the onClick listener for the Next button
        login_fb.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_2_Auth_Choose.this, "Login with Facebook API Not Given", Toast.LENGTH_SHORT).show();
            }
        });
        // Set the onClick listener for the Next button
        login_gmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_2_Auth_Choose.this, "Login with Gmail API Not Given", Toast.LENGTH_SHORT).show();

            }
        });
        // Set the onClick listener for the Next button
        login_apple.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_2_Auth_Choose.this, "Login with Apple API Not Given", Toast.LENGTH_SHORT).show();

            }
        });

        // Set the onClick listener for the Next button
        signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_2_Auth_Choose.this, Act_3_Auth_Signup2.class);
                startActivity(intent);
            }
        });

        // Set the onClick listener for the Next button
        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_2_Auth_Choose.this, Act_4_Auth_Login3.class);
                startActivity(intent);
            }
        });



    }

}