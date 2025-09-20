package com.example.spotmateAdmin;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.spotmateAdmin.models.ParkingLot;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class Act_6_Home_Maps_Bottom_Sheet extends Fragment implements OnMapReadyCallback {
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private Marker userMarker,tempMarker;
    String currentAdminUid;

    private BottomSheetBehavior<View> bottomSheetBehavior;
    private View bottomSheet;

    private static final String TAG = Act_6_Home_Maps_Bottom_Sheet.class.getSimpleName();


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        View rootView = inflater.inflate(R.layout.activity6_bottom_nav_home_maps, container, false);

        SupportMapFragment mapFragment = SupportMapFragment.newInstance(new GoogleMapOptions()
                .mapId(getResources().getString(R.string.cloud_styling_basic_map_id)));
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.mapsFragment, mapFragment).commit();
        mapFragment.getMapAsync(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        bottomSheet = rootView.findViewById(R.id.bottomSheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        bottomSheetBehavior.setPeekHeight(0);
        return rootView;
    }


    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
//        map.setMapType(currentMapType);
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }
        mMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(requireActivity(), location -> {
            if (location != null) {
                LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());

                userMarker = mMap.addMarker(new MarkerOptions()
                        .position(currentLocation)
                        .title("Current Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 17));
            }
        });

        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(LatLng latLng) {

                // If there's a temporary marker from a previous click, remove it
                if (tempMarker != null) {
                    tempMarker.remove();
                }

                // Add a marker at the clicked position
                tempMarker = mMap.addMarker(new MarkerOptions().position(latLng)
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.parking)));


                // Show the bottom sheet for confirmation
                showConfirmationBottomSheet(latLng);
            }
        });

        try {
            // Customise the styling of the base map using a JSON object defined
            // in a raw resource file.
            boolean success = googleMap.setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(
                            getContext(), R.raw.style_json));

            if (!success) {
                Log.e(TAG, "Style parsing failed.");
            }
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "Can't find style. Error: ", e);
        }




        // Load parking lots from Firebase
        loadParkingLotsFromFirebase();
        setupMarkerClickListener();
    }

    private void loadParkingLotsFromFirebase() {
        DatabaseReference parkingLotsRef = FirebaseDatabase.getInstance().getReference("ParkingLots");
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            currentAdminUid = currentUser.getUid();
        }
        parkingLotsRef.orderByChild("adminUid").equalTo(currentAdminUid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (!dataSnapshot.hasChildren()) {
                    return;
                }
                for (DataSnapshot parkingLotSnapshot : dataSnapshot.getChildren()) {
                    ParkingLot parkingLot = parkingLotSnapshot.getValue(ParkingLot.class);
                    if (parkingLot != null) {
                        parkingLot.setId(parkingLotSnapshot.getKey()); // Set the ID here

                        LatLng location = new LatLng(parkingLot.getLatitude(), parkingLot.getLongitude());
                        Marker marker = mMap.addMarker(new MarkerOptions().position(location)
                                .title(parkingLot.getName())
                                .icon(BitmapDescriptorFactory.fromResource(R.drawable.spot2x64)));
                        marker.setTag(parkingLot);  // Set the parking lot object as a tag
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors
            }
        });
    }

    private void setupMarkerClickListener() {
        mMap.setOnMarkerClickListener(marker -> {
            ParkingLot parkingLot = (ParkingLot) marker.getTag();
            if (parkingLot != null) {

                Act_11_Edit_Delete_BottomSheet bottomSheet = Act_11_Edit_Delete_BottomSheet.newInstance(parkingLot.getName(), parkingLot.getAddress(), true,true,false);
                bottomSheet.setOptionsListener(new Act_11_Edit_Delete_BottomSheet.OptionsListener() {
                    @Override
                    public void onEdit(String parkingLotId) {
                        // Implement the edit logic
                        Intent intent = new Intent(getContext(), Act_10_EditParkingLot.class);
                        intent.putExtra("PARKING_LOT_ID", parkingLotId);
                        startActivity(intent);
                    }

                    @Override
                    public void onDelete(String parkingLotId) {
                        // Implement the delete logic
                        new AlertDialog.Builder(getContext())
                                .setTitle("Delete Parking Lot")
                                .setMessage("Are you sure you want to permanently delete this parking lot?")
                                .setPositiveButton("Yes", (dialog, which) -> {
                                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("ParkingLots").child(parkingLotId);
                                    ref.removeValue();
                                    Toast.makeText(getContext(), "Parking lot deleted", Toast.LENGTH_SHORT).show();
                                    // Refresh data or reload fragment as needed
                                })
                                .setNegativeButton("No", null)
                                .show();
                    }
                });
                bottomSheet.show(getParentFragmentManager(), bottomSheet.getTag());
            }
            return true;
        });

    }

    private void showConfirmationBottomSheet(LatLng latLng) {
        Act_7_Confirmation bottomSheet = new Act_7_Confirmation();
        Bundle args = new Bundle();
        args.putDouble("LATITUDE", latLng.longitude);  // Swap these
        args.putDouble("LONGITUDE", latLng.latitude);  // Swap these


        bottomSheet.setArguments(args);
        // Set the cancel listener
        bottomSheet.setOnCancelListener(new Act_7_Confirmation.OnCancelListener() {
            @Override
            public void onCancel() {
                if (tempMarker != null) {
                    tempMarker.remove();
                    tempMarker = null;  // Reset the reference after removal
                }
            }
        });

        bottomSheet.show(getParentFragmentManager(), bottomSheet.getTag());
    }

}
