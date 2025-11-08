package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocationsActivity extends AppCompatActivity {

    private RecyclerView rvSavedAddresses;
    private TextView tvNoAddresses;
    private LocationsAdapter adapter;
    private List<Map<String, Object>> locationsList = new ArrayList<>();

    private ActivityResultLauncher<Intent> mapLauncher;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_locations);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        rvSavedAddresses = findViewById(R.id.rvSavedAddresses);
        tvNoAddresses = findViewById(R.id.tvNoAddresses);
        ImageView ivBack = findViewById(R.id.ivLocationsBack);
        MaterialButton btnAddNewLocation = findViewById(R.id.btnAddNewLocation);

        ivBack.setOnClickListener(v -> finish());
        setupRecyclerView();

        // Launcher to get the result from MapActivity
        mapLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == AppCompatActivity.RESULT_OK && result.getData() != null) {
                        String addressName = result.getData().getStringExtra("addressName");
                        String fullAddress = result.getData().getStringExtra("fullAddress");
                        if (addressName != null && fullAddress != null) {
                            saveNewAddressToFirestore(addressName, fullAddress);
                        }
                    }
                }
        );

        btnAddNewLocation.setOnClickListener(v -> {
            Intent intent = new Intent(LocationsActivity.this, MapActivity.class);
            mapLauncher.launch(intent);
        });

        loadSavedAddresses();
    }

    private void setupRecyclerView() {
        adapter = new LocationsAdapter(locationsList, location -> {
            // When an item is clicked, return it to the MenuActivity
            Intent resultIntent = new Intent();
            resultIntent.putExtra("addressName", (String) location.get("name"));
            resultIntent.putExtra("fullAddress", (String) location.get("address"));
            setResult(RESULT_OK, resultIntent);
            finish();
        });
        rvSavedAddresses.setLayoutManager(new LinearLayoutManager(this));
        rvSavedAddresses.setAdapter(adapter);
    }

    private void loadSavedAddresses() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        mFirestore.collection("usuarios").document(user.getUid())
                .collection("direcciones").orderBy("name")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    locationsList.clear();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        locationsList.add(document.getData());
                    }
                    adapter.notifyDataSetChanged();
                    updateUI();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar direcciones", Toast.LENGTH_SHORT).show());
    }

    private void saveNewAddressToFirestore(String name, String address) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        Map<String, Object> addressData = new HashMap<>();
        addressData.put("name", name);
        addressData.put("address", address);

        mFirestore.collection("usuarios").document(user.getUid())
                .collection("direcciones").add(addressData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Dirección guardada con éxito", Toast.LENGTH_SHORT).show();
                    // Refresh the list with the new address
                    loadSavedAddresses();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al guardar la dirección", Toast.LENGTH_SHORT).show());
    }

    private void updateUI() {
        if (locationsList.isEmpty()) {
            rvSavedAddresses.setVisibility(View.GONE);
            tvNoAddresses.setVisibility(View.VISIBLE);
        } else {
            rvSavedAddresses.setVisibility(View.VISIBLE);
            tvNoAddresses.setVisibility(View.GONE);
        }
    }
}
