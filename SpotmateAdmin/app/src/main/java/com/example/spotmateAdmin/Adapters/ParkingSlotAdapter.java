package com.example.spotmateAdmin.Adapters;


import android.content.Context;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmateAdmin.R;

import java.util.List;

public class ParkingSlotAdapter extends RecyclerView.Adapter<ParkingSlotAdapter.ParkingSlotViewHolder> {

    private List<String> parkingSlots;
    private LayoutInflater inflater;

    public ParkingSlotAdapter(Context context, List<String> parkingSlots) {
        this.parkingSlots = parkingSlots;
        this.inflater = LayoutInflater.from(context);
    }

    @NonNull
    @Override
    public ParkingSlotViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = inflater.inflate(R.layout.item_parking_slot, parent, false);
        return new ParkingSlotViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ParkingSlotViewHolder holder, int position) {
        String slotName = parkingSlots.get(position);
        holder.editTextSlotName.removeTextChangedListener(holder.textWatcher);  // Remove existing TextWatcher
        holder.editTextSlotName.setText(slotName);

        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                parkingSlots.set(position, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };
        holder.editTextSlotName.addTextChangedListener(holder.textWatcher);  // Add new TextWatcher
    }

    @Override
    public int getItemCount() {
        return parkingSlots.size();
    }

    class ParkingSlotViewHolder extends RecyclerView.ViewHolder {
        EditText editTextSlotName;
        TextWatcher textWatcher;

        ParkingSlotViewHolder(View itemView) {
            super(itemView);
            editTextSlotName = itemView.findViewById(R.id.editTextSlotName);
        }
    }

}
