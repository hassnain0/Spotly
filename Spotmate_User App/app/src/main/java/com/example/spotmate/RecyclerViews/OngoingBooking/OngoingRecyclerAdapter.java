package com.example.spotmate.RecyclerViews.OngoingBooking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmate.Activities._2_Home.Act_22_Parking_Ticket;
import com.example.spotmate.Activities._2_Home.Act_24_Parking_Timer;
import com.example.spotmate.Activities._4_Booking.Canceled_bottomsheet;
import com.example.spotmate.R;
import com.example.spotmate.databinding.ItemCompletedBinding;
import com.example.spotmate.databinding.ItemOngoingBinding;
import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.OngoingBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class OngoingRecyclerAdapter extends RecyclerView.Adapter<OngoingRecyclerAdapter.ViewHolder> {

    private final List<OngoingBooking> data;
    private final HashMap<String, ParkingLot> parkingLotDetails;
    String bookingId;

    public OngoingRecyclerAdapter(List<OngoingBooking> data,HashMap<String, ParkingLot> parkingLotDetails) {
        this.data = data;
        this.parkingLotDetails = parkingLotDetails;

    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemOngoingBinding itemBinding = ItemOngoingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(itemBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OngoingBooking booking = data.get(position);
        ParkingLot parkingLot = parkingLotDetails.get(booking.parkingLotId);


        // Assuming you have added the selectedDate to the OngoingBooking model
        Long selectedDateLong = booking.getSelectedDate();
        if (selectedDateLong == null) {
            // Handle the error or continue with the next iteration
            Log.e("OngoingRecyclerAdapter", "selectedDate is null for booking: " + booking.getBookingId());
            return;
        }
        // Extract the date components
        Calendar selectedDateCalendar = Calendar.getInstance();
        selectedDateCalendar.setTimeInMillis(selectedDateLong);
        int selectedYear = selectedDateCalendar.get(Calendar.YEAR);
        int selectedMonth = selectedDateCalendar.get(Calendar.MONTH);
        int selectedDay = selectedDateCalendar.get(Calendar.DAY_OF_MONTH);

// Combine selectedDate's date with startTime's time
        Calendar actualStartTime = Calendar.getInstance();
        actualStartTime.setTimeInMillis(booking.getStartTime());
        actualStartTime.set(selectedYear, selectedMonth, selectedDay);

// Combine selectedDate's date with endTime's time
        Calendar actualEndTime = Calendar.getInstance();
        actualEndTime.setTimeInMillis(booking.getEndTime());
        actualEndTime.set(selectedYear, selectedMonth, selectedDay);
        long currentTime = System.currentTimeMillis();
        if (actualStartTime.getTimeInMillis() <= currentTime && currentTime <= actualEndTime.getTimeInMillis()) {
            holder.activeNowTextView.setText("Active Now");
            holder.activeNowTextView.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_button_blue_mid_round));
            holder.activeNowTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), android.R.color.white));
            holder.btnAction.setText("View Timer");
            holder.btnAction.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                OngoingBooking selectedBooking = data.get(pos);
                bookingId = selectedBooking.getBookingId();
                Intent intent = new Intent(holder.itemView.getContext(), Act_24_Parking_Timer.class);
                intent.putExtra("bookingId",bookingId);
                holder.itemView.getContext().startActivity(intent);
            });
        } else {
            holder.activeNowTextView.setText("Paid");
            holder.activeNowTextView.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.rounded_button_white_with_blue_border));
            holder.activeNowTextView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.btnblue));
            holder.btnAction.setText("Cancel Booking");
            holder.btnAction.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                OngoingBooking selectedBooking = data.get(pos);
                bookingId = selectedBooking.getBookingId();
                // Create a bundle
                Bundle args = new Bundle();
                // Put the bookingId into the bundle
                args.putString("bookingId", bookingId);
                BottomSheetDialogFragment bottomSheet = new Canceled_bottomsheet();
                bottomSheet.setArguments(args);
                bottomSheet.show(((FragmentActivity) holder.itemView.getContext()).getSupportFragmentManager(), "CanceledBottomSheet");



            });
        }




        if (parkingLot != null) {
            holder.parkingLotName.setText(parkingLot.getName());
            holder.parkingLotAddress.setText(parkingLot.getAddress());



            holder.rateAndDuration.setText("PKR " + booking.totalCost + " / " + booking.duration + " Hours");


            holder.btnTicket.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = holder.getAdapterPosition();
                    OngoingBooking selectedBooking = data.get(position);
                    bookingId = selectedBooking.getBookingId();
                    Log.d("Adapter", "Passing bookingId: " + bookingId);
                    Intent intent = new Intent(holder.itemView.getContext(), Act_22_Parking_Ticket.class);
                    intent.putExtra("bookingId", bookingId);
                    intent.putExtra("source", "Act_29_OnGoingBooking");
                    holder.itemView.getContext().startActivity(intent);
                }
            });
        } else {
            holder.parkingLotName.setText("Error: ParkingLot not found");
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        final TextView parkingLotName,parkingLotAddress, rateAndDuration,activeNowTextView;
        final AppCompatButton btnAction,btnTicket;


        ViewHolder(ItemOngoingBinding binding) {
            super(binding.getRoot());
            parkingLotName = binding.locationName;
            parkingLotAddress = binding.parkingLotAddress;
            rateAndDuration = binding.rateAndDuration;
            activeNowTextView=binding.activeNowTextView;
            btnTicket=binding.btnViewTicket;
            btnAction=binding.btnViewTimer;

            btnAction.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String buttonText = btnAction.getText().toString();
                    if ("View Timer".equals(buttonText)) {
                        Intent intent = new Intent(btnAction.getContext(), Act_24_Parking_Timer.class);
                        btnAction.getContext().startActivity(intent);
                    } else if ("Cancel Booking".equals(buttonText)) {
                        // Display the bottom sheet
                        BottomSheetDialogFragment bottomSheet = new Canceled_bottomsheet();
                        bottomSheet.show(((FragmentActivity) btnAction.getContext()).getSupportFragmentManager(), "CanceledBottomSheet");
                    }
                }
            });
        }

    }
}
