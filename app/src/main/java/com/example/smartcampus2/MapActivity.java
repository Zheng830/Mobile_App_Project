package com.example.smartcampus2;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.maps.DirectionsApi;
import com.google.maps.DirectionsApiRequest;
import com.google.maps.GeoApiContext;
import com.google.maps.PendingResult;
import com.google.maps.model.DirectionsResult;
import com.google.maps.model.EncodedPolyline;
import com.google.maps.model.TravelMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap googleMap;
    private FusedLocationProviderClient fusedLocationClient;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private TextView tvName, tvDist, tvDesc, tvGuidance;
    private View navigationPanel;
    private Polyline navigationLine;
    private List<Marker> buildingMarkers = new ArrayList<>();
    private CampusBuilding selectedBuilding;
    private Marker userLocationMarker;

    // Hardcoded current location for testing (Computing area)
    private final double DEFAULT_LAT = 3.5468644534409046;
    private final double DEFAULT_LNG = 103.42777999791389;

    private final List<CampusBuilding> campusBuildings = Arrays.asList(
            new CampusBuilding("Canseleri Tun Abdul Razak", 3.543745, 103.428762, "Main administrative center.", "Academic"),
            new CampusBuilding("Library of UMPSA Pekan", 3.542861001388285, 103.43128373104712, "Main study resources.", "Academic"),
            new CampusBuilding("Faculty of Computing", 3.547045, 103.427747, "Computing labs and offices.", "Academic"),
            new CampusBuilding("University Health Centre", 3.548738, 103.433894, "Medical and emergency healthcare.", "Safety"),
            new CampusBuilding("Masjid Al-Jazari", 3.547423, 103.431088, "Spiritual center and mosque.", "Religious"),
            new CampusBuilding("Centre for Modern Language", 3.543857, 103.430927, "Language studies center.", "Academic"),
            new CampusBuilding("Dewan Serbaguna UMPSA Pekan", 3.541235, 103.430011, "Multipurpose hall for events.", "Facilities"),
            new CampusBuilding("Pusat Aktiviti Pelajar (PAP)", 3.539313, 103.427815, "Student activity hub.", "Facilities"),
            new CampusBuilding("Faculty of Electrical & Electronics Engineering Technology", 3.540395, 103.430323, "EE engineering faculty.", "Academic"),
            new CampusBuilding("Faculty of Manufacturing and Mechatronics Engineering Technology", 3.538532, 103.431181, "Manufacturing research labs.", "Academic"),
            new CampusBuilding("Akademi ADAB@UMPSA", 3.533670, 103.429722, "Humanities and leadership center.", "Academic"),
            new CampusBuilding("Faculty of Mechanical & Automotive Technology", 3.538532, 103.431215, "Mechanical engineering technology.", "Academic")
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        tvName = findViewById(R.id.tvBuildingName);
        tvDist = findViewById(R.id.tvWalkTime);
        tvDesc = findViewById(R.id.tvDescription);
        tvGuidance = findViewById(R.id.tvGuidance);
        navigationPanel = findViewById(R.id.navigationPanel);

        bottomSheetBehavior = BottomSheetBehavior.from(findViewById(R.id.bottomSheet));
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Back button functionality
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        findViewById(R.id.fab_all_buildings).setOnClickListener(v -> showAllBuildings());
        findViewById(R.id.fab_my_location).setOnClickListener(v -> centerOnUser());

        findViewById(R.id.btnNavigate).setOnClickListener(v -> startNavigation());
        findViewById(R.id.btnStopNavigation).setOnClickListener(v -> stopNavigation());

        SearchView searchView = findViewById(R.id.searchView);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchBuilding(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap gMap) {
        this.googleMap = gMap;

        // Enable UI gestures
        googleMap.getUiSettings().setZoomControlsEnabled(true);
        googleMap.getUiSettings().setZoomGesturesEnabled(true);
        googleMap.getUiSettings().setScrollGesturesEnabled(true);
        googleMap.getUiSettings().setTiltGesturesEnabled(true);
        googleMap.getUiSettings().setRotateGesturesEnabled(true);

        for (CampusBuilding b : campusBuildings) {
            Marker m = googleMap.addMarker(new MarkerOptions()
                    .position(new LatLng(b.getLatitude(), b.getLongitude()))
                    .icon(createCustomMarker(b.getName())));
            if (m != null) {
                m.setTag(b);
                buildingMarkers.add(m);
            }
        }

        // Add a permanent pin for the user's hardcoded location
        addUserMarker();

        requestLocationPermissions();

        googleMap.setOnMarkerClickListener(marker -> {
            CampusBuilding b = (CampusBuilding) marker.getTag();
            if (b != null) {
                showBuildingDetails(b);
            }
            return false;
        });
    }

    private void addUserMarker() {
        if (googleMap == null) return;

        LatLng userPos = new LatLng(DEFAULT_LAT, DEFAULT_LNG);
        userLocationMarker = googleMap.addMarker(new MarkerOptions()
                .position(userPos)
                .title("Your Location")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
    }

    private BitmapDescriptor createCustomMarker(String text) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(28);
        paint.setColor(Color.WHITE);
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.CENTER);

        Rect bounds = new Rect();
        paint.getTextBounds(text, 0, text.length(), bounds);

        int textWidth = bounds.width();
        int textHeight = bounds.height();
        int padding = 20;

        int width = textWidth + padding * 2;
        int height = textHeight + padding * 2 + 30; // 30 for the pointer

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Draw bubble background
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setColor(Color.parseColor("#E53935")); // Red color
        canvas.drawRoundRect(0, 0, width, textHeight + padding * 2, 15, 15, bgPaint);

        // Draw triangle pointer
        android.graphics.Path path = new android.graphics.Path();
        path.moveTo(width / 2f - 20, textHeight + padding * 2);
        path.lineTo(width / 2f + 20, textHeight + padding * 2);
        path.lineTo(width / 2f, height);
        path.close();
        canvas.drawPath(path, bgPaint);

        // Draw text
        canvas.drawText(text, width / 2f, textHeight + padding, paint);

        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void requestLocationPermissions() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            if (googleMap != null) {
                googleMap.setMyLocationEnabled(true);
                centerOnUser();
            }
        } else {
            ActivityCompat.requestPermissions(this, new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            }, 1001);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (googleMap != null) {
                    if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                        googleMap.setMyLocationEnabled(true);
                        centerOnUser();
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showAllBuildings() {
        if (googleMap == null || campusBuildings.isEmpty()) return;
        LatLng umsaPekan = new LatLng(3.543, 103.428);
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(umsaPekan, 15));
        Toast.makeText(this, "Showing all campus buildings", Toast.LENGTH_SHORT).show();
    }

    private void searchBuilding(String query) {
        for (CampusBuilding b : campusBuildings) {
            if (b.getName().toLowerCase().contains(query.toLowerCase())) {
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(b.getLatitude(), b.getLongitude()), 18));
                showBuildingDetails(b);
                return;
            }
        }
        Toast.makeText(this, "Building not found", Toast.LENGTH_SHORT).show();
    }

    private void centerOnUser() {
        if (googleMap == null) return;

        LatLng userLatLng = new LatLng(DEFAULT_LAT, DEFAULT_LNG);
        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 17));

        for (CampusBuilding b : campusBuildings) {
            float[] results = new float[1];
            Location.distanceBetween(DEFAULT_LAT, DEFAULT_LNG, b.getLatitude(), b.getLongitude(), results);
            if (results[0] < 50) {
                Toast.makeText(this, "You are at " + b.getName(), Toast.LENGTH_LONG).show();
                showBuildingDetails(b);
                break;
            }
        }
    }

    private void showBuildingDetails(CampusBuilding b) {
        selectedBuilding = b;
        tvName.setText(b.getName());
        tvDesc.setText(b.getDescription());

        float[] results = new float[1];
        Location.distanceBetween(DEFAULT_LAT, DEFAULT_LNG, b.getLatitude(), b.getLongitude(), results);
        int time = (int) (results[0] / 80);
        tvDist.setText(time + " min walk (" + (int)results[0] + "m)");

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    private void startNavigation() {
        if (selectedBuilding == null) return;
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        navigationPanel.setVisibility(View.VISIBLE);

        LatLng start = new LatLng(DEFAULT_LAT, DEFAULT_LNG);
        LatLng end = new LatLng(selectedBuilding.getLatitude(), selectedBuilding.getLongitude());

        if (navigationLine != null) navigationLine.remove();

        // 1. Ask Google for the path and draw it
        calculatePath(start, end);

        googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(start, 17));
        tvGuidance.setText("Follow campus road towards " + selectedBuilding.getName());
    }

    private void calculatePath(LatLng origin, LatLng destination) {
        // 1. Setup the API connection
        GeoApiContext context = new GeoApiContext.Builder()
                .apiKey("AIzaSyBl6fPnzVYZgPDjRuZlhf8mPR3ZvyjXzs8") // Your API Key
                .build();

        // 2. Define the request as a WALKING path for campus navigation
        DirectionsApiRequest request = DirectionsApi.getDirections(context,
                origin.latitude + "," + origin.longitude,
                destination.latitude + "," + destination.longitude);
        request.mode(TravelMode.WALKING);

        request.setCallback(new PendingResult.Callback<DirectionsResult>() {
            @Override
            public void onResult(DirectionsResult result) {
                List<LatLng> path = new ArrayList<>();
                if (result.routes != null && result.routes.length > 0) {
                    // 3. Decode the road coordinates from the "overviewPolyline"
                    EncodedPolyline line = result.routes[0].overviewPolyline;
                    List<com.google.maps.model.LatLng> coords = line.decodePath();
                    for (com.google.maps.model.LatLng coord : coords) {
                        path.add(new LatLng(coord.lat, coord.lng));
                    }
                }

                // 4. Update the UI on the main thread
                runOnUiThread(() -> {
                    if (navigationLine != null) navigationLine.remove();
                    navigationLine = googleMap.addPolyline(new PolylineOptions()
                            .addAll(path)
                            .color(Color.BLUE) // Match your screenshot
                            .width(12)
                            .geodesic(true));
                });
            }

            @Override
            public void onFailure(Throwable e) {
                runOnUiThread(() -> Toast.makeText(MapActivity.this, "Routing failed", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void stopNavigation() {
        navigationPanel.setVisibility(View.GONE);
        if (navigationLine != null) {
            navigationLine.remove();
        }
    }
}
