package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity22ParkingTicketBinding;
import com.example.spotmate.models.CompletedBooking;
import com.example.spotmate.models.ParkingLot;
import com.example.spotmate.models.ParkingSpot;
import com.example.spotmate.models.User;
import com.example.spotmate.models.Vehicle;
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

public class Act_22_Parking_Ticket extends AppCompatActivity {
    Activity22ParkingTicketBinding binding;
    String bookingId;
    String source;
    private DatabaseReference scanStatusRef;
    private ValueEventListener scanStatusListener;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity22ParkingTicketBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.ivBackIcon.setOnClickListener(view -> onBackPressed());
        bookingId = getIntent().getStringExtra("bookingId");
        source = getIntent().getStringExtra("source");
        if ("Act_30_CompletedFragment".equals(source)) {
            binding.btnNavigate.setVisibility(View.GONE);
        } else {
            binding.btnNavigate.setVisibility(View.VISIBLE);
        }
        if (bookingId != null) {
            fetchAndDisplayTicket(bookingId);
            fetchBookingDetails(bookingId);
        } else {
            Log.e("Act_22_Parking_Ticket", "bookingId is null");
        }

        binding.btnNavigate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("Act_22_Parking_Ticket:", "Navigate button clicked");
                navigateToParkingLot();
            }
        });



    }
    private void fetchAndDisplayTicket(String bookingId) {
        DatabaseReference ticketsRef = FirebaseDatabase.getInstance().getReference("Tickets").child(bookingId);
        ticketsRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String encryptedData = dataSnapshot.getValue(String.class);
                    generateAndShowQRCode(encryptedData);
                } else {
                    Log.e("Act_22_Parking_Ticket", "No ticket data found for bookingId: " + bookingId);
                    // Handle this case, maybe show an error message to the user
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching ticket data: ", databaseError.toException());
                // Handle this case, maybe show an error message to the user
            }
        });
    }

    private void generateAndShowQRCode(String data) {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 200, 200);
            Bitmap bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.RGB_565);
            for (int x = 0; x < 200; x++) {
                for (int y = 0; y < 200; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? getResources().getColor(R.color.black) : getResources().getColor(R.color.white));
                }
            }
            binding.qrcodeImage.setImageBitmap(bitmap);
        } catch (WriterException e) {
            Log.e("Act_22_Parking_Ticket", "Error generating QR code", e);
            // Handle this case, maybe show an error message to the user
        }
    }
    @Override
    public void onBackPressed() {
        String source = getIntent().getStringExtra("source");
        System.out.println("Act_21_Review_Summary: "+ source);
        if ("Act_21_Review_Summary".equals(source)) {
            Intent homeIntent = new Intent(this, Act_11_Bottom_Navbar.class);
            homeIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        } else {
            finish();
        }
    }
    private void fetchBookingDetails(String bookingId) {
        DatabaseReference bookingRef = null;
        if ("Act_30_CompletedFragment".equals(source)) {
            bookingRef = FirebaseDatabase.getInstance().getReference("CompletedBooking").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(bookingId);
        }
        else if("Act_21_Review_Summary".equals(source) ||"Act_29_OnGoingBooking".equals(source))
        {
            bookingRef=FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(bookingId);
        }
            bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    CompletedBooking booking = dataSnapshot.getValue(CompletedBooking.class);
                    displayBookingDetails(booking);
                } else {
                    Log.e("Act_22_Parking_Ticket", "No booking details found for bookingId: " + bookingId);
                    // Handle this case, maybe show an error message to the user
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching booking details: ", databaseError.toException());
                // Handle this case, maybe show an error message to the user
            }
        });
    }

    private void displayBookingDetails(CompletedBooking booking) {

        fetchUserDetails(booking.getUserId());
        fetchVehicleDetails(booking.getSelectedVehicleId());
        fetchParkingAreaDetails(booking.getParkingLotId());
        populateParkingSpotDetails(booking.getParkingLotId(),booking.getSelectedSlotId());
        binding.duration.setText(String.valueOf(booking.getDuration()));
        long startTimeTimestamp = booking.getStartTime();
        long endTimeTimestamp = booking.getEndTime();
        long selectedDateTimestamp = booking.getSelectedDate();

        String startTime = convertTimestampToTime(startTimeTimestamp);
        String endTime = convertTimestampToTime(endTimeTimestamp);
        String formattedDate = convertTimestampToDate(selectedDateTimestamp);

        String hoursFormat = startTime + " - " + endTime;
        binding.hours.setText(hoursFormat);
        binding.selectedDate.setText(formattedDate);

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
    private void fetchVehicleDetails(String vehicleId) {
        DatabaseReference vehicleRef = FirebaseDatabase.getInstance().getReference("Vehicles").child(vehicleId);
        vehicleRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Vehicle vehicle = dataSnapshot.getValue(Vehicle.class);
                    if (vehicle != null) {
                        String vehicleDetails = vehicle.getBrandName() + " " + vehicle.getName() + " (" + vehicle.getNumber() + ")";
                        binding.selectedVehicle.setText(vehicleDetails);
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching vehicle details: ", databaseError.toException());
            }
        });
    }
    private void fetchParkingAreaDetails(String parkingLotId) {
        DatabaseReference parkingRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
        parkingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                    if (parkingLot != null) {
                        binding.parkingLotName.setText(parkingLot.getName());
                        // Fetch latitude and longitude
                        double latitude = parkingLot.getLatitude();
                        double longitude = parkingLot.getLongitude();
                        Log.e("latitude", String.valueOf(latitude));
                        Log.e("longitude", String.valueOf(longitude));
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching parking details: ", databaseError.toException());
            }
        });
    }
    private void populateParkingSpotDetails(String selectedParkingLot,String selectedSlotId) {
        Log.e("selectedParkingLot",selectedParkingLot);
        Log.e("selectedParkingLot",selectedSlotId);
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
    private void fetchUserDetails(String userId) {
        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("users").child(userId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    User user = dataSnapshot.getValue(User.class);
                    if (user != null) {
                        binding.userName.setText(user.getFirstName());
                        binding.userPhone.setText(user.getPhone());
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching user details: ", databaseError.toException());
            }
        });
    }

    private void navigateToParkingLot() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId).child(bookingId);

        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String parkingLotId = dataSnapshot.child("parkingLotId").getValue(String.class);
                    if (parkingLotId != null) {
                        fetchParkingDetailsAndNavigate(parkingLotId);
                    } else {
                        Log.e("Act_22_Parking_Ticket", "Parking lot ID not found for bookingId: " + bookingId);
                    }
                } else {
                    Log.e("Act_22_Parking_Ticket", "No booking details found for bookingId: " + bookingId);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching booking details for navigation: ", databaseError.toException());
            }
        });
    }

    private void fetchParkingDetailsAndNavigate(String parkingLotId) {
        DatabaseReference parkingRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
        parkingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                    if (parkingLot != null) {
                        // Start navigation activity with these details
                        Intent navigationIntent = new Intent(Act_22_Parking_Ticket.this, Act_23_Navigation.class);
                        navigationIntent.putExtra("latitude", parkingLot.getLatitude());
                        navigationIntent.putExtra("longitude", parkingLot.getLongitude());
                        navigationIntent.putExtra("ParkingLotName", parkingLot.getName());
                        navigationIntent.putExtra("bookingId", bookingId);
                        startActivity(navigationIntent);
                    }
                } else {
                    Log.e("Act_22_Parking_Ticket:", "No parking details found for parkingLotId: " + parkingLotId);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching parking details for navigation: ", databaseError.toException());
            }
        });
    }
    private void setupScanStatusListener(String bookingId) {
        scanStatusRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(bookingId).child("scanStatus");
        scanStatusListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String status = dataSnapshot.getValue(String.class);
                    if ("Yes".equals(status)) {
                        showCustomDialogAndNavigate();
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("Act_22_Parking_Ticket", "Error fetching scanStatus: ", databaseError.toException());
            }
        };
        scanStatusRef.addValueEventListener(scanStatusListener);
    }
    private void showCustomDialogAndNavigate() {
        // Stop listening to avoid repeated triggers
        if (scanStatusRef != null && scanStatusListener != null) {
            scanStatusRef.removeEventListener(scanStatusListener);
        }

        // Create and show the custom dialog
        new AlertDialog.Builder(this)
                .setTitle("Scan Status")
                .setMessage("Ticket Scanned. You can park now, and the time will be counted down?")
                .setPositiveButton("Proceed", (dialog, which) -> {
                    Intent intent = new Intent(Act_22_Parking_Ticket.this, Act_24_Parking_Timer.class);
                    intent.putExtra("bookingId",bookingId);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bookingId != null) {
            setupScanStatusListener(bookingId);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (scanStatusRef != null && scanStatusListener != null) {
            scanStatusRef.removeEventListener(scanStatusListener);
        }
    }



}
