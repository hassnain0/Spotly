package com.example.spotmate.Activities._4_Booking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.spotmate.R;
import com.example.spotmate.databinding.CancelParkingBottomSheetBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class Canceled_bottomsheet extends BottomSheetDialogFragment {

    private CancelParkingBottomSheetBinding binding;
    private String bookingId;
    private static final String TAG = "Canceled_bottomsheet";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        try {
            binding = CancelParkingBottomSheetBinding.inflate(inflater, container, false);
            View view = binding.getRoot();

            // Safely retrieve bookingId
            if (getArguments() != null && getArguments().containsKey("bookingId")) {
                bookingId = getArguments().getString("bookingId");
            } else {
                Log.e(TAG, "No bookingId found in arguments");
                Toast.makeText(getContext(), "Booking information missing", Toast.LENGTH_SHORT).show();
                dismiss();
                return view;
            }

            // Handle "Cancel" button click
            binding.cancelButton.setOnClickListener(v -> {
                try {
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error dismissing bottom sheet: " + e.getMessage(), e);
                }
            });

            // Handle "Continue" button click
            binding.continueButton.setOnClickListener(v -> {
                try {
                    if (getContext() != null && bookingId != null && !bookingId.isEmpty()) {
                        Intent intent = new Intent(getContext(), Cancel_Parking.class);
                        intent.putExtra("bookingId", bookingId);
                        startActivity(intent);
                    } else {
                        Toast.makeText(getContext(), "Booking ID is missing", Toast.LENGTH_SHORT).show();
                    }
                    dismiss();
                } catch (Exception e) {
                    Log.e(TAG, "Error starting Cancel_Parking activity: " + e.getMessage(), e);
                    Toast.makeText(getContext(), "Unable to open cancellation screen", Toast.LENGTH_SHORT).show();
                }
            });

            return view;
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage(), e);
            Toast.makeText(getContext(), "Something went wrong", Toast.LENGTH_SHORT).show();
            dismiss();
            return new View(requireContext());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;  // Avoid memory leaks
    }
}
