package com.example.spotmate.RecyclerViews.OngoingBooking;

import androidx.annotation.NonNull;

import com.example.spotmate.models.OngoingBooking;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class OngoingBookingManager {
    private static OngoingBookingManager instance;
    private final DatabaseReference databaseReference;
    private OngoingBookingManager() {
        databaseReference = FirebaseDatabase.getInstance().getReference("OnGoingBooking");
    }
    public static OngoingBookingManager getInstance() {
        if (instance == null) {
            instance = new OngoingBookingManager();
        }
        return instance;
    }





    public void fetchOngoingBookings(String userId, BookingDataChangeListener listener) {

        databaseReference.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<OngoingBooking> bookings = new ArrayList<>();
                bookings.clear();  // Clear the list

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    String bookingId = snapshot.getKey();
                    OngoingBooking booking = snapshot.getValue(OngoingBooking.class);
                    if (booking != null) {
                        booking.setBookingId(bookingId);
                        bookings.add(booking);
                    }
                }

                // For each booking, fetch its corresponding ParkingLot details
                for (OngoingBooking booking : bookings) {
                    // Fetch the ParkingLot details using the parkingLotId from the booking
                    fetchParkingLotDetailsForBooking(booking, listener);
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
            }
        });
    }

    private void fetchParkingLotDetailsForBooking(OngoingBooking booking, BookingDataChangeListener listener) {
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
        void onSingleBookingDataFetched(OngoingBooking booking, ParkingLot parkingLot);
    }

}
