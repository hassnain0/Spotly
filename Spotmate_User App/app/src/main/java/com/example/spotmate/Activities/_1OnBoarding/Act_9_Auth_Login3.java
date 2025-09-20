package com.example.spotmate.Activities._1OnBoarding;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.example.spotmate.Activities._2_Home.Act_11_Bottom_Navbar;
import com.example.spotmate.R;
import com.example.spotmate.databinding.Activity9AuthLoginBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Act_9_Auth_Login3 extends AppCompatActivity {
    private FirebaseAuth mAuth;
    ProgressDialog dialog;
    private Activity9AuthLoginBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = Activity9AuthLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        init();


    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(Act_9_Auth_Login3.this, Act_6_Auth_Choose1.class));
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    private void init() {
        dialog = new ProgressDialog(Act_9_Auth_Login3.this);
        dialog.setMessage("Please wait");
        dialog.setCancelable(false);

        clickListeners();
    }

    private void clickListeners() {

        findViewById(R.id.iv_backIcon).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        // Set the onClick listener for the Next button
        binding.signinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = binding.email.getText().toString();
                String password = binding.password.getText().toString();
                dialog.show();
                loginUser(email, password);
            }
        });

        // Set the onClick listener for the Next button
        binding.signupTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the Onboarding2 activity
                Intent intent = new Intent(Act_9_Auth_Login3.this, Act_7_Auth_Signup2.class);
                startActivity(intent);
            }
        });

        // Set the onClick listener for the Next button
        binding.facebookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_9_Auth_Login3.this, "Login with Facebook API Not Given", Toast.LENGTH_SHORT).show();
            }
        });
        // Set the onClick listener for the Next button
        binding.gmailButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_9_Auth_Login3.this, "Login with Gmail API Not Given", Toast.LENGTH_SHORT).show();

            }
        });
        // Set the onClick listener for the Next button
        binding.appleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(Act_9_Auth_Login3.this, "Login with Apple API Not Given", Toast.LENGTH_SHORT).show();

            }
        });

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

                            return true;
                        }
                    }
                }
                return false;
            }
        };

        binding.password.setOnTouchListener(passwordToggleTouchListener);



    }

    private void loginUser(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(Act_9_Auth_Login3.this, "Please enter email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(Act_9_Auth_Login3.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            Toast.makeText(Act_9_Auth_Login3.this, "Please enter password", Toast.LENGTH_SHORT).show();
            return;
        }
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            dialog.dismiss();
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user.isEmailVerified()) {
                                Intent intent = new Intent(Act_9_Auth_Login3.this, Act_11_Bottom_Navbar.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(Act_9_Auth_Login3.this, "Please verify your email address", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            dialog.dismiss();
                            Toast.makeText(Act_9_Auth_Login3.this, "Authentication Failed.", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
    private void togglePasswordVisibility(EditText editText) {
        Typeface currentTypeface = editText.getTypeface();  // Save the current Typeface
        if (editText.getInputType() == (InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_CLASS_TEXT)) {
            editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else {
            editText.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD | InputType.TYPE_CLASS_TEXT);
        }
        editText.setTypeface(currentTypeface);  // Set the Typeface again to maintain the font
        editText.setSelection(editText.getText().length());
    }


}