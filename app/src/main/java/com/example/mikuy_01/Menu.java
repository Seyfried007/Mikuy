package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class Menu extends AppCompatActivity implements View.OnClickListener {

    private TextView tvLocation;
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        tvLocation = findViewById(R.id.tvLocation);
        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        setupBottomNavigation();
        setupCategoryListeners();
        setupLocationClickListener();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserDefaultAddress();
    }

    private void loadUserDefaultAddress() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            mFirestore.collection("usuarios").document(currentUser.getUid()).collection("addresses")
                    .whereEqualTo("default", true)
                    .limit(1)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Default address found
                            Address defaultAddress = queryDocumentSnapshots.getDocuments().get(0).toObject(Address.class);
                            if (defaultAddress != null) {
                                tvLocation.setText(defaultAddress.getFullAddress());
                            }
                        } else {
                            // No default address, set generic text
                            tvLocation.setText("Gestionar Ubicaciones");
                        }
                    })
                    .addOnFailureListener(e -> tvLocation.setText("Error al cargar dirección"));
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_cart) {
                startActivity(new Intent(Menu.this, CartActivity.class));
                return true;
            } else if (itemId == R.id.nav_orders) {
                startActivity(new Intent(Menu.this, OrdersActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(Menu.this, perfil.class));
                return true;
            }
            return false;
        });
    }

    private void setupLocationClickListener() {
        findViewById(R.id.ivLocation).setOnClickListener(v -> openAddressManagement());
        tvLocation.setOnClickListener(v -> openAddressManagement());
    }

    private void openAddressManagement() {
        startActivity(new Intent(this, AddressListActivity.class));
    }

    private void setupCategoryListeners() {
        findViewById(R.id.card_empanadas).setOnClickListener(this);
        findViewById(R.id.card_hamburguesas).setOnClickListener(this);
        findViewById(R.id.card_pizzas).setOnClickListener(this);
        findViewById(R.id.card_postres).setOnClickListener(this);
        findViewById(R.id.card_donas).setOnClickListener(this);
        findViewById(R.id.card_sushi).setOnClickListener(this);
        findViewById(R.id.category_bebidas).setOnClickListener(this);
        findViewById(R.id.category_snacks).setOnClickListener(this);
        findViewById(R.id.category_pasteles).setOnClickListener(this);
        findViewById(R.id.category_helados).setOnClickListener(this);
        findViewById(R.id.category_dulces).setOnClickListener(this);
        findViewById(R.id.category_licoreria).setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        String category = "";
        int viewId = v.getId();

        if (viewId == R.id.card_empanadas) category = "Empanadas";
        else if (viewId == R.id.card_hamburguesas) category = "Hamburguesas";
        else if (viewId == R.id.card_pizzas) category = "Pizzas";
        else if (viewId == R.id.card_postres) category = "Postres";
        else if (viewId == R.id.card_donas) category = "Donas";
        else if (viewId == R.id.card_sushi) category = "Sushi";
        else if (viewId == R.id.category_bebidas) category = "Bebidas";
        else if (viewId == R.id.category_snacks) category = "Snacks";
        else if (viewId == R.id.category_pasteles) category = "Pasteles";
        else if (viewId == R.id.category_helados) category = "Helados";
        else if (viewId == R.id.category_dulces) category = "Dulces";
        else if (viewId == R.id.category_licoreria) category = "Licoreria";

        if (!category.isEmpty()) {
            openProductList(category);
        }
    }

    private void openProductList(String category) {
        Intent intent = new Intent(Menu.this, ProductListActivity.class);
        intent.putExtra("CATEGORY", category);
        startActivity(intent);
    }
}
