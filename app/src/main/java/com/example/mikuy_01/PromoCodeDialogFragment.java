package com.example.mikuy_01;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PromoCodeDialogFragment extends BottomSheetDialogFragment implements PromoCodeAdapter.OnPromoCodeClickListener {

    private RecyclerView rvPromoCodes;
    private PromoCodeAdapter adapter;
    private List<PromoCode> promoCodeList = new ArrayList<>();
    private FirebaseFirestore firestore;
    private EditText etPromoCodeInput;
    private OnPromoCodeAppliedListener mListener;

    public interface OnPromoCodeAppliedListener {
        void onPromoCodeApplied(String code);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (OnPromoCodeAppliedListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement OnPromoCodeAppliedListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_promo_code, container, false);

        firestore = FirebaseFirestore.getInstance();
        rvPromoCodes = view.findViewById(R.id.rv_promo_codes);
        etPromoCodeInput = view.findViewById(R.id.et_promo_code_input);

        setupRecyclerView();
        loadPromoCodes();

        view.findViewById(R.id.btn_apply_code).setOnClickListener(v -> {
            String code = etPromoCodeInput.getText().toString().trim().toUpperCase();
            if (!code.isEmpty()) {
                mListener.onPromoCodeApplied(code);
                dismiss();
            }
        });

        return view;
    }

    private void setupRecyclerView() {
        adapter = new PromoCodeAdapter(promoCodeList, this);
        rvPromoCodes.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvPromoCodes.setAdapter(adapter);
    }

    private void loadPromoCodes() {
        firestore.collection("promo_codes").get().addOnSuccessListener(queryDocumentSnapshots -> {
            promoCodeList.clear();
            for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                PromoCode promoCode = document.toObject(PromoCode.class);
                promoCodeList.add(promoCode);
            }
            adapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onPromoCodeClick(String code) {
        etPromoCodeInput.setText(code);
    }
}
