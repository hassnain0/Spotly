package com.example.spotmateAdmin.Adapters;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.spotmateAdmin.databinding.ItemSavedBinding;
import com.example.spotmateAdmin.models.ParkingLot;
import java.util.List;
public class ParkingLotAdapter extends RecyclerView.Adapter<ParkingLotAdapter.ViewHolder> {

    private List<ParkingLot> parkingLots;
    private LayoutInflater inflater;

    public ParkingLotAdapter(Context context, List<ParkingLot> parkingLots) {
        this.inflater = LayoutInflater.from(context);
        this.parkingLots = parkingLots;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSavedBinding binding = ItemSavedBinding.inflate(inflater, parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ParkingLot parkingLot = parkingLots.get(position);
        holder.binding.locationName.setText(parkingLot.getName());
        holder.binding.parkingLotAddress.setText(parkingLot.getAddress());

        holder.binding.slotsCount.setText("Total Spots: " + (parkingLot.getAvailableCount() + parkingLot.getOccupiedCount()));
        holder.binding.availableCount.setText("Available Spots: " + parkingLot.getAvailableCount());
        holder.binding.occupiedCount.setText("Occupied Spots: " + parkingLot.getOccupiedCount());
         // replace with your ImageView ID

        // Inside ViewHolder class
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onParkingLotClick(parkingLot);
            }
        });
    }
    public interface ParkingLotClickListener {
        void onParkingLotClick(ParkingLot parkingLot);
    }

    private ParkingLotClickListener listener;

    public void setParkingLotClickListener(ParkingLotClickListener listener) {
        this.listener = listener;
    }



    @Override
    public int getItemCount() {
        return parkingLots.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemSavedBinding binding;

        public ViewHolder(ItemSavedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    // Method to update the list in adapter
    public void updateList(List<ParkingLot> newList) {
        this.parkingLots = newList;
        notifyDataSetChanged();
    }

    // Optional: Method to get current parking lots
    public List<ParkingLot> getParkingLots() {
        return this.parkingLots;
    }


}