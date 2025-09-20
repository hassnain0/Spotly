package com.example.spotmate.Activities._4_Booking;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spotmate.RecyclerViews.CompletedBooking.CompletedBookingManager;
import com.example.spotmate.RecyclerViews.OngoingBooking.OngoingBookingManager;
import com.example.spotmate.RecyclerViews.OngoingBooking.OngoingRecyclerAdapter;
import com.example.spotmate.databinding.FragmentOngoingBinding;
import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.OngoingBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Act_29_OngoingFragment extends Fragment {

    private FragmentOngoingBinding binding;
    private final List<OngoingBooking> bookings = new ArrayList<>();
    private final HashMap<String, ParkingLot> parkingLotDetails = new HashMap<>();
    private OngoingBookingManager bookingManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentOngoingBinding.inflate(inflater, container, false);

        // Initialize RecyclerView
        binding.ongoingRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        OngoingRecyclerAdapter adapter = new OngoingRecyclerAdapter(bookings, parkingLotDetails);
        binding.ongoingRecyclerView.setAdapter(adapter);

        bookingManager = OngoingBookingManager.getInstance();

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;  // To avoid memory leaks
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }
    private void refreshData() {
        if (binding == null) return; // Add this line

        bookings.clear();
        parkingLotDetails.clear();

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        bookingManager.fetchOngoingBookings(userId, new OngoingBookingManager.BookingDataChangeListener() {
            @Override
            public void onSingleBookingDataFetched(OngoingBooking newBooking, ParkingLot parkingLot) {
                if (binding == null) return; // Add this line too

                bookings.add(newBooking);
                parkingLotDetails.put(newBooking.getParkingLotId(), parkingLot);
                binding.ongoingRecyclerView.getAdapter().notifyDataSetChanged();
            }
        });
    }


}