package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public class AddressListActivity extends AppCompatActivity implements AddressListAdapter.OnAddressSelectedListener {

    private RecyclerView rvAddresses;
    private AddressListAdapter adapter;
    private List<Address> addressList = new ArrayList<>();

    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_list);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        currentUserId = currentUser.getUid();

        MaterialToolbar toolbar = findViewById(R.id.toolbar_address_list);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvAddresses = findViewById(R.id.rv_addresses);
        rvAddresses.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AddressListAdapter(this, addressList, this);
        rvAddresses.setAdapter(adapter);

        MaterialButton btnAddNewAddress = findViewById(R.id.btn_add_new_address);
        btnAddNewAddress.setOnClickListener(v -> {
            // We will create this activity in the next step
            startActivity(new Intent(this, AddAddressActivity.class)); 
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAddresses();
    }

    private void loadAddresses() {
        mFirestore.collection("usuarios").document(currentUserId).collection("addresses")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    addressList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Address address = document.toObject(Address.class);
                        address.setId(document.getId());
                        addressList.add(address);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar direcciones", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onAddressSelected(Address selectedAddress) {
        // Update the default address in Firestore
        WriteBatch batch = mFirestore.batch();

        // 1. Unset the old default
        for (Address addr : addressList) {
            if (addr.isDefault() && !addr.getId().equals(selectedAddress.getId())) {
                DocumentReference docRef = mFirestore.collection("usuarios").document(currentUserId).collection("addresses").document(addr.getId());
                batch.update(docRef, "default", false);
            }
        }

        // 2. Set the new default
        DocumentReference selectedDocRef = mFirestore.collection("usuarios").document(currentUserId).collection("addresses").document(selectedAddress.getId());
        batch.update(selectedDocRef, "default", true);

        batch.commit().addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Dirección predeterminada actualizada", Toast.LENGTH_SHORT).show();
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Error al actualizar la dirección", Toast.LENGTH_SHORT).show();
        });
    }
}
