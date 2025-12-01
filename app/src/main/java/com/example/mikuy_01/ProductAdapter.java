package com.example.mikuy_01;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;
    private Context context;
    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = new ArrayList<>(productList); // Create a mutable copy
        this.mFirestore = FirebaseFirestore.getInstance();
        this.mAuth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvName.setText(product.getName());
        holder.tvDescription.setText(product.getDescription());
        holder.tvRating.setText(product.getRating());

        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
        holder.tvPrice.setText(format.format(product.getPrice()));

        String imageName = product.getImageName();
        if (imageName != null && !imageName.isEmpty()) {
            int imageResId = context.getResources().getIdentifier(imageName, "drawable", context.getPackageName());
            Glide.with(context).load(imageResId).placeholder(R.drawable.burger_placeholder).error(R.drawable.burger_placeholder).into(holder.ivProductImage);
        } else {
            holder.ivProductImage.setImageResource(R.drawable.burger_placeholder);
        }

        if (product.getTag() != null && !product.getTag().isEmpty()) {
            holder.tvTag.setText(product.getTag());
            holder.tvTag.setVisibility(View.VISIBLE);
        } else {
            holder.tvTag.setVisibility(View.GONE);
        }

        holder.btnAddToCart.setOnClickListener(v -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                addProductToCart(product, currentUser.getUid());
            } else {
                Toast.makeText(context, "Por favor, inicie sesión para añadir productos", Toast.LENGTH_SHORT).show();
                context.startActivity(new Intent(context, iniciar_sesion.class));
            }
        });
    }

    private void addProductToCart(Product product, String userId) {
        DocumentReference cartRef = mFirestore.collection("usuarios").document(userId).collection("cart").document(product.getName());

        cartRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult() != null && task.getResult().exists()) {
                    long currentQuantity = task.getResult().getLong("quantity");
                    cartRef.update("quantity", currentQuantity + 1)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Añadido al carrito", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(context, "Error al actualizar", Toast.LENGTH_SHORT).show());
                } else {
                    CartItem cartItem = new CartItem(product.getName(), product.getName(), product.getPrice(), product.getImageName(), 1);
                    cartRef.set(cartItem)
                            .addOnSuccessListener(aVoid -> Toast.makeText(context, "Añadido al carrito", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(context, "Error al añadir", Toast.LENGTH_SHORT).show());
                }
            } else {
                Log.e("ProductAdapter", "Error checking cart", task.getException());
            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public void updateProducts(List<Product> newProductList) {
        this.productList.clear();
        this.productList.addAll(newProductList);
        notifyDataSetChanged(); // This is the simplest way to refresh
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProductImage, ivFavorite;
        TextView tvName, tvDescription, tvRating, tvPrice, tvTag;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProductImage = itemView.findViewById(R.id.iv_product_image);
            ivFavorite = itemView.findViewById(R.id.iv_favorite);
            tvName = itemView.findViewById(R.id.tv_product_name);
            tvDescription = itemView.findViewById(R.id.tv_product_description);
            tvRating = itemView.findViewById(R.id.tv_product_rating);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvTag = itemView.findViewById(R.id.tv_product_tag);
            btnAddToCart = itemView.findViewById(R.id.btn_add_to_cart);
        }
    }
}
