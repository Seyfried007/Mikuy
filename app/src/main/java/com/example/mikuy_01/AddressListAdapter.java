package com.example.mikuy_01;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AddressListAdapter extends RecyclerView.Adapter<AddressListAdapter.AddressViewHolder> {

    private final Context context;
    private final List<Address> addressList;
    private final OnAddressSelectedListener listener;
    private int selectedPosition = -1;

    public interface OnAddressSelectedListener {
        void onAddressSelected(Address address);
    }

    public AddressListAdapter(Context context, List<Address> addressList, OnAddressSelectedListener listener) {
        this.context = context;
        this.addressList = addressList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AddressViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_address, parent, false);
        return new AddressViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AddressViewHolder holder, int position) {
        Address address = addressList.get(position);

        holder.tvAddressName.setText(address.getName());
        holder.tvAddressFull.setText(address.getFullAddress());

        String nameLower = address.getName().toLowerCase();
        if (nameLower.contains("casa")) {
            holder.ivAddressIcon.setImageResource(R.drawable.ic_home);
        } else if (nameLower.contains("trabajo")) {
            holder.ivAddressIcon.setImageResource(R.drawable.ic_work);
        } else {
            holder.ivAddressIcon.setImageResource(R.drawable.ic_location_pin);
        }

        if (address.isDefault()) {
            selectedPosition = holder.getAdapterPosition();
        }
        holder.itemView.setSelected(address.isDefault());
        holder.rbAddressDefault.setChecked(address.isDefault());

        holder.itemView.setOnClickListener(v -> {
            int currentPosition = holder.getAdapterPosition();
            if (listener != null && currentPosition != RecyclerView.NO_POSITION) {
                Address clickedAddress = addressList.get(currentPosition);
                listener.onAddressSelected(clickedAddress);

                if (selectedPosition != currentPosition) {
                    if (selectedPosition != -1) {
                        addressList.get(selectedPosition).setDefault(false);
                        notifyItemChanged(selectedPosition);
                    }
                    clickedAddress.setDefault(true);
                    notifyItemChanged(currentPosition);
                    selectedPosition = currentPosition;
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return addressList.size();
    }

    static class AddressViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAddressIcon;
        TextView tvAddressName, tvAddressFull;
        RadioButton rbAddressDefault;

        public AddressViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAddressIcon = itemView.findViewById(R.id.iv_address_icon);
            tvAddressName = itemView.findViewById(R.id.tv_address_name);
            tvAddressFull = itemView.findViewById(R.id.tv_address_full);
            rbAddressDefault = itemView.findViewById(R.id.rb_address_default);
        }
    }
}
