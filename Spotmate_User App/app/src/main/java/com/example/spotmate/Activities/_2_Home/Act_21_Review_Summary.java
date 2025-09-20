package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.TextView;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity14ParkingDetailsBinding;
import com.example.spotmate.databinding.Activity21ReviewSummaryBinding;
import com.example.spotmate.databinding.Activity28BottomNavBookingBinding;
import com.example.spotmate.utils.BookingUtils;
import com.example.spotmate.utils.CryptoHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Act_21_Review_Summary extends AppCompatActivity {
    Activity21ReviewSummaryBinding binding;
    Dialog dialog;
    DatabaseReference bookingRef;
    String bookingId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity21ReviewSummaryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        BookingUtils.checkAndUpdateBookingStatus();
        init();
        onClickListeners();
        populateFields();
    }
    private void init()
    {
        // Initialize Firebase reference
        dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_booking_success);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setDimAmount(0.9f);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);

        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        layoutParams.copyFrom(dialog.getWindow().getAttributes());
        layoutParams.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.8); // 90% of screen width
        dialog.getWindow().setAttributes(layoutParams);
        bookingId = getIntent().getStringExtra("bookingId");

    }
    private void onClickListeners() {
        binding.ivBackIcon.setOnClickListener(view -> finish());

        binding.confirmPaymentButton.setOnClickListener(v -> showSuccessDialog());
    }

    private void showSuccessDialog() {
        dialog.show();
        createOnGoingBooking(); // Create the booking in OnGoingBooking
        // Get the OK button from the dialog
        AppCompatButton cancelButton = dialog.findViewById(R.id.cancel_button);
        AppCompatButton continueButton = dialog.findViewById(R.id.parkingTicketButton);
        cancelButton.setOnClickListener(v -> {
            Intent homeIntent = new Intent(Act_21_Review_Summary.this, Act_11_Bottom_Navbar.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(homeIntent);
            finish();
        });
        continueButton.setOnClickListener(v -> {
            dialog.dismiss();
            Intent reviewIntent = new Intent(Act_21_Review_Summary.this, Act_22_Parking_Ticket.class);
            reviewIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            String bookingIdFromAct21 = getIntent().getStringExtra("bookingId");
            reviewIntent.putExtra("bookingId", bookingIdFromAct21);
            reviewIntent.putExtra("source", "Act_21_Review_Summary");
            startActivity(reviewIntent);
            finish();


        });

    }

    private void populateFields() {
        if (bookingId != null) {
            bookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
            bookingRef.child(bookingId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot dataSnapshot) {
                    if (dataSnapshot.exists()) {
                        Long totalCost = dataSnapshot.child("totalCost").getValue(Long.class);
                        binding.amount.setText(String.valueOf(totalCost));
                        binding.duration.setText(String.valueOf(dataSnapshot.child("duration").getValue(Long.class)));
                        double taxPercentage = 0.10; // 10%
                        double tax = totalCost * taxPercentage;
                        double totalAmount = totalCost + tax;
                        binding.amountAfterTax.setText(String.format("PKR. %.2f", tax)); // Format tax as currency
                        binding.totalAmount.setText(String.format("PKR. %.2f", totalAmount)); // Format totalAmount as currency
                        long startTimeTimestamp = dataSnapshot.child("startTime").getValue(Long.class);
                        long endTimeTimestamp = dataSnapshot.child("endTime").getValue(Long.class);
                        long selectedDateTimestamp = dataSnapshot.child("selectedDate").getValue(Long.class);

                        String startTime = convertTimestampToTime(startTimeTimestamp);
                        String endTime = convertTimestampToTime(endTimeTimestamp);
                        String formattedDate = convertTimestampToDate(selectedDateTimestamp);

                        String hoursFormat = startTime + " - " + endTime;
                        binding.hours.setText(hoursFormat);
                        binding.selectedDate.setText(formattedDate);


                    String parkingLotId = dataSnapshot.child("parkingLotId").getValue(String.class);
                    String selectedVehicleId = dataSnapshot.child("selectedVehicleId").getValue(String.class);
                    String selectedSlotId = dataSnapshot.child("selectedSlotId").getValue(String.class);
                    String selectedPaymentMethodId= getIntent().getStringExtra("selectedPaymentMethodId");

                    populateParkingLotDetails(parkingLotId);
                    populateParkingSpotDetails(parkingLotId,selectedSlotId);
                    populateVehicleDetails(selectedVehicleId);
                    populatePaymentMethodDetails(selectedPaymentMethodId);

                    }
                }
                @Override
                public void onCancelled(DatabaseError databaseError) {
                }
            });
        }
        else {
            Log.e("populateFields", "bookingId is null");
        }
    }


    private String convertTimestampToTime(long timestamp) {
        // Convert timestamp to Calendar object
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // Format the time in AM/PM format (e.g., 09:00 AM)
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        return timeFormat.format(calendar.getTime());
    }
    private String convertTimestampToDate(long timestamp) {
        // Convert timestamp to Calendar object
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        // Format the date (e.g., December 20, 2023)
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        return dateFormat.format(calendar.getTime());
    }

    private void populateParkingLotDetails(String selectedParkingLot) {
        DatabaseReference parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(selectedParkingLot);
        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String parkingLotName = dataSnapshot.child("name").getValue(String.class);
                    String parkingLotAddress = dataSnapshot.child("address").getValue(String.class);
                    // Update TextViews with parking spot details
                    binding.ParkingLotName.setText(parkingLotName);
                    binding.ParkingLotAddress.setText(parkingLotAddress);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });

    }
    private void populateParkingSpotDetails(String selectedParkingLot,String selectedSlotId) {
        DatabaseReference parkingSpotRef = FirebaseDatabase.getInstance().getReference("ParkingSlots").child(selectedParkingLot).child(selectedSlotId);
        parkingSpotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String SelectedSpot = dataSnapshot.child("slotName").getValue(String.class);
                    // Update TextViews with parking spot details
                    binding.selectedParkingSpot.setText(SelectedSpot);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors if any
            }
        });
    }
    private void populateVehicleDetails(String selectedVehicleId) {
        // Reference to the Firebase node containing vehicle details
        DatabaseReference vehicleRef = FirebaseDatabase.getInstance().getReference("Vehicles").child(selectedVehicleId);

        vehicleRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String brandName = dataSnapshot.child("brandName").getValue(String.class);
                    String carName = dataSnapshot.child("name").getValue(String.class);
                    String carNumber = dataSnapshot.child("number").getValue(String.class);

                    // Combine brand name, car name, and car number
                    String vehicleDetails = brandName + " " + carName + " (" + carNumber + ")";

                    // Update TextView with vehicle details
                    binding.selectedVehicle.setText(vehicleDetails);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors if any
            }
        });
    }

    private void populatePaymentMethodDetails(String selectedPaymentMethodId) {
        DatabaseReference paymentMethodRef = FirebaseDatabase.getInstance().getReference("PaymentMethods").child(selectedPaymentMethodId);
        paymentMethodRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String cardHolderName = dataSnapshot.child("cardHolderName").getValue(String.class);
                    String cardNumber = dataSnapshot.child("cardNumber").getValue(String.class);
                    String Bankname=dataSnapshot.child("name").getValue(String.class);
                    String paymentMethodDetails = cardHolderName + " (Card ending in " + cardNumber.substring(cardNumber.length() - 4) + ")";
                    binding.paymentMethodName.setText(Bankname);
                    binding.PaymentDetails.setText(paymentMethodDetails);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors if any
            }
        });
    }


    private void createOnGoingBooking() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("TemporaryBooking").child(bookingId);
        DatabaseReference ongoingBookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId).child(bookingId);
        DatabaseReference parkingSlotsRef = FirebaseDatabase.getInstance().getReference("ParkingSlots");

        tempBookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Copy data from TemporaryBooking to OnGoingBooking
                    ongoingBookingRef.setValue(dataSnapshot.getValue())
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Log.d("BookingCreation", "Booking added to OnGoingBooking");
                                    // Determine booking status
                                    long startTime = dataSnapshot.child("startTime").getValue(Long.class);
                                    if (System.currentTimeMillis() >= startTime) {
                                        ongoingBookingRef.child("status").setValue("active");
                                        ongoingBookingRef.child("scanStatus").setValue("no");
                                    } else {
                                        ongoingBookingRef.child("status").setValue("paid");
                                        ongoingBookingRef.child("scanStatus").setValue("no");
                                    }

                                    // Update the status of the parking spot to booked
                                    String selectedParkingLot = dataSnapshot.child("parkingLotId").getValue(String.class);
                                    String selectedSlotId = dataSnapshot.child("selectedSlotId").getValue(String.class);
                                    parkingSlotsRef.child(selectedParkingLot).child(selectedSlotId).child("status").setValue("booked");

                                    DatabaseReference deleteReference = FirebaseDatabase.getInstance().getReference("TemporaryBooking");
                                    deleteReference.child(bookingId).removeValue();

                                    // Generate the ticket and store it on Firebase
                                    generateAndStoreTicket(bookingId);

                                } else {
                                    Log.e("BookingCreation", "Error adding booking to OnGoingBooking: ", task.getException());
                                }
                            });
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("BookingCreation", "Error fetching TemporaryBooking: ", databaseError.toException());
            }
        });
    }


    @Override
    protected void onResume() {
        super.onResume();
        BookingUtils.checkAndUpdateBookingStatus();
    }




    private void generateAndStoreTicket(String bookingId) {
        DatabaseReference tempBookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(bookingId);

        tempBookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Fetch the relevant booking details
                    String parkingLotId = dataSnapshot.child("parkingLotId").getValue(String.class);
                    Long startTime = dataSnapshot.child("startTime").getValue(Long.class);
                    Long endTime = dataSnapshot.child("endTime").getValue(Long.class);
                    String selectedSlotId = dataSnapshot.child("selectedSlotId").getValue(String.class);

                    // Convert the details into a single string (you can format this as desired)
                    String bookingDetails = "bookingId=" + bookingId + ";parkingLotId=" + parkingLotId + ";startTime=" + startTime + ";endTime=" + endTime + ";selectedSlotId=" + selectedSlotId;

                    // Encrypt these details
                    String encryptedData = null;
                    try {
                        encryptedData = CryptoHelper.encrypt(bookingDetails);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                    // Store encrypted data on Firebase under the `Tickets` node
                    DatabaseReference ticketsRef = FirebaseDatabase.getInstance().getReference("Tickets").child(bookingId);
                    ticketsRef.setValue(encryptedData)
                            .addOnCompleteListener(task -> {
                                if (task.isSuccessful()) {
                                    Log.d("TicketCreation", "Ticket data stored successfully");
                                } else {
                                    Log.e("TicketCreation", "Error storing ticket data: ", task.getException());
                                }
                            });
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("generateAndStoreTicket", "Error fetching booking details: ", databaseError.toException());
            }
        });
    }



}