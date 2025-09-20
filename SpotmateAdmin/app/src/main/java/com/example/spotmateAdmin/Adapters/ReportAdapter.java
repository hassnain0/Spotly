package com.example.spotmateAdmin.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.spotmateAdmin.R;
import com.example.spotmateAdmin.models.Report;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private List<Report> reportList;

    public ReportAdapter(List<Report> reportList) {
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report report = reportList.get(position);

        holder.tvSpotName.setText("Spot: " + report.getSpotName());
        holder.tvLotName.setText("Lot: " + report.getLotName());
        holder.tvDescription.setText("Issue: " + report.getDescription());

        // Format timestamp to readable date
        Date date = new Date(report.getTimestamp());
        DateFormat format = new SimpleDateFormat("dd MMM yyyy HH:mm", Locale.getDefault());
        holder.tvTimestamp.setText("Reported: " + format.format(date));
    }


    @Override
    public int getItemCount() {
        return reportList.size();
    }

    static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvSpotName, tvLotName, tvDescription, tvTimestamp;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSpotName = itemView.findViewById(R.id.tvSpotName);
            tvLotName = itemView.findViewById(R.id.tvLotName);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}
