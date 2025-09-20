package com.example.spotmate.Activities._1OnBoarding;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.example.spotmate.R;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;

public class Act_2_MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity2_main);
        Button proceedBtn = findViewById(R.id.proceedBtn);
        mAuth = FirebaseAuth.getInstance();

        // Set the onClick listener for the Next button
        proceedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_2_MainActivity.this, Act_3_OnBoarding1.class);
                startActivity(intent);
            }
        });



    }
    @Override
    protected void onResume() {
        super.onResume();
        BookingUtils.checkAndUpdateBookingStatus();
    }
}