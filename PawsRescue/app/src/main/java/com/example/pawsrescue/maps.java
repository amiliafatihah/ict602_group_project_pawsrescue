package com.example.pawsrescue;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class maps extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final boolean USE_RETROFIT_API = true;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;

    private static final String API_URL = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.maps);

        getWindow().setStatusBarColor(Color.parseColor("#347A27"));

        // TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_maps);
        toolbar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_home) {
                Intent intent = new Intent(maps.this, homepage.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                return true;
            } else if (id == R.id.menu_report) {
                Intent intent = new Intent(maps.this, reportform.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Inisialisasi Google Maps Fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Aktifkan lokasi semasa pengguna & papar marker
        enableUserLocation();
    }

    private void loadPetsFromApi(double fallbackLat, double fallbackLng) {
        PetApiService apiService = RetrofitClient.getApiService();
        Call<List<PetPointInfo>> call = apiService.getPets();

        call.enqueue(new Callback<List<PetPointInfo>>() {
            @Override
            public void onResponse(@NonNull Call<List<PetPointInfo>> call,
                                   @NonNull Response<List<PetPointInfo>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(maps.this, "Failed to load pets (" + response.code() + ")", Toast.LENGTH_SHORT).show();
                    loadSampleMarkersNear(fallbackLat, fallbackLng);
                    return;
                }

                mMap.clear();
                for (PetPointInfo pet : response.body()) {
                    try {
                        double lat = Double.parseDouble(pet.getLatitude());
                        double lng = Double.parseDouble(pet.getLongitude());
                        LatLng position = new LatLng(lat, lng);

                        String category = pet.getCategory() != null ? pet.getCategory() : "Up for Adoption";
                        String desc = pet.getDescription() != null ? pet.getDescription() : "No description";
                        String user = pet.getUsername() != null ? pet.getUsername() : "Anonymous";
                        String date = pet.getReportDate() != null ? pet.getReportDate() : "";

                        String snippet = desc + " | By: " + user + (date.isEmpty() ? "" : " (" + date + ")");
                        addCategoryMarker(position, category, snippet);
                    } catch (NullPointerException e) {
                        Log.e("PetApi", "Invalid value for pet object: " + e.getMessage());
                    } catch (NumberFormatException e) {
                        Log.e("PetApi", "Invalid number for pet object: " + e.getMessage());
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PetPointInfo>> call, @NonNull Throwable t) {
                Toast.makeText(maps.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
                loadSampleMarkersNear(fallbackLat, fallbackLng);
            }
        });
    }

    private void enableUserLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                // Koordinat lalai di Kuala Kedah (Jalan Seri Marina) jika GPS lambat mengesan
                double baseLat = 6.1065;
                double baseLng = 100.2950;

                if (location != null) {
                    baseLat = location.getLatitude();
                    baseLng = location.getLongitude();
                }

                LatLng currentLatLng = new LatLng(baseLat, baseLng);
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15.5f));

                if (USE_RETROFIT_API) {
                    loadPetsFromApi(baseLat, baseLng);
                } else if (!API_URL.isEmpty()) {
                    loadMarkersFromServer(baseLat, baseLng);
                } else {
                    loadSampleMarkersNear(baseLat, baseLng);
                }
            });
        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableUserLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
                loadSampleMarkersNear(6.1065, 100.2950);
            }
        }
    }

    // Contoh 3 marker muncul berdekatan lokasi semasa pengguna (Kuala Kedah)
    private void loadSampleMarkersNear(double lat, double lng) {
        LatLng pos1 = new LatLng(lat + 0.0012, lng + 0.0010); // ~150m Timur Laut
        LatLng pos2 = new LatLng(lat - 0.0010, lng + 0.0014); // ~180m Tenggara
        LatLng pos3 = new LatLng(lat + 0.0008, lng - 0.0013); // ~160m Barat Laut

        addCategoryMarker(pos1, "Needs Help", "Kucing cedera di tepi jalan | Oleh: Amilia (10:30 AM)");
        addCategoryMarker(pos2, "Feeding Spot", "Stesen makanan kucing terbiar | Oleh: Sofiya (09:15 AM)");
        addCategoryMarker(pos3, "Up for Adoption", "Anak kucing 2 bulan mencari pemilik | Oleh: Wardina (08:00 AM)");
    }

    // Fungsi menarik data JSON dari backend Member 3 (fallback Volley)
    private void loadMarkersFromServer(double fallbackLat, double fallbackLng) {
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, API_URL, null,
                response -> {
                    mMap.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            double lat = obj.getDouble("latitude");
                            double lng = obj.getDouble("longitude");
                            String category = obj.optString("category", "Up for Adoption");
                            String description = obj.optString("description", "Tiada penerangan");
                            String username = obj.optString("username", "Anonymous");
                            String timestamp = obj.optString("report_date", obj.optString("created_at", ""));

                            LatLng position = new LatLng(lat, lng);
                            String snippet = description + " | Oleh: " + username + (timestamp.isEmpty() ? "" : " (" + timestamp + ")");
                            addCategoryMarker(position, category, snippet);
                        } catch (JSONException e) {
                            Log.e("VolleyApi", "JSON parse error: " + e.getMessage());
                        }
                    }
                },
                error -> {
                    Toast.makeText(maps.this, "Gagal memuatkan data peta", Toast.LENGTH_SHORT).show();
                    loadSampleMarkersNear(fallbackLat, fallbackLng);
                }
        );

        queue.add(request);
    }

    // Tetapkan warna marker mengikut 3 kategori PawsRescue
    private void addCategoryMarker(LatLng position, String category, String snippet) {
        float markerColor;

        if ("Needs Help".equalsIgnoreCase(category)) {
            markerColor = BitmapDescriptorFactory.HUE_RED;     // Merah: Kecemasan / Perlukan Bantuan
        } else if ("Feeding Spot".equalsIgnoreCase(category)) {
            markerColor = BitmapDescriptorFactory.HUE_GREEN;   // Hijau: Lokasi Makanan
        } else {
            markerColor = BitmapDescriptorFactory.HUE_AZURE;   // Biru: Untuk Diambil Angkat (Adoption)
        }

        mMap.addMarker(new MarkerOptions()
                .position(position)
                .title(category)
                .snippet(snippet)
                .icon(BitmapDescriptorFactory.defaultMarker(markerColor)));
    }
}