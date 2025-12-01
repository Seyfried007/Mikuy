package com.example.mikuy_01;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.google.android.material.button.MaterialButton;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PromoCodeAdapter extends RecyclerView.Adapter<PromoCodeAdapter.PromoCodeViewHolder> {

    private List<PromoCode> promoCodeList;
    private OnPromoCodeClickListener listener;

    public interface OnPromoCodeClickListener {
        void onPromoCodeClick(String code);
    }

    public PromoCodeAdapter(List<PromoCode> promoCodeList, OnPromoCodeClickListener listener) {
        this.promoCodeList = promoCodeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PromoCodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_promo_code, parent, false);
        return new PromoCodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PromoCodeViewHolder holder, int position) {
        PromoCode promoCode = promoCodeList.get(position);
        holder.btnPromoCode.setText(promoCode.getCode());
        holder.btnPromoCode.setOnClickListener(v -> listener.onPromoCodeClick(promoCode.getCode()));
    }

    @Override
    public int getItemCount() {
        return promoCodeList.size();
    }

    static class PromoCodeViewHolder extends RecyclerView.ViewHolder {
        MaterialButton btnPromoCode;

        public PromoCodeViewHolder(@NonNull View itemView) {
            super(itemView);
            btnPromoCode = itemView.findViewById(R.id.btn_promo_code);
        }
    }
}
