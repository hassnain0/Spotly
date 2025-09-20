package com.example.spotmateAdmin;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import android.os.Bundle;
import android.view.MenuItem;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class Act_5_Bottom_Nav_Bar extends FragmentActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity5_bottom_nav_home);
        getSupportFragmentManager().beginTransaction().replace(R.id.content_fragment, new Act_6_Home_Maps_Bottom_Sheet()).commit();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);
        bottomNav.setOnItemSelectedListener(navListener);
    }
    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    Fragment selectedFragment = null;

                    switch (item.getItemId()) {
                        case R.id.navigation_home:
                            selectedFragment = new Act_6_Home_Maps_Bottom_Sheet();
                            break;

                        case R.id.navigation_report:
                            selectedFragment = new Act_14_Report();
                            break;
                        case R.id.navigation_status:
                            selectedFragment = new Act_13_Status();
                            break;
//                        case R.id.navigation_booking:
////                            selectedFragment = new Act_14_Booking_Fragment();
//                            break;
                        case R.id.navigation_profile:
                            selectedFragment = new Act_15_Profile_Fragment();
                            break;
                    }

                    if (selectedFragment != null) {
                        getSupportFragmentManager().beginTransaction()
                                .replace(R.id.content_fragment, selectedFragment)
                                .commit();
                    }
                    return true;
                }
            };


}


