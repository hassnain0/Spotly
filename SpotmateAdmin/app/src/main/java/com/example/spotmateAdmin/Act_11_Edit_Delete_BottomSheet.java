package com.example.spotmateAdmin;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.example.spotmateAdmin.models.ParkingLot;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class Act_11_Edit_Delete_BottomSheet extends BottomSheetDialogFragment {

    public interface OptionsListener {
        void onEdit(String parkingLotId);
        void onDelete(String parkingLotId);
    }
    private OptionsListener listener;
    private String parkingLotId;
    DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference();
    String adminUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
    final double[] totalRevenue = {0};
    final int[] totalBookings = {0};
    final int[] completedBookings = {0};
    final int[] canceledBookings = {0};
    final int[] ongoingBookings = {0};


    // New flags to control visibility
    private boolean showEditButton;
    private boolean showDeleteButton;
    private boolean showFinanceButton;

    private ProgressDialog progressDialog;

    // Updated newInstance method
    public static Act_11_Edit_Delete_BottomSheet newInstance(String parkingLotName, String parkingLotAddress, boolean showEditButton, boolean showDeleteButton, boolean showFinanceButton) {
        Act_11_Edit_Delete_BottomSheet fragment = new Act_11_Edit_Delete_BottomSheet();
        Bundle args = new Bundle();
        args.putString("PARKING_LOT_NAME", parkingLotName);
        args.putString("PARKING_LOT_ADDRESS", parkingLotAddress);
        args.putBoolean("SHOW_EDIT_BUTTON", showEditButton);
        args.putBoolean("SHOW_DELETE_BUTTON", showDeleteButton);
        args.putBoolean("SHOW_FINANCE_BUTTON", showFinanceButton);

        fragment.setArguments(args);
        return fragment;
    }

    public void setOptionsListener(OptionsListener listener) {
        this.listener = listener;
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Initialize the ProgressDialog
                progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Generating Report...Please Wait");
        progressDialog.setCancelable(false); // Set to false if you don't want it to be cancellable

        return inflater.inflate(R.layout.activity_11_edit_delete_confirmation, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Retrieve flags from arguments
        showEditButton = getArguments().getBoolean("SHOW_EDIT_BUTTON", true);
        showDeleteButton = getArguments().getBoolean("SHOW_DELETE_BUTTON", true);
        showFinanceButton = getArguments().getBoolean("SHOW_FINANCE_BUTTON", true);

        // Set visibility of buttons
        view.findViewById(R.id.editButton).setVisibility(showEditButton ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.deletebutton).setVisibility(showDeleteButton ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.financialReportButton).setVisibility(showFinanceButton ? View.VISIBLE : View.GONE);


        parkingLotId = getArguments().getString("PARKING_LOT_ID", "");
        view.findViewById(R.id.editButton).setOnClickListener(v -> {
            if (listener != null) listener.onEdit(parkingLotId);
            dismiss();
        });

        view.findViewById(R.id.deletebutton).setOnClickListener(v -> {
            if (listener != null) listener.onDelete(parkingLotId);
            dismiss();
        });
        TextView parkingLotNameTextView = view.findViewById(R.id.parking_lot_name); // Assuming you changed the TextView's id to this for clarity.
        TextView parkingLotAddressTextView = view.findViewById(R.id.parking_lot_address); // Assuming you changed the TextView's id to this for clarity.
        String parkingLotName = getArguments().getString("PARKING_LOT_NAME", ""); // provide a default value if needed
        String parkingLotAddress= getArguments().getString("PARKING_LOT_ADDRESS", ""); // provide a default value if needed

        parkingLotNameTextView.setText(parkingLotName);
        parkingLotAddressTextView.setText(parkingLotAddress);


        view.findViewById(R.id.editButton).setOnClickListener(v -> {
            if (listener != null) listener.onEdit(parkingLotId);
            dismiss();
        });

        view.findViewById(R.id.deletebutton).setOnClickListener(v -> {
            if (listener != null) listener.onDelete(parkingLotId);
            dismiss();
        });

        view.findViewById(R.id.cancelButton).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.financialReportButton).setOnClickListener(v -> {
            progressDialog.show(); // Show the dialog when fetching the report
            showFinancialReport();
        });
    }



    private void showFinancialReport() {
        totalRevenue[0] = 0;
        totalBookings[0] = 0;
        completedBookings[0] = 0;
        canceledBookings[0] = 0;
        ongoingBookings[0] = 0;
        progressDialog.show();

        // Fetch bookings and calculate totals
        fetchCompletedBookings(databaseReference, adminUid, completedBookings, totalRevenue);
        fetchCancelledBookings(databaseReference, adminUid, canceledBookings);
        fetchOngoingBookings(databaseReference, adminUid, ongoingBookings);

        // Hide the dialog and display the report after 3 seconds
        new android.os.Handler().postDelayed(() -> {
            progressDialog.dismiss();
            totalBookings[0] = completedBookings[0] + canceledBookings[0] + ongoingBookings[0];
            displayFinancialReport(totalRevenue[0], totalBookings[0], completedBookings[0], canceledBookings[0], ongoingBookings[0]);
        }, 3000); // 3000 milliseconds equals 3 seconds

    }


    private void fetchCompletedBookings(DatabaseReference databaseReference, String adminUid, int[] completedBookings, double[] totalRevenue) {
        databaseReference.child("CompletedBooking").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {
                        String parkingLotId = bookingSnapshot.child("parkingLotId").getValue(String.class);
                        fetchParkingLotAndCalculate(adminUid, parkingLotId, bookingSnapshot, completedBookings, totalRevenue);
                    }
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
            }
        });
    }
    private void fetchCancelledBookings(DatabaseReference databaseReference, String adminUid, int[] cancelledBookings) {
        databaseReference.child("CanceledBooking").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {
                        String parkingLotId = bookingSnapshot.child("parkingLotId").getValue(String.class);
                        fetchParkingLotAndCount(adminUid, parkingLotId, cancelledBookings);
                    }
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
            }
        });
    }
    private void fetchOngoingBookings(DatabaseReference databaseReference, String adminUid, int[] ongoingBookings) {
        databaseReference.child("OnGoingBooking").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) { // Check if the node exists
                    for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                        for (DataSnapshot bookingSnapshot : userSnapshot.getChildren()) {
                            String parkingLotId = bookingSnapshot.child("parkingLotId").getValue(String.class);
                            fetchParkingLotAndCount(adminUid, parkingLotId, ongoingBookings);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
            }
        });
    }
    private void fetchParkingLotAndCount(String adminUid, String parkingLotId, int[] bookingsCount) {
        DatabaseReference parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                if (parkingLot != null && parkingLot.getAdminUid().equals(adminUid)) {
                    bookingsCount[0]++;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressDialog.dismiss();
            }
        });
    }
    private void fetchParkingLotAndCalculate(String adminUid, String parkingLotId, DataSnapshot bookingSnapshot, int[] completedBookings, double[] totalRevenue) {
        DatabaseReference parkingLotRef = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
        parkingLotRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                ParkingLot parkingLot = dataSnapshot.getValue(ParkingLot.class);
                if (parkingLot != null && parkingLot.getAdminUid().equals(adminUid)) {
                    completedBookings[0]++;
                    Double cost = bookingSnapshot.child("totalCost").getValue(Double.class);
                    if (cost != null) {
                        totalRevenue[0] += cost;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }



    private void displayFinancialReport(double totalRevenue, int totalBookings, int completedBookings, int canceledBookings, int ongoingBookings) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Financial Report");

        String message = "Total Revenue: " + totalRevenue + " PKR " +
                "\nTotal Bookings: " + totalBookings +
                "\nCompleted Bookings: " + completedBookings +
                "\nCanceled Bookings: " + canceledBookings +
                "\nOngoing Bookings: " + ongoingBookings;

        builder.setMessage(message)
                .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                .show();
    }

}