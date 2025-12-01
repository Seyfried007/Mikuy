package com.example.mikuy_01;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class OrderSummaryAdapter extends RecyclerView.Adapter<OrderSummaryAdapter.SummaryViewHolder> {

    private List<CartItem> itemList;

    public OrderSummaryAdapter(List<CartItem> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public SummaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_summary, parent, false);
        return new SummaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SummaryViewHolder holder, int position) {
        CartItem item = itemList.get(position);
        holder.tvName.setText(item.getName());
        holder.tvQuantity.setText(item.getQuantity() + "x");
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
        holder.tvPrice.setText(format.format(item.getPrice() * item.getQuantity()));
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class SummaryViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuantity, tvName, tvPrice;

        public SummaryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuantity = itemView.findViewById(R.id.tv_summary_item_quantity);
            tvName = itemView.findViewById(R.id.tv_summary_item_name);
            tvPrice = itemView.findViewById(R.id.tv_summary_item_price);
        }
    }
}
