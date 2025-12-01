package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {

    private RecyclerView rvOrdersHistory;
    private OrderHistoryAdapter adapter;
    private List<Order> orderList = new ArrayList<>();
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvOrdersHistory = findViewById(R.id.rv_orders_history);
        rvOrdersHistory.setLayoutManager(new LinearLayoutManager(this));

        adapter = new OrderHistoryAdapter(this, orderList);
        rvOrdersHistory.setAdapter(adapter);

        findViewById(R.id.iv_back_arrow_orders).setOnClickListener(v -> finish());

        loadOrderHistory();
    }

    private void loadOrderHistory() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            mFirestore.collection("orders")
                    .whereEqualTo("userId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            orderList.clear();
                            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                                Order order = document.toObject(Order.class);
                                orderList.add(order);
                            }
                            adapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(this, "No tienes pedidos anteriores", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al cargar el historial", Toast.LENGTH_SHORT).show();
                    });
        } else {
            // Should not happen if logic is correct, but as a fallback
            startActivity(new Intent(this, iniciar_sesion.class));
            finish();
        }
    }
}
