package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.google.firebase.firestore.WriteBatch;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PaymentActivity extends AppCompatActivity {

    private static final String TAG = "PaymentActivity";

    private RadioGroup rgPaymentMethod;
    private LinearLayout layoutCardDetails;
    private RecyclerView rvOrderSummary;
    private OrderSummaryAdapter summaryAdapter;
    private List<CartItem> cartItemList = new ArrayList<>();

    private TextView tvSummarySubtotal, tvSummaryDelivery, tvSummaryDiscount, tvSummaryTotal, tvDeliveryAddress;
    private View layoutSummaryDiscount;
    private MaterialButton btnPay;

    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;
    private String currentUserId;

    private double totalAmount, subtotal, discount;
    private final double DELIVERY_FEE = 2.50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            finish();
            return;
        }
        currentUserId = currentUser.getUid();

        initializeViews();
        loadUserDefaultAddress();

        Intent intent = getIntent();
        totalAmount = intent.getDoubleExtra("TOTAL_AMOUNT", 0.0);
        subtotal = intent.getDoubleExtra("SUBTOTAL", 0.0);
        discount = intent.getDoubleExtra("DISCOUNT", 0.0);

        setupPaymentMethodToggle();
        setupSummaryRecyclerView();
        populateSummaryDetails();
        loadCartItems();

        btnPay.setOnClickListener(v -> placeOrder());
        findViewById(R.id.iv_back_arrow_payment).setOnClickListener(v -> finish());
    }

    private void initializeViews() {
        rgPaymentMethod = findViewById(R.id.rg_payment_method);
        layoutCardDetails = findViewById(R.id.layout_card_details);
        rvOrderSummary = findViewById(R.id.rv_order_summary);
        tvSummarySubtotal = findViewById(R.id.tv_summary_subtotal);
        tvSummaryDelivery = findViewById(R.id.tv_summary_delivery);
        tvSummaryDiscount = findViewById(R.id.tv_summary_discount);
        tvSummaryTotal = findViewById(R.id.tv_summary_total);
        layoutSummaryDiscount = findViewById(R.id.layout_summary_discount);
        tvDeliveryAddress = findViewById(R.id.tv_delivery_address);
        btnPay = findViewById(R.id.btn_pay);
    }

    private void loadUserDefaultAddress() {
        mFirestore.collection("usuarios").document(currentUserId).collection("addresses")
                .whereEqualTo("default", true)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        Address defaultAddress = queryDocumentSnapshots.getDocuments().get(0).toObject(Address.class);
                        if (defaultAddress != null) {
                            tvDeliveryAddress.setText(defaultAddress.getFullAddress());
                        } else {
                             tvDeliveryAddress.setText("No hay dirección predeterminada");
                        }
                    } else {
                        tvDeliveryAddress.setText("No se ha establecido una dirección");
                    }
                });
    }

    private void setupPaymentMethodToggle() {
        rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rb_credit_card) {
                layoutCardDetails.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.rb_cash) {
                layoutCardDetails.setVisibility(View.GONE);
            }
        });
    }

    private void setupSummaryRecyclerView() {
        summaryAdapter = new OrderSummaryAdapter(cartItemList);
        rvOrderSummary.setLayoutManager(new LinearLayoutManager(this));
        rvOrderSummary.setAdapter(summaryAdapter);
    }

    private void populateSummaryDetails() {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));

        tvSummarySubtotal.setText(format.format(subtotal));
        tvSummaryDelivery.setText(format.format(DELIVERY_FEE));
        tvSummaryTotal.setText(format.format(totalAmount));

        if (discount > 0) {
            layoutSummaryDiscount.setVisibility(View.VISIBLE);
            tvSummaryDiscount.setText("- " + format.format(discount));
        } else {
            layoutSummaryDiscount.setVisibility(View.GONE);
        }
    }

    private void loadCartItems() {
        mFirestore.collection("usuarios").document(currentUserId).collection("cart")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        cartItemList.clear();
                        for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                            cartItemList.add(document.toObject(CartItem.class));
                        }
                        summaryAdapter.notifyDataSetChanged();
                    } else {
                         Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show();
                         finish();
                    }
                })
                .addOnFailureListener(e -> {
                     Toast.makeText(this, "Error al cargar resumen", Toast.LENGTH_SHORT).show();
                     finish();
                });
    }

    private void placeOrder() {
        String address = tvDeliveryAddress.getText().toString();
        if (address.contains("No se ha establecido")) {
            Toast.makeText(this, "Por favor, establece una dirección de entrega primero", Toast.LENGTH_LONG).show();
            return;
        }

        int selectedPaymentId = rgPaymentMethod.getCheckedRadioButtonId();
        RadioButton selectedRadioButton = findViewById(selectedPaymentId);
        String paymentMethod = selectedRadioButton.getText().toString();

        if (selectedPaymentId == R.id.rb_credit_card) {
            Toast.makeText(this, "Simulando validación de tarjeta...", Toast.LENGTH_SHORT).show();
        }

        Order order = new Order(currentUserId, cartItemList, totalAmount, address, paymentMethod, "Preparando");

        mFirestore.collection("orders").add(order)
                .addOnSuccessListener(documentReference -> {
                    Log.d(TAG, "Order placed with ID: " + documentReference.getId());
                    clearCart();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error placing order", e);
                    Toast.makeText(PaymentActivity.this, "Error al procesar el pedido", Toast.LENGTH_SHORT).show();
                });
    }

    private void clearCart() {
        WriteBatch batch = mFirestore.batch();
        mFirestore.collection("usuarios").document(currentUserId).collection("cart").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        batch.delete(document.getReference());
                    }
                    batch.commit().addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "Cart cleared successfully.");
                        Intent intent = new Intent(PaymentActivity.this, OrderProcessingActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }).addOnFailureListener(e -> Log.e(TAG, "Error clearing cart", e));
                });
    }
}
