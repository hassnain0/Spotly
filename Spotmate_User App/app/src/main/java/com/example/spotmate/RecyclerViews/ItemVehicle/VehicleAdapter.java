package com.example.spotmate.RecyclerViews.ItemVehicle;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.spotmate.R;
import com.example.spotmate.models.Vehicle;

import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.ViewHolder> {
    private List<Vehicle> vehicles;
    private Context context;
    private int selectedItem = -1;

    public VehicleAdapter(List<Vehicle> vehicles, Context context) {
        this.vehicles = vehicles;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_vehicle, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Vehicle vehicle = vehicles.get(position);

        // Set the ImageView based on whether the position is even or odd
        int drawableRes = (position % 2 == 0) ? R.drawable.carselect1 : R.drawable.carselect2;
        holder.icon.setImageResource(drawableRes);
        holder.name.setText(vehicle.getName());
        holder.number.setText(vehicle.getNumber());
        holder.radioButton.setChecked(position == selectedItem);
        holder.itemView.setSelected(position == selectedItem);
    }
    public void updateVehicles(List<Vehicle> newVehicles) {
        this.vehicles = newVehicles;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }
    public int getSelectedItem() {
        return selectedItem;
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;
        TextView number;
        RadioButton radioButton;
        RelativeLayout itemView;

        ViewHolder(View itemView) {
            super(itemView);
            this.itemView = (RelativeLayout) itemView;
            icon = itemView.findViewById(R.id.car_icon);
            name = itemView.findViewById(R.id.car_name);
            number = itemView.findViewById(R.id.car_number);
            radioButton = itemView.findViewById(R.id.radio_button);
            radioButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedItem = getAdapterPosition();
                    notifyDataSetChanged();
                }
            });

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedItem = getAdapterPosition();
                    notifyDataSetChanged();
                }
            });

        }
    }
}
