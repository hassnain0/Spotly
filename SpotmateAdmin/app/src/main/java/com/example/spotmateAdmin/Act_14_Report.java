package com.example.spotmateAdmin;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmateAdmin.Adapters.ReportAdapter;
import com.example.spotmateAdmin.R;
import com.example.spotmateAdmin.models.Report;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class Act_14_Report extends Fragment {

    private RecyclerView reportsRecyclerView;
    private ReportAdapter adapter;
    private List<Report> reportList = new ArrayList<>();
    private DatabaseReference reportsRef;
    private String adminId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_reports, container, false);

        reportsRecyclerView = view.findViewById(R.id.reportsRecyclerView);
        reportsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ReportAdapter(reportList);
        reportsRecyclerView.setAdapter(adapter);

        adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        reportsRef = FirebaseDatabase.getInstance().getReference("Reports");

        loadReports();

        return view;
    }

    private void loadReports() {
        Log.d("AdminId_Debug", "Current Admin UID: " + adminId);

        reportsRef.orderByChild("adminId").equalTo("Oa2NcYVLHcVGnzoPahIhBUYwsCn1")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        reportList.clear();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Report report = ds.getValue(Report.class);
                            if (report != null) {
                                reportList.add(report);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("DataBase Error Occus", "onCancelled: "+reportList );
                    }
                });
    }
}
