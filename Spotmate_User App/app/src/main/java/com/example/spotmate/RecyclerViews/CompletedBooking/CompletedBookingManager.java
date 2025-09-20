package com.example.spotmate.RecyclerViews.CompletedBooking;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CompletedBookingManager {

    private static CompletedBookingManager instance;
    private final DatabaseReference databaseReference;

    private CompletedBookingManager() {
        databaseReference = FirebaseDatabase.getInstance().getReference("CompletedBooking");
    }

    public static CompletedBookingManager getInstance() {
        if (instance == null) {
            instance = new CompletedBookingManager();
        }
        return instance;
    }

    public void fetchCompletedBookings(String userId, BookingDataChangeListener listener) {
        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {

                List<CompletedBooking> newBookings = new ArrayList<>();

                for (DataSnapshot bookingSnapshot : dataSnapshot.getChildren()) {
                    String bookingId = bookingSnapshot.getKey();

                    CompletedBooking booking = bookingSnapshot.getValue(CompletedBooking.class);
                    booking.setBookingId(bookingId);
                    newBookings.add(booking);
                }
                Log.d("BOOKING_MANAGER", "Fetched bookings: " + newBookings.toString());

                // For each booking, fetch its corresponding ParkingLot details
                for (CompletedBooking booking : newBookings) {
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

    private void fetchParkingLotDetailsForBooking(CompletedBooking booking, BookingDataChangeListener listener) {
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
        void onSingleBookingDataFetched(CompletedBooking booking, ParkingLot parkingLot);
    }

}
