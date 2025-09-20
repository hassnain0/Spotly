package com.example.spotmate.RecyclerViews.ParkingSpot;

import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmate.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ParkingSpotAdapter extends RecyclerView.Adapter<ParkingSpotAdapter.ParkingSpotViewHolder> {
    private List<Map<String, String>> parkingSpots = new ArrayList<>();
    private int currentlySelectedPosition = -1;  // Track the selected spot

    @Override
    public int getItemCount() {
        return parkingSpots.size();
    }

    @Override
    public ParkingSpotViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View parkingSpotView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_parking_spot, parent, false);
        return new ParkingSpotViewHolder(parkingSpotView);
    }

    @Override
    public void onBindViewHolder(@NonNull ParkingSpotViewHolder holder, int position) {
        Map<String, String> spotData = parkingSpots.get(position);
        String spotName = spotData.get("slotName");
        String status = spotData.get("status");

        holder.parkingSpotButton.setText(spotName);

        // Apply colors based on status
        if ("selected".equals(status)) {
            holder.parkingSpotButton.setBackgroundResource(R.drawable.parking_btn2); // <-- create drawable for selected
            holder.parkingSpotButton.setTextColor(Color.WHITE);
        } else {
            holder.parkingSpotButton.setBackgroundResource(R.drawable.parking_btn); // default
            holder.parkingSpotButton.setTextColor(Color.BLUE);
        }

        holder.parkingSpotButton.setVisibility(View.VISIBLE);
        holder.parkingSpotButton.setEnabled(true);

        holder.parkingSpotButton.setOnClickListener(v -> {
            // Reset previous selection
            if (currentlySelectedPosition != -1) {
                parkingSpots.get(currentlySelectedPosition).put("status", "available");
            }

            // Mark this as selected
            spotData.put("status", "selected");
            currentlySelectedPosition = position;

            String selectedSlotName = spotData.get("slotName");
            String selectedSlotId = getSpotIdByName(selectedSlotName);

            notifyDataSetChanged();

            Log.d("SelectedSpot", "Selected Parking Spot ID: " + selectedSlotId);
        });
    }

    public void setParkingSpots(List<Map<String, String>> parkingSpots) {
        List<Map<String, String>> availableSpots = new ArrayList<>();
        for (Map<String, String> spot : parkingSpots) {
            if ("available".equals(spot.get("status"))) {
                availableSpots.add(spot);
            }
        }
        this.parkingSpots = availableSpots;
        notifyDataSetChanged();
    }

    public class ParkingSpotViewHolder extends RecyclerView.ViewHolder {
        public AppCompatButton parkingSpotButton;

        public ParkingSpotViewHolder(@NonNull View itemView) {
            super(itemView);
            parkingSpotButton = itemView.findViewById(R.id.parkingSpotButton);
        }
    }

    public List<Map<String, String>> getParkingSpots() {
        return parkingSpots;
    }

    public String getSelectedSlotId() {
        for (Map<String, String> spotData : parkingSpots) {
            if ("selected".equals(spotData.get("status"))) {
                return spotData.get("id");
            }
        }
        return null;
    }

    private String getSpotIdByName(String spotName) {
        for (Map<String, String> spotData : parkingSpots) {
            if (spotName.equals(spotData.get("slotName"))) {
                return spotData.get("id");
            }
        }
        return null;
    }
}
