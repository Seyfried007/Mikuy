package com.example.mikuy_01;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductListActivity extends AppCompatActivity {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();
    private FirebaseFirestore mFirestore;

    private TextView tvCategoryTitle, tvCategorySubtitle;
    private ImageView ivCategoryBanner;
    private SearchView svProductSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        mFirestore = FirebaseFirestore.getInstance();

        String category = getIntent().getStringExtra("CATEGORY");
        if (category == null || category.isEmpty()) {
            Toast.makeText(this, "Categoría no especificada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializeViews(category);
        setupRecyclerView();
        setupSearch(category);
        loadCategorySpecifics(category);

        findViewById(R.id.toolbar_product_list).setOnClickListener(v -> finish());

        loadProductsFromFirestore(category);
    }

    private void initializeViews(String category) {
        tvCategoryTitle = findViewById(R.id.tv_category_title);
        tvCategorySubtitle = findViewById(R.id.tv_category_subtitle);
        ivCategoryBanner = findViewById(R.id.iv_category_banner);
        svProductSearch = findViewById(R.id.sv_product_search);
        rvProducts = findViewById(R.id.rv_products);

        tvCategoryTitle.setText(category);
    }

    private void setupRecyclerView() {
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(this, new ArrayList<>());
        rvProducts.setAdapter(adapter);
    }

    private void setupSearch(String category) {
        svProductSearch.setQueryHint("Buscar en " + category + "...");
        svProductSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterProducts(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterProducts(newText);
                return false;
            }
        });
    }

    private void loadCategorySpecifics(String category) {
        int bannerResId = 0;
        String subtitle = "";

        switch (category.toLowerCase(Locale.ROOT)) {
            case "hamburguesas":
                bannerResId = R.drawable.hamburguesa_logo;
                subtitle = "Las mejores de la ciudad";
                break;
            case "empanadas":
                bannerResId = R.drawable.empanada_logo; // Asegúrate que este drawable existe
                subtitle = "Recién horneadas para ti";
                break;
            case "pizzas":
                bannerResId = R.drawable.pizza_logo;
                subtitle = "La pizza que te encanta";
                break;
            case "donas":
                bannerResId = R.drawable.dona_logo;
                subtitle = "Dulces y esponjosas";
                break;
             case "sushi":
                bannerResId = R.drawable.sushi_logo;
                subtitle = "Tradición y sabor";
                break;
            case "postres":
                bannerResId = R.drawable.postre_logo;
                subtitle = "El toque dulce del día";
                break;
        }

        if (bannerResId != 0) {
            ivCategoryBanner.setImageResource(bannerResId);
            ivCategoryBanner.setVisibility(ImageView.VISIBLE);
        }

        if (!subtitle.isEmpty()) {
            tvCategorySubtitle.setText(subtitle);
            tvCategorySubtitle.setVisibility(TextView.VISIBLE);
        }
    }

    private void loadProductsFromFirestore(String category) {
        mFirestore.collection("products")
                .whereEqualTo("category", category)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        productList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            productList.add(document.toObject(Product.class));
                        }
                        adapter.updateProducts(productList);
                    } else {
                        Toast.makeText(ProductListActivity.this, "No hay productos en esta categoría", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ProductListActivity.this, "Error al cargar los productos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void filterProducts(String text) {
        List<Product> filteredList = new ArrayList<>();
        for (Product item : productList) {
            if (item.getName().toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT))) {
                filteredList.add(item);
            }
        }
        adapter.updateProducts(filteredList);
    }
}
