package com.example.spotmate.Activities.Payments;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

import com.example.spotmate.R;
import com.example.spotmate.jazzcashlib.Constants;
import com.example.spotmate.jazzcashlib.JazzCashResponse;

public class Response extends AppCompatActivity {
    TextView responseText;
    JazzCashResponse jazzCashResponse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_response);
        responseText = findViewById(R.id.responseText);

        if (getIntent() != null) {

            jazzCashResponse = (JazzCashResponse) getIntent().getSerializableExtra(Constants.jazzCashResponse);

            responseText.setText(jazzCashResponse.getPpResponseMessage());
        }


    }
}