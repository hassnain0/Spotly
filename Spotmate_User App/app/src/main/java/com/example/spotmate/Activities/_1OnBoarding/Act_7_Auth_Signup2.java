package com.example.spotmate.Activities._1OnBoarding;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity7AuthSignupBinding;

import java.util.regex.Pattern;

public class Act_7_Auth_Signup2 extends AppCompatActivity {
    private Activity7AuthSignupBinding binding;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity7AuthSignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        init();



        View.OnTouchListener passwordToggleTouchListener = new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (v instanceof EditText) {
                    EditText currentEditText = (EditText) v;
                    final int DRAWABLE_RIGHT = 2;
                    Drawable rightDrawable = currentEditText.getCompoundDrawables()[DRAWABLE_RIGHT];
                    if (rightDrawable != null) {
                        // Get the start boundary for the drawable touch
                        float drawableStartBoundary = currentEditText.getRight() - rightDrawable.getBounds().width() - 50; // Subtracting 50 for a more generous touch area

                        if (event.getAction() == MotionEvent.ACTION_UP && event.getRawX() >= drawableStartBoundary) {
                            togglePasswordVisibility(currentEditText);
                            // Also toggle for the other EditText
                            if (v.getId() == binding.password.getId()) {
                                togglePasswordVisibility(binding.repeatPassword);
                            } else {
                                togglePasswordVisibility(binding.password);
                            }
                            return true;
                        }
                    }
                }
                return false;
            }
        };


        binding.password.setOnTouchListener(passwordToggleTouchListener);

        // Add TextWatcher to the password EditText
        binding.password.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validatePassword(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        // For confirmation password validation
        binding.repeatPassword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Not used
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateConfirmPassword(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
    private void init() {
        clickListeners();
    }
    private void clickListeners() {
        // Set onClickListener on back button
        binding.ivBackIcon.setOnClickListener(view -> {
//            startActivity(new Intent(Act_7_Auth_Signup2.this, Act_6_Auth_Choose1.class));
            onBackPressed();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
        // Set the onClick listener for the Next button
        binding.signinTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_7_Auth_Signup2.this, Act_9_Auth_Login3.class);
                startActivity(intent);
            }
        });
        // Set the onClick listener for the Next button
        binding.signupButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = binding.email.getText().toString().trim();
                String password = binding.password.getText().toString().trim();
                String confirmPassword = binding.repeatPassword.getText().toString().trim();

                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(Act_7_Auth_Signup2.this, "Please Enter a Valid Email", Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirmPassword)) {
                    Toast.makeText(Act_7_Auth_Signup2.this, "Passwords Do Not Match", Toast.LENGTH_SHORT).show();
                } else if (!Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=]).{8,}$").matcher(password).matches()) {
                    Toast.makeText(Act_7_Auth_Signup2.this, "Password must be at least 8 characters long, include at least one number, one alphabet, and one special character", Toast.LENGTH_LONG).show();
                } else {
                    Intent intent = new Intent(Act_7_Auth_Signup2.this, Act_8_Auth_Fill_Profile.class);
                    intent.putExtra("email", email);
                    intent.putExtra("password", password);
                    startActivity(intent);
               }
            }
        });
        // Set the onClick listener for the Next button
        binding.facebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_7_Auth_Signup2.this, "Login with Facebook API Not Given", Toast.LENGTH_SHORT).show();
            }
        });
        // Set the onClick listener for the Next button
        binding.gmailButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_7_Auth_Signup2.this, "Login with Gmail API Not Given", Toast.LENGTH_SHORT).show();

            }
        });
        // Set the onClick listener for the Next button
        binding.appleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_7_Auth_Signup2.this, "Login with Apple API Not Given", Toast.LENGTH_SHORT).show();

            }
        });
    }


    private void validatePassword(String password) {
        if (!Pattern.compile("^(?=.*[0-9])(?=.*[a-zA-Z])(?=.*[@#$%^&+=]).{8,}$").matcher(password).matches()) {
            binding.password.setError("Password must be at least 8 characters long, include at least one number, one alphabet, and one special character");
        } else {
            binding.password.setError(null);  // Clear the error
        }
    }

    private void togglePasswordVisibility(EditText editText) {
        Typeface currentTypeface = editText.getTypeface();  // Save the current Typeface

        if (editText.getInputType() == (InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_CLASS_TEXT)) {
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else {
            editText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_CLASS_TEXT);
        }

        editText.setTypeface(currentTypeface);  // Set the Typeface again
        editText.setSelection(editText.getText().length());
    }


    private void validateConfirmPassword(String confirmPassword) {
        String originalPassword = binding.password.getText().toString();
        if (!originalPassword.equals(confirmPassword)) {
            binding.repeatPassword.setError("Passwords Do Not Match");
        } else {
            binding.repeatPassword.setError(null);  // Clear the error
        }
    }
}