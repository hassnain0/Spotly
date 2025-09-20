package com.example.spotmate.Activities._2_Home;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.os.Bundle;
import android.view.MenuItem;


import com.example.spotmate.Activities.Report.ReportFragment;
import com.example.spotmate.Activities._4_Booking._3_Saved.Act_26_Saved_Fragment;
import com.example.spotmate.Activities._4_Booking.Act_28_Booking_Fragment;
import com.example.spotmate.Activities._5_Profile.Act__Profile_Fragment;
import com.example.spotmate.R;
import com.example.spotmate.utils.BookingUtils;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class Act_11_Bottom_Navbar extends FragmentActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_11_bottom_navbar);
        BookingUtils.checkAndUpdateBookingStatus();

        getSupportFragmentManager().beginTransaction().replace(R.id.content_fragment, new Act_12_Home_Maps()).commit();
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setLabelVisibilityMode(NavigationBarView.LABEL_VISIBILITY_LABELED);
        bottomNav.setOnItemSelectedListener(navListener);
    }
    private BottomNavigationView.OnNavigationItemSelectedListener navListener =
            new BottomNavigationView.OnNavigationItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    Fragment selectedFragment = null;
                    FragmentTransaction transaction ;

                    switch (item.getItemId()) {
                        case R.id.navigation_home:
                            loadFragment(new Act_12_Home_Maps());
                            break;
                        case R.id.navigation_saved:
                            loadFragment(new Act_26_Saved_Fragment());
                            break;
                        case R.id.nav_report:
                            loadFragment(new ReportFragment());
                            break;
                        case R.id.navigation_booking:
                            loadFragment(new Act_28_Booking_Fragment());
                            break;
                        case R.id.navigation_profile:
                            loadFragment(new Act__Profile_Fragment());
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


    private void loadFragment(Fragment fragment) {
        // Clear the back stack
        getSupportFragmentManager().popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.content_fragment, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    protected void onResume() {
        super.onResume();
        BookingUtils.checkAndUpdateBookingStatus();
    }

}