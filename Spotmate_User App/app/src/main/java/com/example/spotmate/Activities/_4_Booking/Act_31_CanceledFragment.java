package com.example.spotmate.Activities._4_Booking;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.spotmate.RecyclerViews.CancelledBooking.CancelledBookingAdapter;
import com.example.spotmate.RecyclerViews.CancelledBooking.CancelledBookingManager;
import com.example.spotmate.databinding.FragmentCanceledBinding;
import com.example.spotmate.models.CancelledBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Act_31_CanceledFragment extends Fragment {

    private FragmentCanceledBinding binding;
    private final List<CancelledBooking> bookings = new ArrayList<>();
    private final HashMap<String, ParkingLot> parkingLotDetails = new HashMap<>();
    private CancelledBookingManager bookingManager;

    private static final String TAG = "Act_31_CanceledFragment";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            binding = FragmentCanceledBinding.inflate(inflater, container, false);

            if (getContext() != null) {
                binding.canceledRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
                CancelledBookingAdapter adapter = new CancelledBookingAdapter(bookings, parkingLotDetails);
                binding.canceledRecyclerView.setAdapter(adapter);
            }

            bookingManager = CancelledBookingManager.getInstance();

            return binding.getRoot();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage(), e);
            return new View(requireContext()); // fallback view
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // to avoid memory leaks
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
                Log.e(TAG, "User not authenticated");
                return;
            }

            String userId = currentUser.getUid();

            bookingManager.fetchCancelledBookings(userId, new CancelledBookingManager.BookingDataChangeListener() {
                @Override
                public void onSingleBookingDataFetched(CancelledBooking newBooking, ParkingLot parkingLot) {
                    if (binding == null) return;

                    try {
                        bookings.add(newBooking);
                        parkingLotDetails.put(newBooking.getParkingLotId(), parkingLot);

                        if (binding.canceledRecyclerView.getAdapter() != null) {
                            binding.canceledRecyclerView.getAdapter().notifyDataSetChanged();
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
