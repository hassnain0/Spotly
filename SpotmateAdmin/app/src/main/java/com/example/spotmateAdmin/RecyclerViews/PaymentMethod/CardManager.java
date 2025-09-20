package com.example.spotmateAdmin.RecyclerViews.PaymentMethod;

import com.example.spotmateAdmin.R;

import java.util.ArrayList;
import java.util.List;

public class CardManager {
    private static CardManager instance = null;
    private final List<PaymentMethod> paymentMethods;

    private CardManager() {
        paymentMethods = new ArrayList<>();
        // add default payment methods
        paymentMethods.add(new PaymentMethod(R.drawable.icons8_paypal_48, "Paypal"));
        paymentMethods.add(new PaymentMethod(R.drawable.icons8_google_pay_india_48, "Google Pay"));
        paymentMethods.add(new PaymentMethod(R.drawable.icons8_apple_pay_48, "Apple Pay"));
    }

    public static CardManager getInstance() {
        if (instance == null) {
            instance = new CardManager();
        }
        return instance;
    }
    public List<PaymentMethod> getCards() {
        return paymentMethods;
    }
    public List<PaymentMethod> getPaymentMethods() {
        return paymentMethods;
    }

    public void addPaymentMethod(PaymentMethod paymentMethod) {
        paymentMethods.add(paymentMethod);
    }
}
