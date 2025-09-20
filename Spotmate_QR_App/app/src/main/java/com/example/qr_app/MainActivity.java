package com.example.qr_app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.example.qr_app.databinding.ActivityMainBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    ActivityMainBinding binding;
    private static final int QR_CODE_REQUEST = 100;
    String bookingId,UserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        FirebaseApp.initializeApp(this);

        binding.scanBtn.setOnClickListener(v -> {
            IntentIntegrator integrator = new IntentIntegrator(MainActivity.this);
            integrator.setPrompt("Scan QR Code");
            integrator.setOrientationLocked(false);
            integrator.initiateScan();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            String encryptedData = result.getContents();
            fetchBookingIdFromTicket(encryptedData);
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }


    private void fetchBookingIdFromTicket(String encryptedData) {
        FirebaseApp.initializeApp(this);
        DatabaseReference ticketsRef = FirebaseDatabase.getInstance().getReference("Tickets");
        ticketsRef.orderByValue().equalTo(encryptedData).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    bookingId = dataSnapshot.getChildren().iterator().next().getKey();
                    checkBookingStatus(bookingId);
                } else {
                    // Handle case where ticket is not found
                    Toast.makeText(MainActivity.this, "Ticket not found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle error
                Toast.makeText(MainActivity.this, "Error querying the ticket.", Toast.LENGTH_SHORT).show();
            }
        });
    }


    private void checkBookingStatus(String bookingId) {
        // Check CancelledBooking
        checkInNode("CancelledBooking", bookingId, () -> {

            // Check CompletedBooking
            checkInNode("CompletedBooking", bookingId, () -> {

                // Check OnGoingBooking
                checkInNode("OnGoingBooking", bookingId, () -> {
                    Toast.makeText(MainActivity.this, "Booking not Found", Toast.LENGTH_SHORT).show();

                    // Booking not found in any node
                });
            });
        });
    }

    private void checkInNode(String nodeName, String bookingId, Runnable onNotFound) {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(nodeName);
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean found = false;
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    if (userSnapshot.hasChild(bookingId)) {
                        Toast.makeText(MainActivity.this, "Found in " + nodeName, Toast.LENGTH_SHORT).show();
                        handleBookingData(userSnapshot.child(bookingId));
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    onNotFound.run();
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle error
            }
        });
    }

    private void handleBookingData(DataSnapshot dataSnapshot) {
        // Extract relevant booking details
        UserId=dataSnapshot.child("userId").getValue(String.class);
        long selectedDateMillis = dataSnapshot.child("selectedDate").getValue(Long.class);
        long currentTime = System.currentTimeMillis();
        long startTime = dataSnapshot.child("startTime").getValue(Long.class);
        long endTime = dataSnapshot.child("endTime").getValue(Long.class);
        String status = dataSnapshot.child("status").getValue(String.class);
        String selectedSlotId=dataSnapshot.child("selectedSlotId").getValue(String.class);
        String parkingLotId=dataSnapshot.child("parkingLotId").getValue(String.class);

        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTimeInMillis(selectedDateMillis);

        Calendar currentCal = Calendar.getInstance();
        currentCal.setTimeInMillis(currentTime);

        boolean isSameDay = selectedCal.get(Calendar.YEAR) == currentCal.get(Calendar.YEAR) &&
                selectedCal.get(Calendar.MONTH) == currentCal.get(Calendar.MONTH) &&
                selectedCal.get(Calendar.DAY_OF_MONTH) == currentCal.get(Calendar.DAY_OF_MONTH);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        String formattedStartTime = sdf.format(new Date(startTime));

        if (!isSameDay) {
            binding.statusTextView.setText("Your booking is for another day. Please come back on "+selectedCal.get(Calendar.DAY_OF_MONTH)+"-"
                    +selectedCal.get(Calendar.DAY_OF_MONTH)+"-"+selectedCal.get(Calendar.YEAR) +" at "+formattedStartTime );
            new Handler().postDelayed(() -> binding.statusTextView.setText("Waiting for scan"), 3000);

            return;
        }

        // Compare with system time and display messages accordingly

        if ("cancelled".equals(status)) {
            binding.statusTextView.setText("Booking was cancelled");
        } else if ("completed".equals(status)) {
            binding.statusTextView.setText("Booking already completed or time passed");
        } else {
            if (currentTime >= startTime - 5 * 60 * 1000 && currentTime <= endTime + 5 * 60 * 1000) {
                // Update ParkingSlots with scanned status
                updateParkingSlotStatus(bookingId, "scanned");
                updateScanBooking("OnGoingBooking", UserId, bookingId, "yes");
                updateSlotScan("ParkingSlots", parkingLotId, selectedSlotId, "yes");

                binding.statusTextView.setText("Booking is valid. Welcome!");

            } else if (currentTime < startTime - 5 * 60 * 1000) {
                binding.statusTextView.setText("Too early for your booking. Please come back closer to your booking time.");
            } else {
                binding.statusTextView.setText("You have missed your booking window. Please check with the counter.");
            }
        }
        new Handler().postDelayed(() -> binding.statusTextView.setText("Waiting for scan"), 3000);

    }
    private void updateScanBooking(String nodeName, String userId, String bookingId, String newStatus) {
        DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference(nodeName).child(userId).child(bookingId);
        bookingRef.child("scanStatus").setValue(newStatus)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(MainActivity.this, "Scan status updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Error updating scan status.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void updateSlotScan(String nodeName, String userId, String bookingId, String newStatus) {
        DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference(nodeName).child(userId).child(bookingId);
        bookingRef.child("scanned").setValue(newStatus)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(MainActivity.this, "Scan status updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, "Error updating scan status.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateParkingSlotStatus(String bookingId, String status) {
        DatabaseReference parkingSlotsRef = FirebaseDatabase.getInstance().getReference("ParkingSlots");
        parkingSlotsRef.child(bookingId).child("status").setValue(status)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        // Update successful, you can display a success message or take other actions.
                        Toast.makeText(MainActivity.this, "Status updated successfully!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle the error, display an error message or take other actions.
                        Toast.makeText(MainActivity.this, "Error updating status.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}
