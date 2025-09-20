package com.example.spotmate.Activities._4_Booking;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spotmate.RecyclerViews.CompletedBooking.CompletedBookingAdapter;
import com.example.spotmate.RecyclerViews.CompletedBooking.CompletedBookingManager;
import com.example.spotmate.databinding.FragmentCompletedBinding;
import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Act_30_CompletedFragment extends Fragment {

    private FragmentCompletedBinding binding;
    private final List<CompletedBooking> bookings = new ArrayList<>();
    private final HashMap<String, ParkingLot> parkingLotDetails = new HashMap<>();
    private CompletedBookingManager bookingManager;

    private static final String TAG = "Act_30_CompletedFragment";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = FragmentCompletedBinding.inflate(inflater, container, false);

            if (getContext() != null) {
                binding.completedRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
                CompletedBookingAdapter adapter = new CompletedBookingAdapter(bookings, parkingLotDetails);
                binding.completedRecyclerView.setAdapter(adapter);
            }

            bookingManager = CompletedBookingManager.getInstance();

            return binding.getRoot();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage(), e);
            return new View(requireContext()); // fallback to avoid crash
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // avoid memory leaks
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            refreshData();
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage(), e);
        }
    }

    private void refreshData() {
        if (binding == null) return;

        try {
            bookings.clear();
            parkingLotDetails.clear();

            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Log.e(TAG, "User not authenticated.");
                return;
            }

            String userId = currentUser.getUid();

            bookingManager.fetchCompletedBookings(userId, new CompletedBookingManager.BookingDataChangeListener() {
                @Override
                public void onSingleBookingDataFetched(CompletedBooking newBooking, ParkingLot parkingLot) {
                    if (binding == null) return;

                    try {
                        bookings.add(newBooking);
                        parkingLotDetails.put(newBooking.getParkingLotId(), parkingLot);

                        if (binding.completedRecyclerView.getAdapter() != null) {
                            binding.completedRecyclerView.getAdapter().notifyDataSetChanged();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error updating RecyclerView: " + e.getMessage(), e);
                    }
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error in refreshData: " + e.getMessage(), e);
        }
    }
}
