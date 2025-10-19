package com.example.mikuy_01;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class concluido extends AppCompatActivity {

    Button btnAPerfil;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_concluido);

        btnAPerfil = findViewById(R.id.btnAperfil);

        btnAPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentPerfil = new Intent(concluido.this, perfil.class);
                if (getIntent() != null && getIntent().getExtras() != null) {
                    intentPerfil.putExtras(getIntent().getExtras());
                }
                startActivity(intentPerfil);

            }
        });
    }
}
