package com.example.spotmateAdmin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class Act_7_Confirmation extends BottomSheetDialogFragment {
    private static final int REQUEST_CODE_ADD_PARKING = 1234;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity7_confirmation, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        view.findViewById(R.id.cancelButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onCancelListener != null) {
                    onCancelListener.onCancel();
                }
                dismiss();  // Dismiss the bottom sheet
            }
        });
        view.findViewById(R.id.confirmButton).setOnClickListener(v -> {
            double latitude = getArguments().getDouble("LATITUDE");
            double longitude = getArguments().getDouble("LONGITUDE");

            Intent intent = new Intent(getContext(), Act_8_Add_ParkingLot.class);
            intent.putExtra("LATITUDE", latitude);
            intent.putExtra("LONGITUDE", longitude);
            startActivityForResult(intent, REQUEST_CODE_ADD_PARKING);
        });


    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_ADD_PARKING && resultCode == Activity.RESULT_OK) {
            // Dismiss the bottom sheet when returning from Act_8 after adding parking lot details.
            dismiss();
        }
    }

    public interface OnCancelListener {
        void onCancel();
    }
    private OnCancelListener onCancelListener;

    public void setOnCancelListener(OnCancelListener listener) {
        this.onCancelListener = listener;
    }

}