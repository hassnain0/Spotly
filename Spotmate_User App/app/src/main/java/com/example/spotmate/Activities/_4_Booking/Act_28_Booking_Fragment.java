package com.example.spotmate.Activities._4_Booking;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.appcompat.widget.AppCompatButton;


import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity28BottomNavBookingBinding;

public class Act_28_Booking_Fragment extends Fragment {

    private Activity28BottomNavBookingBinding binding;

    private FragmentManager fragmentManager;

    private Act_29_OngoingFragment ongoingFragment = new Act_29_OngoingFragment();
    private Act_30_CompletedFragment completedFragment = new Act_30_CompletedFragment();
    private Act_31_CanceledFragment canceledFragment = new Act_31_CanceledFragment();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = Activity28BottomNavBookingBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        fragmentManager = getChildFragmentManager();

        binding.btnOngoing.setOnClickListener(v -> switchToOngoing());
        binding.btnCompleted.setOnClickListener(v -> switchToCompleted());
        binding.btnCanceled.setOnClickListener(v -> switchToCanceled());

        // By default, load the ongoing fragment
        fragmentManager.beginTransaction().add(R.id.fragment_container, ongoingFragment).commit();
        setButtonSelected(binding.btnOngoing);

        String showFragment = getActivity().getIntent().getStringExtra("showFragment");
        if ("OngoingFragment".equals(showFragment)) {
            switchToOngoing();
        } else {
            // Load your default fragment or any other logic you want
        }
        return view;
    }

    private void switchToOngoing() {
        fragmentManager.beginTransaction().replace(R.id.fragment_container, ongoingFragment).commit();
        setButtonSelected(binding.btnOngoing);
    }

    private void switchToCompleted() {
        fragmentManager.beginTransaction().replace(R.id.fragment_container, completedFragment).commit();
        setButtonSelected(binding.btnCompleted);
    }

    private void switchToCanceled() {
        fragmentManager.beginTransaction().replace(R.id.fragment_container, canceledFragment).commit();
        setButtonSelected(binding.btnCanceled);
    }

    private void setButtonSelected(AppCompatButton selectedBtn) {
        // Reset all buttons to white background with blue text
        binding.btnOngoing.setBackgroundResource(R.drawable.rounded_button_white_with_mid_blue_border);
        binding.btnOngoing.setTextColor(Color.parseColor("#4A6FFE"));
        binding.btnCompleted.setBackgroundResource(R.drawable.rounded_button_white_with_mid_blue_border);
        binding.btnCompleted.setTextColor(Color.parseColor("#4A6FFE"));
        binding.btnCanceled.setBackgroundResource(R.drawable.rounded_button_white_with_mid_blue_border);
        binding.btnCanceled.setTextColor(Color.parseColor("#4A6FFE"));

        // Set the selected button to blue background with white text
        selectedBtn.setBackgroundResource(R.drawable.rounded_button_blue_mid_round);
        selectedBtn.setTextColor(Color.WHITE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Free up resources when the view is destroyed
    }
}