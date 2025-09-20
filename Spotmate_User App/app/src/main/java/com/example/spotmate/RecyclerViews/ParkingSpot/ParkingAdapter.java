package com.example.spotmate.RecyclerViews.ParkingSpot;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmate.R;
import com.example.spotmate.RecyclerViews.ItemVehicle.VehicleAdapter;
import com.example.spotmate.models.Vehicle;

import java.util.List;

public class ParkingAdapter extends RecyclerView.Adapter<ParkingAdapter.ViewHolder> {

    Context context;

    public ParkingAdapter(Context context) {

        this.context = context;
    }

    @NonNull
    @Override
    public ParkingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_parking, parent, false);
        return new ParkingAdapter.ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(@NonNull ParkingAdapter.ViewHolder holder, int position) {

        if (position % 3 == 0) {
            holder.track.setVisibility(View.VISIBLE);
        }
        else {
            holder.track.setVisibility(View.GONE);
        }

    }
//@Override
//public void onBindViewHolder(@NonNull ParkingAdapter.ViewHolder holder, int position) {
//    if (position == 6) { // This is the middle position
//        // Hide the car view
//        holder.track.setVisibility(View.INVISIBLE);
//        // Set height to represent the road
//        holder.itemView.getLayoutParams().height =1200;
//        holder.itemView.requestLayout();
//    } else {
//        // Show the car and set its details
//        holder.track.setVisibility(View.VISIBLE);
//        // Reset the height
//        holder.itemView.getLayoutParams().height = ViewGroup.LayoutParams.WRAP_CONTENT;
//        holder.itemView.requestLayout();
//        // Set car details...
//    }
//}



    @Override
    public int getItemCount() {
        return 18;
    }


    class ViewHolder extends RecyclerView.ViewHolder {

        LinearLayout track;

        ViewHolder(View itemView) {
            super(itemView);
            track = itemView.findViewById(R.id.trackLL);
        }
    }
}