package com.example.mikuy_01;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class perfil extends AppCompatActivity {

    private static final String TAG = "PerfilFirebase";

    private TextView txtDatos, txtCorreo;
    private ImageView ivPerfilPrincipal;
    private LinearLayout llCerrarSesion, llConfiguracionPerfil, llEliminarCuenta;
    private BottomNavigationView bottomNavigationView;

    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile); // Corrected ID

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        txtDatos = findViewById(R.id.txtdatos);
        txtCorreo = findViewById(R.id.txtcorreo);
        ivPerfilPrincipal = findViewById(R.id.imageView12);
        llCerrarSesion = findViewById(R.id.llCerrarSesion);
        llConfiguracionPerfil = findViewById(R.id.llConfiguracionPerfil);
        llEliminarCuenta = findViewById(R.id.llEliminarCuenta);

        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            cargarDatosUsuario();
        } else {
            Toast.makeText(this, "No hay sesión activa", Toast.LENGTH_SHORT).show();
            cerrarSesion(false);
        }
    }

    private void setupListeners() {
        llCerrarSesion.setOnClickListener(v -> mostrarDialogoDeCierreSesion());
        llConfiguracionPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(perfil.this, EditarPerfilActivity.class);
            startActivity(intent);
        });
        llEliminarCuenta.setOnClickListener(v -> mostrarDialogoDeEliminacion());

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) { // Corrected ID
                startActivity(new Intent(getApplicationContext(), Menu.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_profile) { // Corrected ID
                return true; // Already on this screen
            } else if (itemId == R.id.nav_cart) { // Corrected ID and enabled
                startActivity(new Intent(getApplicationContext(), CartActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.nav_orders) { // Added Orders navigation
                 startActivity(new Intent(getApplicationContext(), OrdersActivity.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            }
            return false;
        });
    }

    private void cargarDatosUsuario() {
        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        String profileImageUriString = sharedPreferences.getString(EditarPerfilActivity.KEY_PROFILE_IMAGE_URI, null);
        if (profileImageUriString != null) {
            ivPerfilPrincipal.setImageURI(Uri.parse(profileImageUriString));
        } else {
            ivPerfilPrincipal.setImageResource(R.drawable.chica);
        }

        mFirestore.collection("usuarios").document(currentUser.getUid()).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            String nombre = document.getString("nombre");
                            String apellido = document.getString("apellido");
                            String correo = document.getString("correo");

                            txtDatos.setText(nombre + " " + apellido);
                            txtCorreo.setText(correo);
                        } else {
                            Log.d(TAG, "No such document");
                            txtDatos.setText("Usuario no encontrado");
                            txtCorreo.setText("Error");
                        }
                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                        Toast.makeText(perfil.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void mostrarDialogoDeCierreSesion() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_cerrar_sesion);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        Button btnCancelar = dialog.findViewById(R.id.btnDialogCancelar);
        Button btnSalir = dialog.findViewById(R.id.btnDialogSalir);
        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        btnSalir.setOnClickListener(v -> {
            dialog.dismiss();
            cerrarSesion(true);
        });
        dialog.show();
    }

    private void mostrarDialogoDeEliminacion() {
        final Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_eliminar_cuenta);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        Button btnCancelar = dialog.findViewById(R.id.btnDialogCancelarEliminar);
        Button btnConfirmar = dialog.findViewById(R.id.btnDialogConfirmarEliminar);
        btnCancelar.setOnClickListener(v -> dialog.dismiss());
        btnConfirmar.setOnClickListener(v -> {
            dialog.dismiss();
            eliminarCuenta();
        });
        dialog.show();
    }

    private void eliminarCuenta() {
        if (currentUser != null) {
            mFirestore.collection("usuarios").document(currentUser.getUid())
                    .update("estatus", false)
                    .addOnSuccessListener(aVoid -> {
                        Log.d(TAG, "DocumentSnapshot successfully updated!");
                        Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(perfil.this, PerfilEliminadoActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        mAuth.signOut();
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Log.w(TAG, "Error updating document", e);
                        Toast.makeText(this, "Error al eliminar la cuenta.", Toast.LENGTH_SHORT).show();
                    });
        } else {
            Toast.makeText(this, "Error: No se pudo identificar al usuario", Toast.LENGTH_SHORT).show();
        }
    }

    private void cerrarSesion(boolean mostrarToast) {
        if (mostrarToast) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        }

        mAuth.signOut();

        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        sharedPreferences.edit().clear().apply();

        Intent intent = new Intent(perfil.this, iniciar_sesion.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
