package com.example.spotmate.utils;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
public class BookingUtils {

    static String userId;

    static {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            userId = user.getUid();
        } else {
            userId = null;  // or handle this case as needed
        }
    }

    private static DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference();

    public static void checkAndUpdateBookingStatus() {
        if (userId == null) {
            // Handle the case where the user is not logged in
            Log.e("BookingUtils", "User is not logged in");
            return;
        }
        DatabaseReference ongoingBookingsRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId);
        DatabaseReference completedBookingRef = FirebaseDatabase.getInstance().getReference("CompletedBooking").child(userId);
        DatabaseReference parkingSlotsRef = FirebaseDatabase.getInstance().getReference("ParkingSlots");

        ongoingBookingsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot bookingSnapshot : dataSnapshot.getChildren()) {
                    Long selectedDateLong = bookingSnapshot.child("selectedDate").getValue(Long.class);

                    String bookingId = bookingSnapshot.getKey();

                    if (selectedDateLong == null) {
                        // Handle the error or return
                        Log.e("BookingUtils", "selectedDate is null for booking: " + bookingId);
                        return;
                    }
                    Long startTimeValue = bookingSnapshot.child("startTime").getValue(Long.class);
                    Long endTimeValue = bookingSnapshot.child("endTime").getValue(Long.class);

                    // Extract the time components from the selectedDate
                    Calendar selectedDateCalendar = Calendar.getInstance();
                    selectedDateCalendar.setTimeInMillis(selectedDateLong);
                    int selectedYear = selectedDateCalendar.get(Calendar.YEAR);
                    int selectedMonth = selectedDateCalendar.get(Calendar.MONTH);
                    int selectedDay = selectedDateCalendar.get(Calendar.DAY_OF_MONTH);

                    // Add the time from startTime to the date from selectedDate
                    Calendar actualStartTime = Calendar.getInstance();
                    actualStartTime.setTimeInMillis(startTimeValue);
                    actualStartTime.set(selectedYear, selectedMonth, selectedDay);

                    Calendar actualEndTime = Calendar.getInstance();
                    actualEndTime.setTimeInMillis(endTimeValue);
                    actualEndTime.set(selectedYear, selectedMonth, selectedDay);


                    // Now use these updated timestamps for comparisons
                    if (System.currentTimeMillis() > actualEndTime.getTimeInMillis()) {
                        completedBookingRef.child(bookingId).setValue(bookingSnapshot.getValue(), (error, ref) -> {
                            if (error == null) {
                                // Remove from ongoing bookings
                                ongoingBookingsRef.child(bookingId).removeValue();
                                completedBookingRef.child(bookingId).child("status").setValue("completed");

                                // Update the parking spot status to available
                                String selectedParkingLot = bookingSnapshot.child("parkingLotId").getValue(String.class);
                                String selectedSlotId = bookingSnapshot.child("selectedSlotId").getValue(String.class);
                                parkingSlotsRef.child(selectedParkingLot).child(selectedSlotId).child("status").setValue("available");
                                parkingSlotsRef.child(selectedParkingLot).child(selectedSlotId).child("scanned").setValue("no");

                            }
                        });
                    }
                    else if (System.currentTimeMillis() > actualStartTime.getTimeInMillis() && System.currentTimeMillis() < actualEndTime.getTimeInMillis()) {
                        ongoingBookingsRef.child(bookingId).child("status").setValue("active");
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("BookingStatusUpdate", "Error fetching OnGoingBooking: ", databaseError.toException());
            }
        });
    }

    public static void cancelBooking(String bookingId, OnBookingCanceledListener listener) {
        DatabaseReference ongoingBookingsRef = mDatabase.child("OnGoingBooking").child(userId);
        DatabaseReference canceledBookingRef = mDatabase.child("CanceledBooking").child(userId);
        DatabaseReference parkingSlotsRef = mDatabase.child("ParkingSlots");

        ongoingBookingsRef.child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Move the booking to CanceledBooking
                canceledBookingRef.child(bookingId).setValue(dataSnapshot.getValue(), (error, ref) -> {
                    if (error == null) {
                        // Remove from ongoing bookings
                        ongoingBookingsRef.child(bookingId).removeValue();
                        canceledBookingRef.child(bookingId).child("status").setValue("cancelled");

                        // Update the parking spot status to available
                        String selectedParkingLot = dataSnapshot.child("parkingLotId").getValue(String.class);
                        String selectedSlotId = dataSnapshot.child("selectedSlotId").getValue(String.class);
                        parkingSlotsRef.child(selectedParkingLot).child(selectedSlotId).child("status").setValue("available");
                        parkingSlotsRef.child(selectedParkingLot).child(selectedSlotId).child("scanned").setValue("no");

                        if (listener != null) {
                            listener.onBookingCanceled(true);
                        }
                    } else {
                        if (listener != null) {
                            listener.onBookingCanceled(false);
                        }
                    }
                });
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                if (listener != null) {
                    listener.onBookingCanceled(false);
                }
            }
        });
    }

    public interface OnBookingCanceledListener {
        void onBookingCanceled(boolean success);
    }


}
