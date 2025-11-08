package com.example.mikuy_01;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.common.api.Status;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.Autocomplete;
import com.google.android.libraries.places.widget.AutocompleteActivity;
import com.google.android.libraries.places.widget.model.AutocompleteActivityMode;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private GoogleMap mMap;
    private Marker selectedLocationMarker;
    private String selectedAddress;
    private LatLng selectedLatLng;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    private TextView tvAddressSearch;
    private EditText etLocationName;
    private ActivityResultLauncher<Intent> autocompleteLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        tvAddressSearch = findViewById(R.id.tvAddressSearch);
        etLocationName = findViewById(R.id.etLocationName);
        ImageView ivBack = findViewById(R.id.ivBack);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initializePlaces();

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupAutocompleteLauncher();
        setupSearchListener();
        setupSaveButton();
        setupMyLocationButton();
        ivBack.setOnClickListener(v -> finish());
    }

    private void initializePlaces() {
        try {
            ApplicationInfo ai = getPackageManager().getApplicationInfo(getPackageName(), PackageManager.GET_META_DATA);
            Bundle bundle = ai.metaData;
            if (bundle != null) {
                String apiKey = bundle.getString("com.google.android.geo.API_KEY");
                if (apiKey != null && !apiKey.isEmpty() && !Places.isInitialized()) {
                    Places.initialize(getApplicationContext(), apiKey);
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Failed to load meta-data, NameNotFound: " + e.getMessage());
            Toast.makeText(this, "Error de configuración de API", Toast.LENGTH_LONG).show();
        }
    }

    private void setupAutocompleteLauncher() {
        autocompleteLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Place place = Autocomplete.getPlaceFromIntent(result.getData());
                        selectedAddress = place.getAddress();
                        selectedLatLng = place.getLatLng();
                        tvAddressSearch.setText(selectedAddress);
                        if (selectedLatLng != null) {
                            moveCamera(selectedLatLng, 15f);
                            addOrMoveMarker(selectedLatLng, selectedAddress);
                        }
                    } else if (result.getResultCode() == AutocompleteActivity.RESULT_ERROR) {
                        Status status = Autocomplete.getStatusFromIntent(result.getData());
                        Log.i(TAG, status.getStatusMessage() != null ? status.getStatusMessage() : "Unknown error");
                        Toast.makeText(this, "Error al buscar lugar", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupSearchListener() {
        tvAddressSearch.setOnClickListener(v -> {
            List<Place.Field> fields = Arrays.asList(Place.Field.ID, Place.Field.ADDRESS, Place.Field.LAT_LNG);
            Intent intent = new Autocomplete.IntentBuilder(AutocompleteActivityMode.OVERLAY, fields)
                    .setCountry("PE")
                    .build(this);
            autocompleteLauncher.launch(intent);
        });
    }

    private void setupSaveButton() {
        findViewById(R.id.btnSaveLocation).setOnClickListener(v -> {
            String locationName = etLocationName.getText().toString().trim();
            if (selectedAddress == null || selectedAddress.isEmpty()) {
                Toast.makeText(this, "Por favor, selecciona una dirección", Toast.LENGTH_SHORT).show();
                return;
            }
            if (locationName.isEmpty()) {
                Toast.makeText(this, "Por favor, asigna un nombre al lugar", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent resultIntent = new Intent();
            resultIntent.putExtra("addressName", locationName);
            resultIntent.putExtra("fullAddress", selectedAddress);
            setResult(RESULT_OK, resultIntent);
            finish();
        });
    }

    private void setupMyLocationButton() {
        findViewById(R.id.fabMyLocation).setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                zoomToCurrentUserLocation();
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        LatLng peru = new LatLng(-12.046374, -77.042793);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(peru, 10f));
        checkLocationPermission();

        mMap.setOnMapClickListener(latLng -> {
            addOrMoveMarker(latLng, null);
            getAddressFromLatLng(latLng);
        });
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            enableMyLocation();
        }
    }

    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        mMap.setMyLocationEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);
    }

    @SuppressLint("MissingPermission")
    private void zoomToCurrentUserLocation() {
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                moveCamera(currentLatLng, 15f);
                getAddressFromLatLng(currentLatLng);
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación actual. Asegúrate de tener el GPS activado.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void getAddressFromLatLng(LatLng latLng) {
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        selectedLatLng = latLng;
        try {
            List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
            if (addresses != null && !addresses.isEmpty()) {
                selectedAddress = addresses.get(0).getAddressLine(0);
                tvAddressSearch.setText(selectedAddress);
                addOrMoveMarker(latLng, selectedAddress);
            } else {
                selectedAddress = "Ubicación sin nombre";
                tvAddressSearch.setText(selectedAddress);
            }
        } catch (IOException e) {
            Log.e(TAG, "Geocoder error", e);
            selectedAddress = "Dirección no encontrada";
            tvAddressSearch.setText(selectedAddress);
        }
    }

    private void addOrMoveMarker(LatLng latLng, String title) {
        if (selectedLocationMarker == null) {
            selectedLocationMarker = mMap.addMarker(new MarkerOptions().position(latLng).title(title));
        } else {
            selectedLocationMarker.setPosition(latLng);
            selectedLocationMarker.setTitle(title);
        }
        if (title != null) {
            selectedLocationMarker.showInfoWindow();
        }
    }

    private void moveCamera(LatLng latLng, float zoom) {
        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, zoom));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
                zoomToCurrentUserLocation();
            } else {
                Toast.makeText(this, "El permiso de ubicación es necesario para usar esta función", Toast.LENGTH_LONG).show();
            }
        }
    }
}
