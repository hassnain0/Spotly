package com.example.spotmate.Activities._1OnBoarding;
import android.content.Intent;
        import android.os.Bundle;
        import android.os.Handler;
import android.util.Log;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.spotmate.Activities._2_Home.Act_11_Bottom_Navbar;
import com.example.spotmate.R;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

public class Act_1_Splash extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;
    List<String> imageUrls = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance("https://spotmate-d3528-default-rtdb.firebaseio.com/").getReference();
        fetchAndPreloadImages();

        // Set Window to full screen
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity1_splash);
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Check if user is signed in (non-null) and update UI accordingly.
                final FirebaseUser currentUser = mAuth.getCurrentUser();
                if (currentUser != null && currentUser.isEmailVerified()) {
                    mDatabase.child("users").child(currentUser.getUid()).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                            String firstName = dataSnapshot.child("firstName").getValue(String.class);
                            Toast.makeText(Act_1_Splash.this, "Welcome Back " + firstName, Toast.LENGTH_SHORT).show();

                            // Check and update booking status here
                            BookingUtils.checkAndUpdateBookingStatus();

                            Intent intent = new Intent(Act_1_Splash.this, Act_11_Bottom_Navbar.class);
                            startActivity(intent);
                            finish();
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError databaseError) {

                        }
                    });
                }
                else {
                    Intent intent = new Intent(Act_1_Splash.this, Act_2_MainActivity.class);
                    startActivity(intent);
                    finish();
                }
            }


        }, 4000);

    }
    @Override
    protected void onResume() {
        super.onResume();
        BookingUtils.checkAndUpdateBookingStatus();
    }



    private void fetchAndPreloadImages() {
        // Fetch images from ParkingLots
        mDatabase.child("ParkingLots").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot parkingLot : dataSnapshot.getChildren()) {
                    String imageUrl = parkingLot.child("imageUrl").getValue(String.class);
                    if (imageUrl != null) {
                        imageUrls.add(imageUrl);
                    }
                }
//                preloadImages();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FirebaseError", "Error fetching ParkingLots images");
            }
        });

        // Fetch images from users
        mDatabase.child("users").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot user : dataSnapshot.getChildren()) {
                    String imageUrl = user.child("profileImage").getValue(String.class);
                    if (imageUrl != null) {
                        imageUrls.add(imageUrl);
                    }
                }
                preloadImages();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FirebaseError", "Error fetching user images");
            }
        });
    }
    private void preloadImages() {
        for (String url : imageUrls) {
//            // Using Glide
//            Glide.with(Act_1_Splash.this).load(url).downloadOnly(Target.SIZE_ORIGINAL, Target.SIZE_ORIGINAL);

            // Or using Picasso
            Picasso.get().
                    load(url).fetch();
        }
    }


}