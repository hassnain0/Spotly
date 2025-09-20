package com.example.spotmate.RecyclerViews.ItemsSaved;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.spotmate.R;
import com.example.spotmate.models.ParkingLot;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.NetworkPolicy;
import com.squareup.picasso.Picasso;

import java.util.List;

public class savedParkingAdapter extends RecyclerView.Adapter<savedParkingAdapter.SavedViewHolder> {

    private List<ParkingLot> savedParkingList;
    private Context context;
    private DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference("ParkingLots");
    String imageUrl;


    public savedParkingAdapter(Context context, List<ParkingLot> savedParkingList) {
        this.context = context;
        this.savedParkingList = savedParkingList;
    }

    // Define the interface
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    private OnItemClickListener listener;

    // Setter for the OnItemClickListener
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public SavedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_saved, parent, false);
        return new SavedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SavedViewHolder holder, int position) {
        int currentPosition = holder.getAdapterPosition();
        if (currentPosition == RecyclerView.NO_POSITION) {
            return; // Position is invalid
        }

        ParkingLot currentParkingLot = savedParkingList.get(currentPosition);
        String parkingLotName = currentParkingLot.getName();

        DatabaseReference parkingLotsRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
        Query query = parkingLotsRef.orderByChild("name").equalTo(parkingLotName);

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    DataSnapshot parkingLotSnapshot = dataSnapshot.getChildren().iterator().next();
                    ParkingLot parkingLot = parkingLotSnapshot.getValue(ParkingLot.class);
                    String key = parkingLotSnapshot.getKey();
                    System.out.println("Parking Lot Key: " + key);



                    if (parkingLotSnapshot.hasChild("isSaved")) {
                        parkingLot.setSaved(parkingLotSnapshot.child("isSaved").getValue(Boolean.class));
                    }
                    imageUrl = parkingLot.getImageUrl();
                    System.out.println("Parking Lot Url: " + imageUrl);







                    // Since all items here are saved, directly set the icon to filled
                    holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled_blue);

                    holder.bookmarkIcon.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            Drawable currentDrawable = holder.bookmarkIcon.getDrawable();
                            Drawable emptyDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_empty_blue);
                            Drawable filledDrawable = ContextCompat.getDrawable(v.getContext(), R.drawable.bookmark_filled_blue);

                            DatabaseReference parkingLotRef = mDatabase.child(parkingLotSnapshot.getKey());

                            if (currentDrawable.getConstantState().equals(emptyDrawable.getConstantState())) {
                                holder.bookmarkIcon.setImageResource(R.drawable.bookmark_filled_blue);

                                // Update the specific parking lot's isSaved attribute to true
                                parkingLotRef.child("isSaved").setValue(true);
                                // Show toast indicating the parking lot was saved
                                Toast.makeText(v.getContext(), "Parking Lot Saved to Bookmarks", Toast.LENGTH_SHORT).show();

                            } else if (currentDrawable.getConstantState().equals(filledDrawable.getConstantState())) {
                                holder.bookmarkIcon.setImageResource(R.drawable.bookmark_empty_blue);

                                // Update the specific parking lot's isSaved attribute to false
                                parkingLotRef.child("isSaved").setValue(false);

                                // Show toast indicating the parking lot was removed
                                Toast.makeText(v.getContext(), "Parking Lot Removed from Bookmarks", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });





                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("FIREBASE_ERROR", databaseError.getMessage());
            }
        });

        ParkingLot parkingLot = savedParkingList.get(position);

        holder.locationName.setText(parkingLot.getName());
        holder.parkingLotAddress.setText(parkingLot.getAddress());





    }

    @Override
    public int getItemCount() {
        return savedParkingList.size();
    }
    // Method to filter the list
    public void filterList(List<ParkingLot> filteredList) {
        savedParkingList = filteredList;
        notifyDataSetChanged();
    }
    class SavedViewHolder extends RecyclerView.ViewHolder {
        TextView locationName, parkingLotAddress;
        ImageView bookmarkIcon;


        public SavedViewHolder(@NonNull View itemView) {
            super(itemView);
            locationName = itemView.findViewById(R.id.location_name);
            parkingLotAddress = itemView.findViewById(R.id.parkingLotAddress);
            bookmarkIcon = itemView.findViewById(R.id.bookmarkIcon);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        int position = getAdapterPosition();
                        if (position != RecyclerView.NO_POSITION) {
                            listener.onItemClick(position);
                        }
                    }
                }
            });
        }
    }

}
