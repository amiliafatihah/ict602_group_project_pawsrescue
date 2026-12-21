package com.example.pawsrescue;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class reportform extends AppCompatActivity implements OnMapReadyCallback {

    // CATEGORY
    private RadioGroup radioGroupCategory;

    // DETAILS LAYOUTS
    private LinearLayout layoutNeedsHelp;
    private LinearLayout layoutFeedingSpot;
    private LinearLayout layoutAdoption;

    // NEEDS HELP CHECKBOXES
    private CheckBox cbInjured;
    private CheckBox cbSick;
    private CheckBox cbTrapped;
    private CheckBox cbYoungAnimal;
    private CheckBox cbVetUrgently;

    // BUTTONS
    private Button btnSubmit;
    private Button btnClearAll;

    // GOOGLE MAPS PREVIEW
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set Report Form Layout
        setContentView(R.layout.reportform);

        // Set Status Bar Colour
        getWindow().setStatusBarColor(
                Color.parseColor("#347A27")
        );

        // Initialize Location Client
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize Map Preview Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapPreview);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // =================================
        // TOOLBAR
        // =================================
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_reportform);

        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            // HOME MENU
            if (id == R.id.menu_home) {
                Intent intent = new Intent(reportform.this, homepage.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            }
            // MAPS MENU
            else if (id == R.id.menu_maps) {
                Intent intent = new Intent(reportform.this, maps.class);
                startActivity(intent);
                return true;
            }

            return false;
        });

        // =================================
        // FIND CATEGORY RADIO GROUP
        // =================================
        radioGroupCategory = findViewById(R.id.radioGroupCategory);

        // =================================
        // FIND DETAILS LAYOUTS
        // =================================
        layoutNeedsHelp = findViewById(R.id.layoutNeedsHelp);
        layoutFeedingSpot = findViewById(R.id.layoutFeedingSpot);
        layoutAdoption = findViewById(R.id.layoutAdoption);

        // =================================
        // FIND CHECKBOXES
        // =================================
        cbInjured = findViewById(R.id.cbInjured);
        cbSick = findViewById(R.id.cbSick);
        cbTrapped = findViewById(R.id.cbTrapped);
        cbYoungAnimal = findViewById(R.id.cbYoungAnimal);
        cbVetUrgently = findViewById(R.id.cbVetUrgently);

        // =================================
        // FIND BUTTONS
        // =================================
        btnSubmit = findViewById(R.id.btnSubmit);
        btnClearAll = findViewById(R.id.btnClearAll);

        // =================================
        // CATEGORY SELECTION FUNCTION
        // =================================
        radioGroupCategory.setOnCheckedChangeListener((group, checkedId) -> {
            // Hide all details first
            layoutNeedsHelp.setVisibility(View.GONE);
            layoutFeedingSpot.setVisibility(View.GONE);
            layoutAdoption.setVisibility(View.GONE);

            // CATEGORY 1: NEEDS HELP
            if (checkedId == R.id.rbNeedsHelp) {
                layoutNeedsHelp.setVisibility(View.VISIBLE);
            }
            // CATEGORY 2: FEEDING SPOT
            else if (checkedId == R.id.rbFeedingSpot) {
                layoutFeedingSpot.setVisibility(View.VISIBLE);
            }
            // CATEGORY 3: UP FOR ADOPTION
            else if (checkedId == R.id.rbAdoption) {
                layoutAdoption.setVisibility(View.VISIBLE);
            }
        });

        // =================================
        // DISPLAY USERNAME
        // =================================
        TextView txtUsername = findViewById(R.id.txtUsername);
        String username = getIntent().getStringExtra("username");

        if (username != null && !username.trim().isEmpty()) {
            txtUsername.setText("Username: " + username);
        }

        // =================================
        // SUBMIT BUTTON FUNCTION
        // =================================
        btnSubmit.setOnClickListener(v -> {
            int selectedCategory = radioGroupCategory.getCheckedRadioButtonId();

            // CHECK CATEGORY
            if (selectedCategory == -1) {
                Toast.makeText(reportform.this, "Please select a category", Toast.LENGTH_SHORT).show();
                return;
            }

            // NEEDS HELP VALIDATION
            if (selectedCategory == R.id.rbNeedsHelp) {
                if (!cbInjured.isChecked()
                        && !cbSick.isChecked()
                        && !cbTrapped.isChecked()
                        && !cbYoungAnimal.isChecked()
                        && !cbVetUrgently.isChecked()) {
                    Toast.makeText(reportform.this, "Please select at least one animal condition", Toast.LENGTH_SHORT).show();
                    return;
                }

                Toast.makeText(reportform.this, "Needs Help report submitted successfully!", Toast.LENGTH_LONG).show();
            }
            // FEEDING SPOT
            else if (selectedCategory == R.id.rbFeedingSpot) {
                Toast.makeText(reportform.this, "Report submitted successfully!", Toast.LENGTH_LONG).show();
            }
            // UP FOR ADOPTION
            else if (selectedCategory == R.id.rbAdoption) {
                Toast.makeText(reportform.this, "Report submitted successfully!", Toast.LENGTH_LONG).show();
            }
        });

        // =================================
        // CLEAR ALL BUTTON FUNCTION
        // =================================
        btnClearAll.setOnClickListener(v -> {
            // Clear Category
            radioGroupCategory.clearCheck();

            // Clear All Checkboxes
            cbInjured.setChecked(false);
            cbSick.setChecked(false);
            cbTrapped.setChecked(false);
            cbYoungAnimal.setChecked(false);
            cbVetUrgently.setChecked(false);

            // Hide All Details
            layoutNeedsHelp.setVisibility(View.GONE);
            layoutFeedingSpot.setVisibility(View.GONE);
            layoutAdoption.setVisibility(View.GONE);

            // Clear All Message
            Toast.makeText(reportform.this, "All fields have been cleared", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        enableMyLocation();
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        mMap.setMyLocationEnabled(true);
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.clear();
                mMap.addMarker(new MarkerOptions().position(currentLatLng).title("Feeding Spot Location"));
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (mMap != null) {
                    enableMyLocation();
                }
            }
        }
    }
}