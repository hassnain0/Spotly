package com.example.spotmate.Activities._2_Home;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodManager;
import com.example.spotmate.databinding.Activity19SelectPaymentMethodBinding;
import com.example.spotmate.models.PaymentMethod;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodAdapter;
import com.google.firebase.auth.FirebaseAuth;


import java.util.ArrayList;
import java.util.List;

public class Act_19_Select_Payment_Method extends AppCompatActivity {
    Activity19SelectPaymentMethodBinding binding;
    private PaymentMethodAdapter adapter;
    private List<PaymentMethod> paymentMethods= new ArrayList<>();
    private PaymentMethodManager paymentMethodManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity19SelectPaymentMethodBinding.inflate(getLayoutInflater());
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

    }
    private void onclickListeners()
    {
        // Click listeners
        binding.ivBackIcon.setOnClickListener(view -> finish()); // Back button click
        binding.addNewCardButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, Act_20_New_Card.class);
            startActivity(intent);
        });

        String prevActivity = getIntent().getStringExtra("prevActivity");

        if ("ONE".equals(prevActivity)) {
            binding.continueButton.setVisibility(View.GONE);
        } else {
            binding.continueButton.setOnClickListener(v -> {

                if (adapter.getSelectedItem() == -1) {
                    Toast.makeText(this, "Select a payment method", Toast.LENGTH_SHORT).show();
                } else {
                    PaymentMethod selectedMethod = paymentMethods.get(adapter.getSelectedItem());
                    if (getIntent() != null) {
                        Intent outgoingIntent = new Intent(this, Act_21_Review_Summary.class);
                        // Only pass the selected car's ID and the parking lot ID to the next activity
                        outgoingIntent.putExtra("selectedPaymentMethodId", selectedMethod.getId());
                        outgoingIntent.putExtra("bookingId", getIntent().getStringExtra("bookingId"));
                        startActivity(outgoingIntent);
                    }
                }
            });
        }


    }

    @Override
    protected void onResume() {
        super.onResume();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        paymentMethodManager.fetchPaymentMethods(userId, new PaymentMethodManager.PaymentMethodDataChangeListener()
        {
            @Override
            public void onPaymentMethodDataChanged(List<PaymentMethod> newPaymentMethods) {
                paymentMethods.clear();
                paymentMethods.addAll(newPaymentMethods);
                adapter.notifyDataSetChanged();
            }
        });
    }
}
