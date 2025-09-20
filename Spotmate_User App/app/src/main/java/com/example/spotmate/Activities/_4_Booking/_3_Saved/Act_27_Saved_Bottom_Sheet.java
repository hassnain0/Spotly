package com.example.spotmate.Activities._4_Booking._3_Saved;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.example.spotmate.R;

public class Act_27_Saved_Bottom_Sheet extends AppCompatActivity {

    private static final String TAG = "SavedBottomSheetActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_27_saved_bottom_sheet);
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: ", e);
            Toast.makeText(this, "Something went wrong loading the screen", Toast.LENGTH_SHORT).show();
            finish(); // Optional: close the activity if critical error
        }
    }
}
