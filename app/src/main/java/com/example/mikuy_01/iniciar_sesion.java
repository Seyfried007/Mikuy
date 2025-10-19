package com.example.mikuy_01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class iniciar_sesion extends AppCompatActivity {

    private TextInputEditText etCorreoLogin, etContrasenaLogin;
    private MaterialButton btnIniciarSesion;
    private TextView textViewRegisterLink;
    private DatabaseHelper dbHelper;

    // Constante para el nombre de las SharedPreferences
    public static final String PREFS_NAME = "MikuyPrefs";
    public static final String KEY_USER_EMAIL = "LOGGED_IN_USER_EMAIL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_iniciarsesion);

        dbHelper = new DatabaseHelper(this);

        etCorreoLogin = findViewById(R.id.etCorreoLogin);
        etContrasenaLogin = findViewById(R.id.etContrasenaLogin);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        textViewRegisterLink = findViewById(R.id.txtRegistrate);

        btnIniciarSesion.setOnClickListener(v -> loginUsuario());

        textViewRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(iniciar_sesion.this, registrarse.class);
            startActivity(intent);
        });
    }

    private void loginUsuario() {
        String correo = etCorreoLogin.getText().toString().trim();
        String contrasena = etContrasenaLogin.getText().toString().trim();

        if (TextUtils.isEmpty(correo) || TextUtils.isEmpty(contrasena)) {
            Toast.makeText(this, "Por favor, ingrese correo y contraseña", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.checkUser(correo, contrasena)) {
            Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();

            // Guardar el email del usuario en SharedPreferences para mantener la sesión
            SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_USER_EMAIL, correo);
            editor.apply();

            // Redirigir a la pantalla de concluido, como indicaste
            Intent intent = new Intent(iniciar_sesion.this, concluido.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
        }
    }
}
