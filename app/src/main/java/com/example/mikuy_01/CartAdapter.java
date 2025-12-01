package com.example.mikuy_01;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private List<CartItem> cartItemList;
    private Context context;
    private FirebaseFirestore firestore;
    private String userId;
    private OnCartItemChangeListener listener;

    public interface OnCartItemChangeListener {
        void onCartItemChanged();
    }

    public CartAdapter(Context context, List<CartItem> cartItemList, String userId, OnCartItemChangeListener listener) {
        this.context = context;
        this.cartItemList = cartItemList;
        this.firestore = FirebaseFirestore.getInstance();
        this.userId = userId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItemList.get(position);

        holder.tvName.setText(item.getName());
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
        holder.tvPrice.setText(format.format(item.getPrice()));

        int imageResId = context.getResources().getIdentifier(item.getImageName(), "drawable", context.getPackageName());
        Glide.with(context).load(imageResId).into(holder.ivImage);

        holder.btnIncrease.setOnClickListener(v -> updateQuantity(item, item.getQuantity() + 1));
        holder.btnDecrease.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                updateQuantity(item, item.getQuantity() - 1);
            } else {
                deleteItem(item);
            }
        });
        holder.btnDelete.setOnClickListener(v -> deleteItem(item));
    }

    private void updateQuantity(CartItem item, int newQuantity) {
        firestore.collection("usuarios").document(userId).collection("cart").document(item.getProductId())
                .update("quantity", newQuantity)
                .addOnSuccessListener(aVoid -> listener.onCartItemChanged());
    }

    private void deleteItem(CartItem item) {
        firestore.collection("usuarios").document(userId).collection("cart").document(item.getProductId())
                .delete()
                .addOnSuccessListener(aVoid -> listener.onCartItemChanged());
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvPrice, tvQuantity;
        MaterialButton btnIncrease, btnDecrease;
        ImageButton btnDelete;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_cart_item_image);
            tvName = itemView.findViewById(R.id.tv_cart_item_name);
            tvPrice = itemView.findViewById(R.id.tv_cart_item_price);
            tvQuantity = itemView.findViewById(R.id.tv_item_quantity);
            btnIncrease = itemView.findViewById(R.id.btn_increase_quantity);
            btnDecrease = itemView.findViewById(R.id.btn_decrease_quantity);
            btnDelete = itemView.findViewById(R.id.btn_delete_item);
        }
    }
}
