package com.example.spotmate.RecyclerViews.CancelledBooking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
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
import com.example.spotmate.RecyclerViews.OngoingBooking.OngoingRecyclerAdapter;
import com.example.spotmate.databinding.ItemCanceledBinding;
import com.example.spotmate.models.CancelledBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

public class CancelledBookingAdapter extends RecyclerView.Adapter<CancelledBookingAdapter.ViewHolder>{

    private final List<CancelledBooking> data;
    private final HashMap<String, ParkingLot> parkingLotDetails;
    String bookingId;

    public CancelledBookingAdapter(List<CancelledBooking> data,HashMap<String, ParkingLot> parkingLotDetails) {
        this.data = data;
        this.parkingLotDetails = parkingLotDetails;

    }
    @NonNull
    @Override
    public CancelledBookingAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemCanceledBinding itemBinding = ItemCanceledBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CancelledBookingAdapter.ViewHolder(itemBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CancelledBooking booking = data.get(position);
        ParkingLot parkingLot = parkingLotDetails.get(booking.parkingLotId);


        if (parkingLot != null) {
            holder.parkingLotName.setText(parkingLot.getName());
            holder.parkingLotAddress.setText(parkingLot.getAddress());




            holder.rateAndDuration.setText("PKR " + booking.totalCost + " / " + booking.duration + " Hours");


        } else {
            holder.parkingLotName.setText("Error: ParkingLot not found");
        }
    }


    @Override
    public int getItemCount() {
        return data.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        final TextView parkingLotName,parkingLotAddress, rateAndDuration;


        ViewHolder(ItemCanceledBinding binding) {
            super(binding.getRoot());
            parkingLotName = binding.locationName;
            parkingLotAddress = binding.parkingLotAddress;
            rateAndDuration = binding.rateAndDuration;
        }


    }

}
