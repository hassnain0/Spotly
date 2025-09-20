package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodAdapter;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodManager;
import com.example.spotmate.databinding.Activity19SelectPaymentMethodBinding;
import com.example.spotmate.databinding.Activity25ExtendParkingTimeBinding;
import com.example.spotmate.models.PaymentMethod;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Act_25_Extend_Parking_Time extends AppCompatActivity {

    Activity25ExtendParkingTimeBinding binding;
    private PaymentMethodAdapter adapter;
    private List<PaymentMethod> paymentMethods= new ArrayList<>();
    private PaymentMethodManager paymentMethodManager;
    double costPerHour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity25ExtendParkingTimeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        init();
        onclickListeners();

    }

    private void init()
    {
        binding.recyclerView.setHasFixedSize(true);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentMethodAdapter(paymentMethods, this);
        binding.recyclerView.setAdapter(adapter);
        paymentMethodManager = PaymentMethodManager.getInstance();



        // Inside onCreate or init method, add a listener to the SeekBar:
        binding.durationSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateUI(costPerHour, progress); // +1 because SeekBar starts from 0
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

    }
    private void onclickListeners()
    {
        // Click listeners
        binding.ivBackIcon.setOnClickListener(view -> finish()); // Back button click


        binding.ConfirmButton.setOnClickListener(v -> {
            if (adapter.getSelectedItem() == -1) {
                Toast.makeText(this, "Select a payment method", Toast.LENGTH_SHORT).show();
            } else {
                PaymentMethod selectedMethod = paymentMethods.get(adapter.getSelectedItem());
                int additionalHours = binding.durationSeekBar.getProgress();
                double additionalCost = costPerHour * additionalHours;
                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                String bookingId = getIntent().getStringExtra("bookingId");

                // Update Firebase data
                DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId).child(bookingId);
                bookingRef.child("totalCost").setValue(ServerValue.increment(additionalCost));
                bookingRef.child("duration").setValue(ServerValue.increment(additionalHours));
                bookingRef.child("endTime").setValue(ServerValue.increment(additionalHours * 3600 * 1000)); // Assuming each hour is 3600 seconds and converting to milliseconds

//

                finish();
            }
        });


    }

    @Override
    protected void onResume() {
        super.onResume();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String bookingId = getIntent().getStringExtra("bookingId");
        fetchBookingDetails(bookingId); // Fetch booking details

        paymentMethodManager.fetchPaymentMethods(userId, new PaymentMethodManager.PaymentMethodDataChangeListener() {
            @Override
            public void onPaymentMethodDataChanged(List<PaymentMethod> newPaymentMethods) {
                paymentMethods.clear();
                paymentMethods.addAll(newPaymentMethods);
                adapter.notifyDataSetChanged();
            }
        });
    }


    private void fetchBookingDetails(String bookingId) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference bookingRef = FirebaseDatabase.getInstance().getReference("OnGoingBooking").child(userId).child(bookingId);
        bookingRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    long duration = dataSnapshot.child("duration").getValue(Long.class);
                    double totalCost = dataSnapshot.child("totalCost").getValue(Double.class);
                    costPerHour = totalCost / duration;

                    // Set the initial values
                    updateUI(costPerHour, 1); // Assuming 1 hour as the initial value
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle errors here
            }
        });
    }

    private void updateUI(double costPerHour, int hours) {
        double totalCost = costPerHour * hours;
        binding.price.setText("PKR " + String.format("%.2f", totalCost));
        binding.time.setText("/" + hours + " hours");
    }


}
