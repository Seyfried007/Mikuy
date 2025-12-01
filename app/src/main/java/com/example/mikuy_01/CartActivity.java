package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity implements CartAdapter.OnCartItemChangeListener, PromoCodeDialogFragment.OnPromoCodeAppliedListener {

    private RecyclerView rvCartItems;
    private CartAdapter adapter;
    private List<CartItem> cartItemList = new ArrayList<>();
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;
    private String currentUserId;

    private TextView tvSubtotal, tvDeliveryFee, tvTotalPrice, tvDiscountAmount, tvPromoCodeButton;
    private View layoutDiscount;
    private MaterialButton btnProceedToPayment;

    private static final double DELIVERY_FEE = 2.50;
    private PromoCode appliedPromoCode = null;
    private double totalAmount = 0;
    private double subtotal = 0;
    private double discountAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initializeViews();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Inicie sesión para ver su carrito", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, iniciar_sesion.class));
            finish();
            return;
        }
        currentUserId = currentUser.getUid();

        setupRecyclerView();
        setupClickListeners();

        loadCartItems();
    }

    private void initializeViews() {
        rvCartItems = findViewById(R.id.rv_cart_items);
        tvSubtotal = findViewById(R.id.tv_subtotal);
        tvDeliveryFee = findViewById(R.id.tv_delivery_fee);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        tvDiscountAmount = findViewById(R.id.tv_discount_amount);
        layoutDiscount = findViewById(R.id.layout_discount);
        tvPromoCodeButton = findViewById(R.id.tv_promo_code);
        btnProceedToPayment = findViewById(R.id.btn_proceed_to_payment);
    }

    private void setupRecyclerView() {
        adapter = new CartAdapter(this, cartItemList, currentUserId, this);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        rvCartItems.setAdapter(adapter);
    }

    private void setupClickListeners() {
        findViewById(R.id.iv_back_arrow_cart).setOnClickListener(v -> finish());

        tvPromoCodeButton.setOnClickListener(v -> {
            if (appliedPromoCode == null) {
                PromoCodeDialogFragment dialogFragment = new PromoCodeDialogFragment();
                dialogFragment.show(getSupportFragmentManager(), "PromoCodeDialogFragment");
            }
        });

        btnProceedToPayment.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(CartActivity.this, PaymentActivity.class);
            intent.putExtra("TOTAL_AMOUNT", totalAmount);
            intent.putExtra("SUBTOTAL", subtotal);
            intent.putExtra("DISCOUNT", discountAmount);
            startActivity(intent);
        });
    }

    private void loadCartItems() {
        mFirestore.collection("usuarios").document(currentUserId).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartItemList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        CartItem item = document.toObject(CartItem.class);
                        cartItemList.add(item);
                    }
                    adapter.notifyDataSetChanged();
                    calculateTotals();
                });
    }

    private void calculateTotals() {
        subtotal = 0;
        for (CartItem item : cartItemList) {
            subtotal += item.getPrice() * item.getQuantity();
        }

        discountAmount = 0;
        if (appliedPromoCode != null) {
            discountAmount = subtotal * (appliedPromoCode.getDiscountPercentage() / 100.0);
            layoutDiscount.setVisibility(View.VISIBLE);
        } else {
            layoutDiscount.setVisibility(View.GONE);
        }

        totalAmount = subtotal - discountAmount + DELIVERY_FEE;

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
        tvSubtotal.setText(format.format(subtotal));
        tvDeliveryFee.setText(format.format(DELIVERY_FEE));
        tvDiscountAmount.setText("- " + format.format(discountAmount));
        tvTotalPrice.setText(format.format(totalAmount));
    }

    @Override
    public void onCartItemChanged() {
        loadCartItems();
    }

    @Override
    public void onPromoCodeApplied(String code) {
        mFirestore.collection("promo_codes").document(code).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        appliedPromoCode = documentSnapshot.toObject(PromoCode.class);
                        Toast.makeText(this, "Código aplicado!", Toast.LENGTH_SHORT).show();
                        calculateTotals();
                        updatePromoUI();
                    } else {
                        appliedPromoCode = null;
                        Toast.makeText(this, "Código inválido", Toast.LENGTH_SHORT).show();
                        calculateTotals();
                    }
                });
    }

    private void updatePromoUI() {
        if (appliedPromoCode != null) {
            tvPromoCodeButton.setText("Código " + appliedPromoCode.getCode() + " aplicado (" + appliedPromoCode.getDiscountPercentage() + "%)");
            tvPromoCodeButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_check_circle, 0, R.drawable.ic_close, 0);
            
            tvPromoCodeButton.setOnClickListener(v -> {
                appliedPromoCode = null;
                calculateTotals();
                tvPromoCodeButton.setText("¿Tienes un código promocional?");
                tvPromoCodeButton.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_promo_tag, 0, 0, 0);
                // Re-set original listener to open the dialog
                setupClickListeners(); 
            });
        }
    }
}
