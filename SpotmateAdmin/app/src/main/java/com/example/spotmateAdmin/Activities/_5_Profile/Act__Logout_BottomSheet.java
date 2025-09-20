package com.example.spotmateAdmin.Activities._5_Profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.spotmateAdmin.Act_2_Auth_Choose;
import com.example.spotmateAdmin.R;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.auth.FirebaseAuth;

public class Act__Logout_BottomSheet extends BottomSheetDialogFragment {
    private FirebaseAuth mAuth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity__bottom_sheet_logout, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mAuth = FirebaseAuth.getInstance();

        view.findViewById(R.id.cancelButton).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.confirmLogoutButton).setOnClickListener(v -> {
            mAuth.signOut();
            // Redirect to Login screen
            Intent intent = new Intent(getActivity(), Act_2_Auth_Choose.class);
            startActivity(intent);
            getActivity().finish();
            dismiss();
        });
    }
}
