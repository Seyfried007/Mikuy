package com.example.mikuy_01;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.text.TextUtils;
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
import com.google.android.gms.maps.model.LatLng;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class AddAddressActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    private TextView tvSelectedAddress;
    private TextInputEditText etAddressName;
    private MaterialButton btnSaveLocation;

    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    private LatLng currentMapCenter;
    private final LatLng LIMA_CENTER = new LatLng(-12.046374, -77.042793);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_address);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_add_address);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvSelectedAddress = findViewById(R.id.tv_selected_address);
        etAddressName = findViewById(R.id.et_address_name);
        btnSaveLocation = findViewById(R.id.btn_save_location);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnSaveLocation.setOnClickListener(v -> saveAddress());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(LIMA_CENTER, 12));

        checkAndEnableMyLocation();

        mMap.setOnCameraIdleListener(() -> {
            currentMapCenter = mMap.getCameraPosition().target;
            getAddressFromLatLng(currentMapCenter);
        });
    }

    private void checkAndEnableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));
                }
            });
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, now enable my location
                checkAndEnableMyLocation();
            } else {
                Toast.makeText(this, "Permiso denegado. Se usará la ubicación por defecto.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void getAddressFromLatLng(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<android.location.Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                android.location.Address address = addresses.get(0);
                tvSelectedAddress.setText(address.getAddressLine(0));
            } else {
                tvSelectedAddress.setText("Dirección no encontrada");
            }
        } catch (IOException e) {
            e.printStackTrace();
            tvSelectedAddress.setText("Error al obtener la dirección");
        }
    }

    private void saveAddress() {
        String name = etAddressName.getText().toString().trim();
        String fullAddress = tvSelectedAddress.getText().toString();

        if (TextUtils.isEmpty(name) || currentMapCenter == null || fullAddress.contains("Error") || fullAddress.contains("no encontrada")) {
            Toast.makeText(this, "Por favor, asigne un nombre y seleccione una dirección válida", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }

        GeoPoint location = new GeoPoint(currentMapCenter.latitude, currentMapCenter.longitude);
        com.example.mikuy_01.Address newAddress = new com.example.mikuy_01.Address(null, name, fullAddress, location, false);

        mFirestore.collection("usuarios").document(currentUser.getUid()).collection("addresses")
                .add(newAddress)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Dirección guardada", Toast.LENGTH_SHORT).show();
                    mFirestore.collection("usuarios").document(currentUser.getUid()).collection("addresses").limit(2).get()
                            .addOnSuccessListener(c -> {
                                if (c.size() == 1) {
                                    documentReference.update("default", true);
                                }
                            });
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al guardar la dirección", Toast.LENGTH_SHORT).show();
                });
    }
}
