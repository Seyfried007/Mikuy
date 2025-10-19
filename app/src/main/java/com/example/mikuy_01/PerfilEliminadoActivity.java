package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class PerfilEliminadoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_eliminado);

        Button btnSiguiente = findViewById(R.id.btnIniciar);

        btnSiguiente.setOnClickListener(v -> {
            // Crear un intent para ir a la pantalla de inicio de sesión
            Intent intent = new Intent(PerfilEliminadoActivity.this, iniciar_sesion.class);
            // Limpiar el historial de actividades para que el usuario no pueda volver atrás
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish(); // Finalizar esta actividad
        });
    }
}
