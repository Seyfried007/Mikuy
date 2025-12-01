package com.example.mikuy_01;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private Context context;

    public OrderHistoryAdapter(Context context, List<Order> orderList) {
        this.context = context;
        this.orderList = orderList;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        // --- Defensive Coding --- 

        // Format Date (Check for null timestamp)
        if (order.getTimestamp() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM, yyyy", new Locale("es", "ES"));
            holder.tvOrderDate.setText(sdf.format(order.getTimestamp()));
        } else {
            holder.tvOrderDate.setText("Fecha no disponible");
        }

        // Set Order ID (Check for null userId)
        if (order.getUserId() != null && order.getUserId().length() >= 8) {
            holder.tvOrderId.setText("ID: " + order.getUserId().substring(0, 8).toUpperCase());
        } else {
            holder.tvOrderId.setText("ID no disponible");
        }

        // Set Total Amount
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("es", "PE"));
        holder.tvOrderTotal.setText(format.format(order.getTotalAmount()));

        // Set Status and Color (Check for null status)
        String status = order.getStatus() != null ? order.getStatus() : "Desconocido";
        holder.tvOrderStatus.setText(status);
        
        GradientDrawable statusBackground = (GradientDrawable) holder.tvOrderStatus.getBackground().mutate();

        int statusColor;
        switch (status) {
            case "En camino":
                statusColor = ContextCompat.getColor(context, R.color.status_on_the_way);
                break;
            case "Entregado":
                statusColor = ContextCompat.getColor(context, R.color.status_delivered);
                break;
            case "Preparando":
                 statusColor = ContextCompat.getColor(context, R.color.status_preparing);
                 break;
            default: // "Desconocido" or any other status
                statusColor = ContextCompat.getColor(context, R.color.dark_gray);
                break;
        }
        statusBackground.setColor(statusColor);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderDate, tvOrderTotal, tvOrderId, tvOrderStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderDate = itemView.findViewById(R.id.tv_order_date);
            tvOrderTotal = itemView.findViewById(R.id.tv_order_total);
            tvOrderId = itemView.findViewById(R.id.tv_order_id);
            tvOrderStatus = itemView.findViewById(R.id.tv_order_status);
        }
    }
}
