package com.example.spotmate.Activities._2_Home;

import android.Manifest;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.spotmate.R;
import com.example.spotmate.models.ParkingLot;
import com.example.spotmate.utils.BookingUtils;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.GoogleMapOptions;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class Act_12_Home_Maps extends Fragment implements OnMapReadyCallback {
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    View rootView;
    ImageView parkinglotcoverimage;
    // Constants for min and max marker sizes
    private static final int MIN_MARKER_SIZE = 40; // Define your minimum size
    private static final int MAX_MARKER_SIZE = 100; // Define your maximum size

    private static final String TAG = Act_12_Home_Maps.class.getSimpleName();
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BookingUtils.checkAndUpdateBookingStatus();

        rootView = inflater.inflate(R.layout.activity_12_home_maps, container, false);

        SupportMapFragment mapFragment = SupportMapFragment.newInstance(new GoogleMapOptions()
                .mapId(getResources().getString(R.string.cloud_styling_basic_map_id)));
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.mapsFragmentContainer, mapFragment).commit();

        mapFragment.getMapAsync(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        parkinglotcoverimage = rootView.findViewById(R.id.parking_lot_cover_image);
        return rootView;
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        mMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
            if (location != null) {
                LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());

                Marker userMarker = mMap.addMarker(new MarkerOptions()
                        .position(currentLocation)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.sport_car64)) // Remove icon size setting
                        .title("Current Location"));

                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));
            }
        });

        try {

            boolean success = googleMap.setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(
                            getContext(), R.raw.style_json));

            if (!success) {
                Log.e(TAG, "Style parsing failed.");
            }
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "Can't find style. Error: ", e);
        }

        loadParkingLotsFromFirebase();
        setupMarkerClickListener();
    }
    private void loadParkingLotsFromFirebase() {
        DatabaseReference parkingLotsRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
        Log.e(TAG, "loadParkingLotsFromFirebase: ");
        parkingLotsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.hasChildren()) {
                    return;
                }
                for (DataSnapshot parkingLotSnapshot : dataSnapshot.getChildren()) {
                    try {
                        // Try to parse each snapshot into a ParkingLot object
                        ParkingLot parkingLot = parkingLotSnapshot.getValue(ParkingLot.class);

                        // Proceed only if the object is not null
                        if (parkingLot != null) {
                            LatLng location = new LatLng(parkingLot.getLatitude(), parkingLot.getLongitude());
                            Marker marker = mMap.addMarker(new MarkerOptions()
                                    .position(location)
                                    .title(parkingLot.getName())
                                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.signage64)));

                            // Attach the parkingLot object to the marker
                            marker.setTag(parkingLot);
                        }
                    } catch (DatabaseException e) {
                        // Log or handle the error, e.g., skip the malformed entry
                        Log.e("FirebaseParseError", "Failed to parse ParkingLot at " + parkingLotSnapshot.getKey(), e);
                    }
                }

            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
            }
        });
    }
    private void setupMarkerClickListener() {

        mMap.setOnMyLocationButtonClickListener(new GoogleMap.OnMyLocationButtonClickListener() {
            @Override
            public boolean onMyLocationButtonClick() {
                Location location = mMap.getMyLocation();
                if (location != null) {
                    LatLng myLocation = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(myLocation, 16)); // 16 is the desired zoom level
                    return true;
                }
                return false;
            }
        });


        mMap.setOnMarkerClickListener(marker -> {
            // Inside the marker click listener, set the custom marker view
            View customMarkerView = getLayoutInflater().inflate(R.layout.custom_marker_layout, null);
            ImageView markerIconImageView = customMarkerView.findViewById(R.id.marker_icon);

            ParkingLot parkingLot = (ParkingLot) marker.getTag();
            if (marker.getTitle().equals("Current Location")) {
                // Show a toast message when clicking on the user's location marker
                Toast.makeText(getContext(), "This is Your Current Location.", Toast.LENGTH_SHORT).show();
            } else {
                // Clicked on a parking lot marker, fetch details and show on the bottom sheet
                if (parkingLot != null) {
                    String parkingLotName = parkingLot.getName(); // Get the parking lot's name
                    Act_13_Parking_Details_Bottom_Sheet bottomSheet = Act_13_Parking_Details_Bottom_Sheet.newInstance(parkingLotName);
                    bottomSheet.show(getParentFragmentManager(), bottomSheet.getTag());
                }

                // Calculate the marker size based on zoom level
                float zoomLevel = mMap.getCameraPosition().zoom;
                int markerSize = calculateMarkerSize(zoomLevel);

                // Set the drawable with dynamic scaling
                Drawable drawable = getResources().getDrawable(R.drawable.signage64);
                if (drawable != null) {
                    drawable.setBounds(0, 0, markerSize, markerSize);
                    markerIconImageView.setImageDrawable(drawable);
                }
            }

            // Create and set the custom marker
            Bitmap customMarkerBitmap = createCustomMarker(customMarkerView);
            marker.setIcon(BitmapDescriptorFactory.fromBitmap(customMarkerBitmap));

            return false;
        });
    }
    // Calculate marker size inversely proportional to zoom level
    private int calculateMarkerSize(float zoomLevel) {
        // Define a base size for the marker
        int baseMarkerSize = getResources().getDimensionPixelSize(R.dimen.min_marker_size);

        // Calculate the marker size based on the inverse of the zoom level
        int markerSize = (int) (baseMarkerSize / zoomLevel);

        // Ensure the marker size doesn't become too small
        int minMarkerSize = getResources().getDimensionPixelSize(R.dimen.default_marker_size);
        if (markerSize < minMarkerSize) {
            markerSize = minMarkerSize;
        }

        return markerSize;
    }



    // Create a custom marker from a view
    private Bitmap createCustomMarker(View customMarkerView) {
        customMarkerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        customMarkerView.layout(0, 0, customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight());
        Bitmap bitmap = Bitmap.createBitmap(customMarkerView.getMeasuredWidth(), customMarkerView.getMeasuredHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        customMarkerView.draw(canvas);
        return bitmap;
    }
}

