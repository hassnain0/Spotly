package com.example.spotmate.RecyclerViews.CancelledBooking;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.spotmate.models.CancelledBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CancelledBookingManager {


    private static CancelledBookingManager instance;
    private final DatabaseReference databaseReference;
    private CancelledBookingManager() {
        databaseReference = FirebaseDatabase.getInstance().getReference("CanceledBooking");
    }

    public static CancelledBookingManager getInstance() {
        if (instance == null) {
            instance = new CancelledBookingManager();
        }
        return instance;
    }

    public void fetchCancelledBookings(String userId, CancelledBookingManager.BookingDataChangeListener listener) {
        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<CancelledBooking> newBookings = new ArrayList<>();

                for (DataSnapshot bookingSnapshot : dataSnapshot.getChildren()) {
                    String bookingId = bookingSnapshot.getKey();

                    CancelledBooking booking = bookingSnapshot.getValue(CancelledBooking.class);
                    booking.setBookingId(bookingId);
                    newBookings.add(booking);
                }
                Log.d("BOOKING_MANAGER", "Fetched bookings: " + newBookings.toString());

                // For each booking, fetch its corresponding ParkingLot details
                for (CancelledBooking booking : newBookings) {
                    // Fetch the ParkingLot details using the parkingLotId from the booking
                    fetchParkingLotDetailsForBooking(booking, listener);
                }
            }
            @Override
            public void onCancelled(DatabaseError error) {
                // Handle any errors
            }
        });
    }

    private void fetchParkingLotDetailsForBooking(CancelledBooking booking, CancelledBookingManager.BookingDataChangeListener listener) {
        DatabaseReference parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
        parkingLotRef.child(booking.getParkingLotId()).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                listener.onSingleBookingDataFetched(booking, parkingLot);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors here
            }
        });
    }

    public interface BookingDataChangeListener {
        void onSingleBookingDataFetched(CancelledBooking booking, ParkingLot parkingLot);
    }

}

