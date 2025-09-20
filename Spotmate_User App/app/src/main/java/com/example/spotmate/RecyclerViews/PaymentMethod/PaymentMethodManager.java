package com.example.spotmate.RecyclerViews.PaymentMethod;

import androidx.annotation.NonNull;

import com.example.spotmate.R;
import com.example.spotmate.RecyclerViews.ItemVehicle.VehicleManager;
import com.example.spotmate.models.PaymentMethod;
import com.example.spotmate.models.Vehicle;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class PaymentMethodManager {
    private static PaymentMethodManager instance = null;
    private final List<PaymentMethod> paymentMethods = new ArrayList<>();
    private final DatabaseReference databaseReference;

    private PaymentMethodManager() {
        databaseReference = FirebaseDatabase.getInstance().getReference("PaymentMethods");
    }

    public static PaymentMethodManager getInstance() {
        if (instance == null) {
            instance = new PaymentMethodManager();
        }
        return instance;
    }
    public void fetchPaymentMethods(String userId, PaymentMethodDataChangeListener listener) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("PaymentMethods");
        databaseReference.orderByChild("userId").equalTo(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<PaymentMethod> newPaymentMethods = new ArrayList<>();
                for (DataSnapshot PaymentMethodSnapShot : dataSnapshot.getChildren()) {
                    PaymentMethod paymentMethod = PaymentMethodSnapShot.getValue(PaymentMethod.class);
                    if (paymentMethod != null) {
                        paymentMethod.setId(PaymentMethodSnapShot.getKey());
                        newPaymentMethods.add(paymentMethod);
                    }
                }
                listener.onPaymentMethodDataChanged(newPaymentMethods);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle error
            }
        });
    }

    public interface PaymentMethodDataChangeListener {
        void onPaymentMethodDataChanged(List<PaymentMethod> newPaymentMethods);
    }


}
