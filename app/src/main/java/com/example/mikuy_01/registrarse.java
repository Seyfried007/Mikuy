package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class registrarse extends AppCompatActivity {

    private static final String TAG = "RegistroFirebase";

    private TextInputEditText etNombre, etApellido, etCorreo, etCelular, etContrasena, etRepetirContrasena;
    private MaterialButton btnCrearCuenta;
    private ImageView btnGoogleRegistro;

    // Declarar instancias de Firebase
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrarse);

        // Inicializar Firebase Auth y Firestore
        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etCorreo = findViewById(R.id.etCorreo);
        etCelular = findViewById(R.id.etCelular);
        etContrasena = findViewById(R.id.etContrasena);
        etRepetirContrasena = findViewById(R.id.etRepetirContrasena);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        btnGoogleRegistro = findViewById(R.id.r03u1f8kix0lj2);

        btnCrearCuenta.setOnClickListener(v -> registrarUsuario());
        // La lógica para el registro con Google se implementará más adelante
        btnGoogleRegistro.setOnClickListener(v -> Toast.makeText(this, "Función no implementada aún", Toast.LENGTH_SHORT).show());
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String celular = etCelular.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();
        String repetirContrasena = etRepetirContrasena.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(apellido) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(celular) || TextUtils.isEmpty(contrasena) || TextUtils.isEmpty(repetirContrasena)) {
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!contrasena.equals(repetirContrasena)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Firebase requiere contraseñas de al menos 6 caracteres
        if (contrasena.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        // 1. Crear usuario en Firebase Authentication
        mAuth.createUserWithEmailAndPassword(correo, contrasena)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "createUserWithEmail:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        // Si el usuario se crea, guardamos los datos adicionales en Firestore
                        guardarDatosAdicionales(user, nombre, apellido, celular);
                    } else {
                        // Si el registro falla, mostramos un mensaje al usuario.
                        Log.w(TAG, "createUserWithEmail:failure", task.getException());
                        Toast.makeText(registrarse.this, "Error al registrar: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void guardarDatosAdicionales(FirebaseUser user, String nombre, String apellido, String celular) {
        if (user == null) return;
        String uid = user.getUid();

        // 2. Crear un mapa con los datos del usuario
        Map<String, Object> userData = new HashMap<>();
        userData.put("nombre", nombre);
        userData.put("apellido", apellido);
        userData.put("celular", celular);
        userData.put("correo", user.getEmail());
        userData.put("estatus", true); // Cuenta activa por defecto

        // 3. Guardar el mapa en Firestore
        mFirestore.collection("usuarios").document(uid).set(userData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "DocumentSnapshot successfully written!");
                    Toast.makeText(this, "Usuario registrado exitosamente", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(registrarse.this, iniciar_sesion.class);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error writing document", e);
                    // Opcional: podrías intentar borrar el usuario de Auth si falla Firestore
                    Toast.makeText(this, "Error al guardar datos.", Toast.LENGTH_SHORT).show();
                });
    }
    
    // No necesitamos onDestroy para cerrar la base de datos
}
