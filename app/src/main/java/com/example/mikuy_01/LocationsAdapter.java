package com.example.mikuy_01;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class LocationsAdapter extends RecyclerView.Adapter<LocationsAdapter.LocationViewHolder> {

    private List<Map<String, Object>> locations;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Map<String, Object> location);
    }

    public LocationsAdapter(List<Map<String, Object>> locations, OnItemClickListener listener) {
        this.locations = locations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public LocationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved_address, parent, false);
        return new LocationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocationViewHolder holder, int position) {
        Map<String, Object> location = locations.get(position);
        holder.bind(location, listener);
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    static class LocationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName;
        private TextView tvAddress;
        private ImageView ivIcon;

        public LocationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvLocationItemName);
            tvAddress = itemView.findViewById(R.id.tvLocationItemAddress);
            ivIcon = itemView.findViewById(R.id.ivLocationIcon);
        }

        public void bind(final Map<String, Object> location, final OnItemClickListener listener) {
            String name = (String) location.get("name");
            String address = (String) location.get("address");

            tvName.setText(name);
            tvAddress.setText(address);

            // Set icon based on the name (simple example)
            if (name != null) {
                if (name.equalsIgnoreCase("Casa")) {
                    ivIcon.setImageResource(R.drawable.ic_home);
                } else if (name.equalsIgnoreCase("Trabajo")) {
                    ivIcon.setImageResource(R.drawable.ic_work);
                } else {
                    ivIcon.setImageResource(R.drawable.ic_location_pin);
                }
            }

            itemView.setOnClickListener(v -> listener.onItemClick(location));
        }
    }
}
