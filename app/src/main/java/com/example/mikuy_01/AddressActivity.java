package com.example.mikuy_01;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddressActivity extends AppCompatActivity {

    private TextInputEditText etAddress;
    private RadioGroup rgAddressType;
    private Button btnSaveAddress;

    private FirebaseFirestore mFirestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address);

        mFirestore = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etAddress = findViewById(R.id.et_address);
        rgAddressType = findViewById(R.id.rg_address_type);
        btnSaveAddress = findViewById(R.id.btn_save_address);

        btnSaveAddress.setOnClickListener(v -> saveAddress());
    }

    private void saveAddress() {
        String address = etAddress.getText().toString().trim();
        int selectedRadioButtonId = rgAddressType.getCheckedRadioButtonId();

        if (TextUtils.isEmpty(address) || selectedRadioButtonId == -1) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
        String addressType = selectedRadioButton.getText().toString();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Error: No se ha iniciado sesión", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = currentUser.getUid();

        Map<String, Object> addressData = new HashMap<>();
        addressData.put("fullAddress", address);
        addressData.put("type", addressType);

        mFirestore.collection("usuarios").document(userId)
                .update("address", addressData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(AddressActivity.this, "Dirección guardada con éxito", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(AddressActivity.this, "Error al guardar la dirección", Toast.LENGTH_SHORT).show());
    }
}
