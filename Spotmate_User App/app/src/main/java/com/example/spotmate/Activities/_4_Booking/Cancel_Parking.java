package com.example.spotmate.Activities._4_Booking;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;

import com.example.spotmate.R;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodAdapter;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodManager;
import com.example.spotmate.databinding.ActivityCancelParkingBinding;
import com.example.spotmate.models.PaymentMethod;
import com.example.spotmate.utils.BookingUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Cancel_Parking extends AppCompatActivity {
    private ActivityCancelParkingBinding binding;
    private PaymentMethodAdapter adapter;
    private List<PaymentMethod> paymentMethods = new ArrayList<>();
    private PaymentMethodManager paymentMethodManager;
    private String bookingId;
    private String userId;
    private ProgressDialog dialog;

    private static final String TAG = "Cancel_Parking";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            binding = ActivityCancelParkingBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            bookingId = getIntent() != null ? getIntent().getStringExtra("bookingId") : null;
            if (bookingId == null || bookingId.isEmpty()) {
                Toast.makeText(this, "Invalid Booking ID", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            init();
            populateAmounts();
            onClickListeners();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void init() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userId = currentUser.getUid();
        dialog = new ProgressDialog(Cancel_Parking.this);
        dialog.setMessage("Please wait");
        dialog.setCancelable(false);

        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentMethodAdapter(paymentMethods, this);
        binding.recyclerView.setAdapter(adapter);

        paymentMethodManager = PaymentMethodManager.getInstance();
    }

    private void onClickListeners() {
        binding.backButton.setOnClickListener(view -> finish());

        binding.confirmCancelButton.setOnClickListener(v -> {
            try {
                showSuccessDialog();
            } catch (Exception e) {
                Log.e(TAG, "Error showing success dialog: " + e.getMessage(), e);
                Toast.makeText(this, "Error during cancellation", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateAmounts() {
        try {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Log.e(TAG, "User is null while populating amounts");
                return;
            }

            String userId = currentUser.getUid();
            DatabaseReference ongoingBookingRef = FirebaseDatabase.getInstance()
                    .getReference("OnGoingBooking")
                    .child(userId)
                    .child(bookingId);

            ongoingBookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot bookingSnapshot) {
                    if (bookingSnapshot.exists()) {
                        Long totalCost = bookingSnapshot.child("totalCost").getValue(Long.class);
                        displayCosts(totalCost);
                    } else {
                        Log.w(TAG, "Booking not found for refund");
                        Toast.makeText(Cancel_Parking.this, "Booking not found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(DatabaseError databaseError) {
                    Log.e(TAG, "Database error while fetching booking: " + databaseError.getMessage(), databaseError.toException());
                    Toast.makeText(Cancel_Parking.this, "Failed to fetch booking", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in populateAmounts: " + e.getMessage(), e);
        }
    }

    private void displayCosts(Long totalCost) {
        if (totalCost != null) {
            binding.paidTextView.setText("Paid: " + totalCost + " PKR");
            long refundAmount = (long) (totalCost * 0.8);
            binding.refundTextView.setText("Refund: " + refundAmount + " PKR");
        } else {
            Log.w(TAG, "Total cost is null");
        }
    }

    private void showSuccessDialog() {
        dialog.show();

        BookingUtils.cancelBooking(bookingId, isSuccess -> {
            try {
                dialog.dismiss();

                if (isSuccess) {
                    final Dialog successDialog = new Dialog(this);
                    successDialog.setContentView(R.layout.dialog_refund_success);
                    successDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                    successDialog.getWindow().setDimAmount(0.9f);
                    successDialog.setCanceledOnTouchOutside(false);
                    successDialog.setCancelable(false);
                    successDialog.show();

                    WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
                    layoutParams.copyFrom(successDialog.getWindow().getAttributes());
                    layoutParams.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.8);
                    successDialog.getWindow().setAttributes(layoutParams);

                    AppCompatButton okButton = successDialog.findViewById(R.id.okButton);
                    okButton.setOnClickListener(v -> {
                        successDialog.dismiss();
                        finish();
                    });
                } else {
                    Toast.makeText(this, "Cannot Cancel, Booking Does not Exist.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in success dialog flow: " + e.getMessage(), e);
                Toast.makeText(this, "Something went wrong", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        try {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Log.e(TAG, "User is null on resume");
                return;
            }

            String userId = currentUser.getUid();
            paymentMethodManager.fetchPaymentMethods(userId, new PaymentMethodManager.PaymentMethodDataChangeListener() {
                @Override
                public void onPaymentMethodDataChanged(List<PaymentMethod> newPaymentMethods) {
                    try {
                        paymentMethods.clear();
                        paymentMethods.addAll(newPaymentMethods);
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        Log.e(TAG, "Error updating payment methods: " + e.getMessage(), e);
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in onResume: " + e.getMessage(), e);
        }
    }
}
