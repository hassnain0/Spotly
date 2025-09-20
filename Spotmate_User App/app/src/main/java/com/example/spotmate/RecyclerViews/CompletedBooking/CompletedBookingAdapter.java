package com.example.spotmate.RecyclerViews.CompletedBooking;

import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmate.Activities._2_Home.Act_22_Parking_Ticket;
import com.example.spotmate.databinding.ItemCompletedBinding;
import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.ParkingLot;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.List;

public class CompletedBookingAdapter extends RecyclerView.Adapter<CompletedBookingAdapter.ViewHolder> {

    private final List<CompletedBooking> bookings;
    private final HashMap<String, ParkingLot> parkingLotDetails;

    public CompletedBookingAdapter(List<CompletedBooking> bookings, HashMap<String, ParkingLot> parkingLotDetails) {
        this.bookings = bookings;
        this.parkingLotDetails = parkingLotDetails;
    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCompletedBinding binding = ItemCompletedBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }



    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CompletedBooking booking = bookings.get(position);
        ParkingLot parkingLot = parkingLotDetails.get(booking.parkingLotId);
        if (parkingLot != null) {
            holder.parkingLotName.setText(parkingLot.getName());
            holder.parkingLotAddress.setText(parkingLot.getAddress());



            holder.rateAndDuration.setText("PKR " + booking.totalCost + " / " + booking.duration + " Hours");


            holder.viewTicketButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = holder.getAdapterPosition();
                    CompletedBooking selectedBooking = bookings.get(position);

                    String bookingId = selectedBooking.getBookingId();
                    Log.d("Adapter", "Passing bookingId: " + bookingId);
                    Intent intent = new Intent(holder.itemView.getContext(), Act_22_Parking_Ticket.class);
                    intent.putExtra("bookingId", bookingId);
                    intent.putExtra("source", "Act_30_CompletedFragment");
                    holder.itemView.getContext().startActivity(intent);
                }
            });
        } else {
            holder.parkingLotName.setText("Error: ParkingLot not found");
        }
    }


    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView parkingLotName;
        final TextView parkingLotAddress;
        final TextView rateAndDuration;
        final AppCompatButton viewTicketButton;


        ViewHolder(ItemCompletedBinding binding) {
            super(binding.getRoot());
            parkingLotName = binding.parkingLotName;
            parkingLotAddress = binding.parkingLotAddress;
            rateAndDuration = binding.rateAndDuration;
            viewTicketButton=binding.btnViewTicket;
        }
    }
}


