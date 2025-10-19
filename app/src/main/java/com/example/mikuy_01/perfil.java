package com.example.mikuy_01;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class perfil extends AppCompatActivity {

    private TextView txtDatos, txtCorreo;
    private ImageView ivPerfilPrincipal;
    private LinearLayout llCerrarSesion, llConfiguracionPerfil, llEliminarCuenta;
    private DatabaseHelper dbHelper;
    private String loggedInUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        dbHelper = new DatabaseHelper(this);

        txtDatos = findViewById(R.id.txtdatos);
        txtCorreo = findViewById(R.id.txtcorreo);
        ivPerfilPrincipal = findViewById(R.id.imageView12);
        llCerrarSesion = findViewById(R.id.llCerrarSesion);
        llConfiguracionPerfil = findViewById(R.id.llConfiguracionPerfil);
        llEliminarCuenta = findViewById(R.id.llEliminarCuenta);

        setupListeners();
    }

    private void setupListeners() {
        if (llCerrarSesion != null) {
            llCerrarSesion.setOnClickListener(v -> mostrarDialogoDeCierreSesion());
        }

        if (llConfiguracionPerfil != null) {
            llConfiguracionPerfil.setOnClickListener(v -> {
                Intent intent = new Intent(perfil.this, EditarPerfilActivity.class);
                startActivity(intent);
            });
        }

        if (llEliminarCuenta != null) {
            llEliminarCuenta.setOnClickListener(v -> mostrarDialogoDeEliminacion());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarDatosUsuario();
    }

    private void cargarDatosUsuario() {
        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        loggedInUserEmail = sharedPreferences.getString(iniciar_sesion.KEY_USER_EMAIL, null);

        String profileImageUriString = sharedPreferences.getString(EditarPerfilActivity.KEY_PROFILE_IMAGE_URI, null);
        if (profileImageUriString != null) {
            ivPerfilPrincipal.setImageURI(Uri.parse(profileImageUriString));
        } else {
            ivPerfilPrincipal.setImageResource(R.drawable.chica);
        }

        if (loggedInUserEmail != null) {
            Cursor cursor = dbHelper.getUserByEmail(loggedInUserEmail);
            if (cursor != null && cursor.moveToFirst()) {
                String nombre = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOMBRE));
                String apellido = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_APELLIDO));
                String correo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CORREO));

                txtDatos.setText(nombre + " " + apellido);
                txtCorreo.setText(correo);
                cursor.close();
            } else {
                txtDatos.setText("Usuario no encontrado");
                txtCorreo.setText("Error");
            }
        } else {
            Toast.makeText(this, "No hay sesión activa", Toast.LENGTH_SHORT).show();
            cerrarSesion(false);
        }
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
        if (loggedInUserEmail != null) {
            dbHelper.deactivateUser(loggedInUserEmail);
            Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();

            // Limpiar la sesión
            SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
            sharedPreferences.edit().clear().apply();

            // Redirigir a la pantalla de confirmación
            Intent intent = new Intent(perfil.this, PerfilEliminadoActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error: No se pudo identificar al usuario", Toast.LENGTH_SHORT).show();
        }
    }

    private void cerrarSesion(boolean mostrarToast) {
        if (mostrarToast) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        }

        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        sharedPreferences.edit().clear().apply();

        Intent intent = new Intent(perfil.this, iniciar_sesion.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
