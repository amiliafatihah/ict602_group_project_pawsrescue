package com.example.pawsrescue;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Handles report form validation, existing map pins, draft pin placement, and POST to api.php
public class reportform extends AppCompatActivity implements OnMapReadyCallback {

    private RadioGroup radioGroupCategory;
    private LinearLayout layoutNeedsHelp, layoutFeedingSpot, layoutAdoption;

    // Needs Help checkboxes
    private CheckBox cbInjured, cbSick, cbTrapped, cbYoungAnimal, cbVetUrgently;

    // Feeding Spot checkboxes
    private CheckBox cbFoodCat, cbFoodDog;

    // Up for Adoption fields
    private EditText etAdoptionNotes, etContactName, etContactInfo;

    private TextView txtUsername, txtPinnedLocation;
    private Button btnSubmit, btnClearAll;

    private GoogleMap mMap;
    private Marker draftMarker;
    private Double pinnedLat = null;
    private Double pinnedLng = null;

    private String currentUsername = "";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.reportform);
        getWindow().setStatusBarColor(Color.parseColor("#347A27"));

        // Bind views
        txtUsername = findViewById(R.id.txtUsername);
        txtPinnedLocation = findViewById(R.id.txtPinnedLocation);
        radioGroupCategory = findViewById(R.id.radioGroupCategory);
        layoutNeedsHelp = findViewById(R.id.layoutNeedsHelp);
        layoutFeedingSpot = findViewById(R.id.layoutFeedingSpot);
        layoutAdoption = findViewById(R.id.layoutAdoption);

        cbInjured = findViewById(R.id.cbInjured);
        cbSick = findViewById(R.id.cbSick);
        cbTrapped = findViewById(R.id.cbTrapped);
        cbYoungAnimal = findViewById(R.id.cbYoungAnimal);
        cbVetUrgently = findViewById(R.id.cbVetUrgently);

        cbFoodCat = findViewById(R.id.cbFoodCat);
        cbFoodDog = findViewById(R.id.cbFoodDog);

        etAdoptionNotes = findViewById(R.id.etAdoptionNotes);
        etContactName = findViewById(R.id.etContactName);
        etContactInfo = findViewById(R.id.etContactInfo);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnClearAll = findViewById(R.id.btnClearAll);

        // Toolbar navigation
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_reportform);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_home) {
                Intent intent = new Intent(reportform.this, homepage.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.menu_maps) {
                startActivity(new Intent(reportform.this, maps.class));
                return true;
            }
            return false;
        });

        // Show logged-in username from SharedPreferences (with Intent fallback)
        currentUsername = getSharedPreferences("paws_prefs", MODE_PRIVATE)
                .getString("username", "");
        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            String extra = getIntent().getStringExtra("username");
            currentUsername = (extra != null) ? extra.trim() : "";
        }
        txtUsername.setText(currentUsername.isEmpty()
                ? "Username: (not logged in)"
                : "Username: " + currentUsername);

        // Switch visible detail fields by selected category
        radioGroupCategory.setOnCheckedChangeListener((group, checkedId) -> {
            layoutNeedsHelp.setVisibility(checkedId == R.id.rbNeedsHelp ? LinearLayout.VISIBLE : LinearLayout.GONE);
            layoutFeedingSpot.setVisibility(checkedId == R.id.rbFeedingSpot ? LinearLayout.VISIBLE : LinearLayout.GONE);
            layoutAdoption.setVisibility(checkedId == R.id.rbAdoption ? LinearLayout.VISIBLE : LinearLayout.GONE);
        });

        // Initialize map fragment
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapPreview);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnSubmit.setOnClickListener(v -> submitReport());
        btnClearAll.setOnClickListener(v -> clearAllFields());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Default Perlis center matching index.php
        LatLng defaultCenter = new LatLng(6.42, 100.28);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultCenter, 11f));

        // Tap map to place or move the draft pin
        mMap.setOnMapClickListener(this::placeDraftPin);

        enableMyLocationIfPermitted();
        loadExistingPins();
    }

    private Double parseCoord(String value) {
        if (value == null) return null;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
    private void enableMyLocationIfPermitted() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        }
    }

    // Fetch existing reports from api.php so previous pins appear on the map like index.php
    private void loadExistingPins() {
        RetrofitClient.getApiService().getPets().enqueue(new Callback<List<PetPointInfo>>() {
            @Override
            public void onResponse(Call<List<PetPointInfo>> call, Response<List<PetPointInfo>> response) {
                if (!response.isSuccessful() || response.body() == null || mMap == null) return;

                LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();
                int count = 0;

                for (PetPointInfo item : response.body()) {
                    Double lat = parseCoord(item.getLatitude());
                    Double lng = parseCoord(item.getLongitude());
                    if (lat == null || lng == null || Math.abs(lat) > 90 || Math.abs(lng) > 180) {
                        continue;
                    }

                    LatLng pos = new LatLng(lat, lng);
                    float hue = getCategoryHue(item.getCategory());
                    String title = (item.getCategory() != null ? item.getCategory() : "Report");
                    String snippet = (item.getDescription() != null ? item.getDescription() : "");

                    mMap.addMarker(new MarkerOptions()
                            .position(pos)
                            .title(title)
                            .snippet(snippet)
                            .icon(BitmapDescriptorFactory.defaultMarker(hue)));

                    boundsBuilder.include(pos);
                    count++;
                }

                if (count > 0 && pinnedLat == null) {
                    try {
                        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 80));
                    } catch (Exception ignored) {
                        // Ignore bounds animation if map layout isn't measured yet
                    }
                }
            }

            @Override
            public void onFailure(Call<List<PetPointInfo>> call, Throwable t) {
                // Keep map usable even if existing pins cannot be fetched
            }
        });
    }

    private float getCategoryHue(String category) {
        if ("Needs Help".equalsIgnoreCase(category)) return BitmapDescriptorFactory.HUE_RED;
        if ("Feeding Spot".equalsIgnoreCase(category)) return BitmapDescriptorFactory.HUE_GREEN;
        if ("Up for Adoption".equalsIgnoreCase(category)) return BitmapDescriptorFactory.HUE_VIOLET;
        return BitmapDescriptorFactory.HUE_AZURE;
    }

    private void placeDraftPin(LatLng latLng) {
        if (mMap == null) return;

        pinnedLat = latLng.latitude;
        pinnedLng = latLng.longitude;

        if (draftMarker == null) {
            draftMarker = mMap.addMarker(new MarkerOptions()
                    .position(latLng)
                    .title("Pinned Report Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_YELLOW)));
        } else {
            draftMarker.setPosition(latLng);
        }

        txtPinnedLocation.setText(String.format(
                Locale.US, "Pinned: %.6f, %.6f", pinnedLat, pinnedLng));
    }

    private String getSelectedCategory() {
        int id = radioGroupCategory.getCheckedRadioButtonId();
        if (id == R.id.rbNeedsHelp) return "Needs Help";
        if (id == R.id.rbFeedingSpot) return "Feeding Spot";
        if (id == R.id.rbAdoption) return "Up for Adoption";
        return "";
    }

    private String buildCombinedDescription(String category) {
        if ("Needs Help".equals(category)) {
            List<String> items = new ArrayList<>();
            if (cbInjured.isChecked()) items.add("Injured");
            if (cbSick.isChecked()) items.add("Sick");
            if (cbTrapped.isChecked()) items.add("Trapped");
            if (cbYoungAnimal.isChecked()) items.add("Very young animal that needs a rescuer");
            if (cbVetUrgently.isChecked()) items.add("Vet urgently");
            return items.isEmpty() ? "" : "Conditions: " + String.join(", ", items);
        }

        if ("Feeding Spot".equals(category)) {
            List<String> items = new ArrayList<>();
            if (cbFoodCat.isChecked()) items.add("Food for cat");
            if (cbFoodDog.isChecked()) items.add("Food for dog");
            return items.isEmpty() ? "" : "Food: " + String.join(", ", items);
        }

        if ("Up for Adoption".equals(category)) {
            String notes = etAdoptionNotes.getText().toString().trim();
            String contactName = etContactName.getText().toString().trim();
            String contactInfo = etContactInfo.getText().toString().trim();

            if (contactName.isEmpty()) contactName = "Sharifah";
            if (contactInfo.isEmpty()) contactInfo = "01169422403";

            if (notes.isEmpty()) return "";
            return notes + " | Contact: " + contactName + " (" + contactInfo + ")";
        }

        return "";
    }

    private void submitReport() {
        if (currentUsername.isEmpty()) {
            Toast.makeText(this, "Please log in again before submitting.", Toast.LENGTH_LONG).show();
            return;
        }

        String category = getSelectedCategory();
        if (category.isEmpty()) {
            Toast.makeText(this, "Please select a category.", Toast.LENGTH_SHORT).show();
            return;
        }

        String description = buildCombinedDescription(category);
        if (description.isEmpty()) {
            String msg = "Up for Adoption".equals(category)
                    ? "Please write adoption notes."
                    : "Please select at least one checkbox.";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
            return;
        }

        if (pinnedLat == null || pinnedLng == null) {
            Toast.makeText(this, "Please tap the map to pin the location.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userAgent = "PawsRescue-Android/" + Build.VERSION.RELEASE + " (" + Build.MODEL + ")";
        ReportRequest request = new ReportRequest(
                currentUsername, category, description, pinnedLat, pinnedLng, userAgent
        );

        btnSubmit.setEnabled(false);
        RetrofitClient.getApiService().createReport(request).enqueue(new Callback<ReportResponse>() {
            @Override
            public void onResponse(Call<ReportResponse> call, Response<ReportResponse> response) {
                btnSubmit.setEnabled(true);
                ReportResponse body = response.body();
                if (response.isSuccessful() && body != null && "ok".equals(body.getStatus())) {
                    Toast.makeText(reportform.this,
                            "Report submitted (#" + body.getId() + ")",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String err = (body != null && body.getError() != null)
                            ? body.getError()
                            : "Submit failed (" + response.code() + ")";
                    Toast.makeText(reportform.this, err, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ReportResponse> call, Throwable t) {
                btnSubmit.setEnabled(true);
                Toast.makeText(reportform.this,
                        "Cannot reach server: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void clearAllFields() {
        radioGroupCategory.clearCheck();
        layoutNeedsHelp.setVisibility(LinearLayout.GONE);
        layoutFeedingSpot.setVisibility(LinearLayout.GONE);
        layoutAdoption.setVisibility(LinearLayout.GONE);

        cbInjured.setChecked(false);
        cbSick.setChecked(false);
        cbTrapped.setChecked(false);
        cbYoungAnimal.setChecked(false);
        cbVetUrgently.setChecked(false);

        cbFoodCat.setChecked(false);
        cbFoodDog.setChecked(false);

        etAdoptionNotes.setText("");
        etContactName.setText("");
        etContactInfo.setText("");

        pinnedLat = null;
        pinnedLng = null;
        if (draftMarker != null) {
            draftMarker.remove();
            draftMarker = null;
        }
        txtPinnedLocation.setText("No location pinned yet");

        Toast.makeText(this, "All fields have been cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && mMap != null) {
            enableMyLocationIfPermitted();
        }
    }
}