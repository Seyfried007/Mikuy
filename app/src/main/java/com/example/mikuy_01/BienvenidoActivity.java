package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class BienvenidoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bienvenido);

        MaterialButton btnIniciar = findViewById(R.id.btnIniciar);
        MaterialButton btnCrear = findViewById(R.id.btnCrear);
        // Assuming the Google button is for future use
        findViewById(R.id.r03u1f8kix0lj).setOnClickListener(v -> 
            Toast.makeText(this, "Función no implementada aún", Toast.LENGTH_SHORT).show());

        btnIniciar.setOnClickListener(v -> {
            startActivity(new Intent(BienvenidoActivity.this, iniciar_sesion.class));
        });

        btnCrear.setOnClickListener(v -> {
            startActivity(new Intent(BienvenidoActivity.this, registrarse.class));
        });
    }
}
