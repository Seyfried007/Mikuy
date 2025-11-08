package com.example.mikuy_01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class iniciar_sesion extends AppCompatActivity {

    private static final String TAG = "LoginFirebase";

    private TextInputEditText etCorreoLogin, etContrasenaLogin;
    private MaterialButton btnIniciarSesion;
    private TextView textViewRegisterLink;

    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    public static final String PREFS_NAME = "MikuyPrefs";
    public static final String KEY_USER_EMAIL = "LOGGED_IN_USER_EMAIL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iniciarsesion);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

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

        mAuth.signInWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithEmail:success");
                        verificarEstadoUsuario(mAuth.getCurrentUser());
                    } else {
                        Log.w(TAG, "signInWithEmail:failure", task.getException());
                        Toast.makeText(iniciar_sesion.this, "Correo o contraseña incorrectos.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void verificarEstadoUsuario(FirebaseUser user) {
        if (user == null) return;

        mFirestore.collection("usuarios").document(user.getUid()).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            Boolean estatus = document.getBoolean("estatus");
                            if (estatus != null && estatus) {
                                loginExitoso(user.getEmail());
                            } else {
                                Toast.makeText(this, "Esta cuenta ha sido eliminada.", Toast.LENGTH_SHORT).show();
                                mAuth.signOut();
                            }
                        } else {
                            Toast.makeText(this, "No se encontraron datos de usuario.", Toast.LENGTH_SHORT).show();
                            mAuth.signOut();
                        }
                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                        Toast.makeText(this, "Error al verificar datos.", Toast.LENGTH_SHORT).show();
                        mAuth.signOut();
                    }
                });
    }

    private void loginExitoso(String correo) {
        Toast.makeText(this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();

        SharedPreferences sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_USER_EMAIL, correo);
        editor.apply();

        Intent intent = new Intent(iniciar_sesion.this, Menu.class);
        startActivity(intent);
        finish();
    }
}
