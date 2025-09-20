package com.example.spotmateAdmin.Activities._5_Profile;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

//import com.example.spotmate.Activities._2_Home.Act_16_Add_New_Vehicle;
////import com.example.spotmate.Activities._2_Home.Act_19_Select_Payment_Method;
////import com.example.spotmate.databinding.ActivityBottomNavProfileBinding;
////import com.example.spotmate.models.User;
////import com.example.spotmate.utils.BookingUtils;
import com.example.spotmateAdmin.databinding.ActivityBottomNavProfileBinding;
import com.example.spotmateAdmin.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

public class Act__Profile_Fragment extends Fragment {


    private ActivityBottomNavProfileBinding binding;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    public Act__Profile_Fragment(){
        // require a empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = ActivityBottomNavProfileBinding.inflate(inflater, container, false);
        View view = binding.getRoot();


        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();



        // Set click listeners
//        binding.editProfileTextView.setOnClickListener(v -> {
//            Intent intent = new Intent(getActivity(), Act___Edit_Profile.class);
//            startActivity(intent);
//        });




        binding.logoutTextview.setOnClickListener(v -> {

            Act__Logout_BottomSheet bottomSheet = new Act__Logout_BottomSheet();
            bottomSheet.show(getParentFragmentManager(), bottomSheet.getTag());
        });


        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            mDatabase.child("users").child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    User currentUser = dataSnapshot.getValue(User.class);
                    if (currentUser != null) {
                        String name = currentUser.firstName + " " + currentUser.lastName;
                        String email = currentUser.email;
                        String profileImageUrl = currentUser.profileImage;

                        binding.name.setText(name);
                        binding.emailTextView.setText(email);
                        // Load profile image using Glide
                        System.out.println("url "+ profileImageUrl);
                        System.out.println("user"+ currentUser);
                        // Load profile image using Picasso
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Picasso.get()
                                    .load(profileImageUrl)
                                    .networkPolicy(NetworkPolicy.OFFLINE) // Try to load the image from the cache
                                    .into(binding.profileImage, new Callback() {
                                        @Override
                                        public void onSuccess() {
                                            // Image was loaded from cache
                                        }

                                        @Override
                                        public void onError(Exception e) {
                                            // Try again online, if cache loading failed
                                            Picasso.get()
                                                    .load(profileImageUrl)
                                                    .into(binding.profileImage);
                                        }
                                    });
                        }

                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Toast.makeText(getActivity(), "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            });
        }


        return view;
    }
    private void handleEditProfile() {

    }


    private void handleAddPaymentMethods() {
        // Logic for Add Payment Methods
        Toast.makeText(getContext(), "Add Payment Methods Clicked", Toast.LENGTH_SHORT).show();
    }

    private void handleHelpCenter() {
        // Logic for Help Center
        Toast.makeText(getContext(), "Help Center Clicked", Toast.LENGTH_SHORT).show();
    }



}
