package com.example.spotmate.Activities.Report;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.spotmate.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class ReportFragment extends Fragment {

    private EditText etParkingSpotName, etParkingLot, etDescription;
    private Button btnSubmitReport;
    private DatabaseReference reportsRef;

    public ReportFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        // Inflate layout
        View view = inflater.inflate(R.layout.activity_report, container, false);

        etParkingSpotName = view.findViewById(R.id.et_parking_spot_name);
        etParkingLot = view.findViewById(R.id.et_parking_lot);
        etDescription = view.findViewById(R.id.et_description);
        btnSubmitReport = view.findViewById(R.id.btn_submit_report);

        reportsRef = FirebaseDatabase.getInstance().getReference("Reports");

        btnSubmitReport.setOnClickListener(v -> submitReport());

        return view;
    }

    private void submitReport() {
        String spotName = etParkingSpotName.getText().toString().trim();
        String lotName = etParkingLot.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(spotName) || TextUtils.isEmpty(lotName) || TextUtils.isEmpty(description)) {
            Toast.makeText(getContext(), "All fields required", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔑 Fetch adminId from ParkingSlots node
        DatabaseReference slotsRef = FirebaseDatabase.getInstance().getReference("ParkingSlots").child(lotName);
        slotsRef.orderByChild("slotName").equalTo(spotName).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult().exists()) {
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    String adminId = snapshot.child("adminId").getValue(String.class);

                    DatabaseReference reportsRef = FirebaseDatabase.getInstance().getReference("Reports");
                    String reportId = reportsRef.push().getKey();

                    HashMap<String, Object> report = new HashMap<>();
                    report.put("reportId", reportId);
                    report.put("spotName", spotName);
                    report.put("lotName", lotName);
                    report.put("description", description);
                    report.put("timestamp", System.currentTimeMillis());
                    report.put("adminId", adminId); // 🔑 link report to admin

                    reportsRef.child(reportId).setValue(report)
                            .addOnSuccessListener(aVoid ->
                                    Toast.makeText(getContext(), "Report Submitted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        });
    }

}
