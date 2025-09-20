package com.example.spotmate.Activities._2_Home;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.spotmate.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.maps.android.PolyUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class Act_23_Navigation extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private String bookingId;
    private LatLng parkingLotLatLng;
    private LatLng userCurrentLatLng;
    private String parkingLotName;
    double latitude,longitude;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean isFirstTimeZoom = true;
    private Marker userMarker;
    private Marker parkingLotMarker;
    private LatLng lastFetchedUserLocation;
    private Polyline routePolyline;
    private final int POLYLINE_COLOR = Color.argb((int) (0.50 * 255), 74, 111, 254);  // The color you specified before
    private final float POLYLINE_WIDTH = 20;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_23_navigation);

        // Fetch details from the intent
        bookingId = getIntent().getStringExtra("bookingId");
        latitude = getIntent().getDoubleExtra("latitude", 0);
        longitude = getIntent().getDoubleExtra("longitude", 0);
        parkingLotName = getIntent().getStringExtra("ParkingLotName");
        TextView parkingSpotNameTextView = findViewById(R.id.tv_parking_spot_name);
        parkingSpotNameTextView.setText(parkingLotName);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        parkingLotLatLng = new LatLng(latitude, longitude);

        // Initialize the map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navigationMapFragment);
        mapFragment.getMapAsync(this);

        // Implementing the navigation to Google Maps
        findViewById(R.id.btn_location).setOnClickListener(v -> {
            if(parkingLotLatLng != null) {
                Uri gmmIntentUri = Uri.parse("google.navigation:q=" + parkingLotLatLng.latitude + "," + parkingLotLatLng.longitude);
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            }
        });
        findViewById(R.id.btn_cancel_navigation).setOnClickListener(v -> finish());

        findViewById(R.id.btn_complete_navigation).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Confirmation")
                    .setMessage("Are you sure you have arrived at the location?")
                    .setPositiveButton("Yes", (dialog, which) -> {
//                        Intent nextActivityIntent = new Intent(Act_23_Navigation.this, NextActivity.class);
//                        startActivity(nextActivityIntent);
                        finish();
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker for the parking lot
        mMap.addMarker(new MarkerOptions().position(parkingLotLatLng).title(parkingLotName));
//        Marker parkingMarker = mMap.addMarker(new MarkerOptions().position(parkingLotLatLng).title(parkingLotName));
//        parkingMarker.showInfoWindow();

        // Assuming you have a function to fetch the user's current location
        fetchUserCurrentLocation();
    }

    private void fetchUserCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 1);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                userCurrentLatLng = new LatLng(location.getLatitude(), location.getLongitude());

                // Check if the user has moved significantly
                if (hasUserMovedSignificantly(userCurrentLatLng)) {
                    // Update last fetched location
                    lastFetchedUserLocation = userCurrentLatLng;

                    // Draw the route again
                    fetchRoute(userCurrentLatLng, parkingLotLatLng);
                }
                // Remove the old user marker
                if (userMarker != null) {
                    userMarker.remove();
                }
                // Add new user marker
                userMarker = mMap.addMarker(new MarkerOptions()
                        .position(userCurrentLatLng)
                        .title("Your Location")
                        .icon(BitmapDescriptorFactory.fromResource(R.drawable.carside64)));

                // Add parking lot marker if it's not already added
                if (parkingLotMarker == null) {
                    parkingLotMarker = mMap.addMarker(new MarkerOptions()
                            .position(parkingLotLatLng)
                            .title(parkingLotName)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.spot2x64)));
                }
                    if (isFirstTimeZoom) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userCurrentLatLng, 16));
                    isFirstTimeZoom = false;
                }

//                mMap.addMarker(new MarkerOptions().position(userCurrentLatLng).title("Your Location").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
//                mMap.addMarker(new MarkerOptions().position(userCurrentLatLng).title("Your Location").icon(BitmapDescriptorFactory.fromResource(R.drawable.carside64)));
//                mMap.addMarker(new MarkerOptions().position(parkingLotLatLng).title(parkingLotName).icon(BitmapDescriptorFactory.fromResource(R.drawable.spot2x64)));

                // Clear any existing polylines

            }
        });
    }

    private void updateDistanceTextView() {
        if (userCurrentLatLng != null && parkingLotLatLng != null) {
            float distance = getDistanceBetweenPoints(userCurrentLatLng, parkingLotLatLng);
            TextView distanceTextView = findViewById(R.id.distanceTextView);  // Assuming you have a TextView with this ID in your layout
            distanceTextView.setText(String.format("%.2f meters", distance));
        }
    }

    private float getDistanceBetweenPoints(LatLng point1, LatLng point2) {
        Location location1 = new Location("");
        location1.setLatitude(point1.latitude);
        location1.setLongitude(point1.longitude);
        Location location2 = new Location("");
        location2.setLatitude(point2.latitude);
        location2.setLongitude(point2.longitude);
        return location1.distanceTo(location2);
    }
    private boolean hasUserMovedSignificantly(LatLng newLocation) {
        if (lastFetchedUserLocation == null) {
            return true;
        }

        float[] result = new float[1];
        Location.distanceBetween(lastFetchedUserLocation.latitude, lastFetchedUserLocation.longitude,
                newLocation.latitude, newLocation.longitude, result);
        float distanceInMeters = result[0];
        return distanceInMeters > 10;  // Change this threshold as needed
    }



    private void fetchRoute(LatLng origin, LatLng destination) {
        String apiKey = "Your_Maps_API_Key";
        String url = "https://maps.googleapis.com/maps/api/directions/json?origin=" + origin.latitude + "," + origin.longitude + "&destination=" + destination.latitude + "," + destination.longitude + "&key=" + apiKey;

        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONObject jsonObject = new JSONObject(response);
                JSONArray routes = jsonObject.getJSONArray("routes");
                if (routes.length() > 0) {
                    JSONObject route = routes.getJSONObject(0);
                    JSONArray legs = route.getJSONArray("legs");
                    JSONObject leg = legs.getJSONObject(0);
                    JSONArray steps = leg.getJSONArray("steps");





                    List<LatLng> newRoutePoints = new ArrayList<>();
                    for (int i = 0; i < steps.length(); i++) {
                        String polyline = steps.getJSONObject(i).getJSONObject("polyline").getString("points");
                        newRoutePoints.addAll(PolyUtil.decode(polyline));
                    }

                    if (routePolyline != null) {
                        routePolyline.remove();
                    }

                    routePolyline = mMap.addPolyline(new PolylineOptions().addAll(newRoutePoints).color(POLYLINE_COLOR).width(POLYLINE_WIDTH));

                } else {
                    // Handle no route found
                    Log.e("Act_23_Navigation", "No routes found in the response");
                }
            } catch (JSONException e) {
                e.printStackTrace();
                Log.e("Act_23_Navigation", "Error parsing JSON response", e);
            }
        }, error -> {
            // Handle error
            Log.e("Act_23_Navigation", "Volley error: ", error);
        });

        Volley.newRequestQueue(this).add(request);
    }

    private final Handler handler = new Handler();
    private final Runnable updateRouteRunnable = new Runnable() {
        @Override
        public void run() {
            fetchUserCurrentLocation(); // This will update the user's location and redraw the route
            updateDistanceTextView();
            handler.postDelayed(this, 2000); // Run every 4 seconds
        }
    };

    @Override
    protected void onResume() {
        super.onResume();
        if (mMap != null) {
            mMap.clear();  // This will clear all markers, polylines, etc. from the map
        }
        handler.post(updateRouteRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(updateRouteRunnable);
    }

}
