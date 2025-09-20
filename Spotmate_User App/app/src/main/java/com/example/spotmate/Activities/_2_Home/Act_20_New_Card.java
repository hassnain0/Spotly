package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.RecyclerViews.PaymentMethod.PaymentMethodManager;
import com.example.spotmate.databinding.Activity20NewCardBinding;
import com.example.spotmate.models.PaymentMethod;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Act_20_New_Card extends AppCompatActivity {

    Activity20NewCardBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity20NewCardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());




        findViewById(R.id.addCardButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String bankName=binding.bankName.getText().toString();
                String cardHolderName = binding.cardHolderName.getText().toString();
                String cardNumber = binding.cardNumber.getText().toString();
                String cardExpirationDate = binding.cardExpirationDate.getText().toString();
                String cardCVC = binding.cardCVC.getText().toString();

                if (bankName.isEmpty()) {
                    binding.bankName.setError("Please enter card holder name");
                    return;
                }
                if (cardHolderName.isEmpty()) {
                    binding.cardHolderName.setError("Please enter card holder name");
                    return;
                }

                // Validate card number - should be 16 digits
                if (cardNumber.isEmpty() || cardNumber.length() != 16) {
                    binding.cardNumber.setError("Please enter a valid 16-digit card number");
                    return;
                }
                // Validate card expiration date format
                if (cardExpirationDate.isEmpty() || !cardExpirationDate.matches("(0[1-9]|1[0-2])/[0-9]{2}")) {
                    binding.cardExpirationDate.setError("Invalid date format. Use mm/yy");
                    return;
                }

                // Validate card CVC - should not be more than 3 digits
                if (cardCVC.isEmpty() || cardCVC.length() > 3) {
                    binding.cardCVC.setError("Invalid CVC. Enter a valid 3-digit CVC");
                    return;
                }



                if (cardCVC.isEmpty()) {
                    binding.cardCVC.setError("Please enter CVC");
                    return;
                }
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                if (user != null) {
                    String userId = user.getUid();
                    // Create a new PaymentMethod object with the card details
                    PaymentMethod paymentMethod = new PaymentMethod(
                            R.drawable.credit_card, // Set the appropriate icon
                            bankName,
                            userId,
                            cardHolderName,
                            cardNumber,
                            cardExpirationDate,
                            cardCVC
                    );

                    // Reference the "PaymentMethods" node in Firebase
                    DatabaseReference paymentMethodsRef = FirebaseDatabase.getInstance().getReference("PaymentMethods");

                    // Push the PaymentMethod object to Firebase
                    String paymentMethodId = paymentMethodsRef.push().getKey(); // Generate a unique ID for the payment method
                    paymentMethodsRef.child(paymentMethodId).setValue(paymentMethod);

                    Toast.makeText(Act_20_New_Card.this, "Payment Method Added Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(Act_20_New_Card.this, "Error: User not authenticated!", Toast.LENGTH_SHORT).show();
                }

            }
        });
        // Set onClickListener on the back button
        binding.ivBackIcon.setOnClickListener(view -> {
            finish();  // This will close the current activity
        });
    }
}
