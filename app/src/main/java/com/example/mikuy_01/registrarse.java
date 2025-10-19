package com.example.mikuy_01;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class registrarse extends AppCompatActivity {

    private static final String TAG = "RegistroDebug"; // Etiqueta para nuestros logs

    private TextInputEditText etNombre, etApellido, etCorreo, etCelular, etContrasena, etRepetirContrasena;
    private MaterialButton btnCrearCuenta;
    private ImageView btnGoogleRegistro;
    
    // Gestores de la Base de Datos
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrarse);

        // 1. Inicializar el Helper
        dbHelper = new DatabaseHelper(this);
        // 2. Obtener una instancia de la base de datos que se pueda escribir y mantenerla abierta
        db = dbHelper.getWritableDatabase();

        etNombre = findViewById(R.id.etNombre);
        etApellido = findViewById(R.id.etApellido);
        etCorreo = findViewById(R.id.etCorreo);
        etCelular = findViewById(R.id.etCelular);
        etContrasena = findViewById(R.id.etContrasena);
        etRepetirContrasena = findViewById(R.id.etRepetirContrasena);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        btnGoogleRegistro = findViewById(R.id.r03u1f8kix0lj2);

        btnCrearCuenta.setOnClickListener(v -> registrarUsuario());
        btnGoogleRegistro.setOnClickListener(v -> startActivity(new Intent(this, MainActivity.class)));
    }

    private void registrarUsuario() {
        Log.d(TAG, "Botón 'registrarUsuario' presionado.");

        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String celular = etCelular.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();
        String repetirContrasena = etRepetirContrasena.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(apellido) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(celular) || TextUtils.isEmpty(contrasena) || TextUtils.isEmpty(repetirContrasena)) {
            Log.w(TAG, "Validación fallida: Campos vacíos.");
            Toast.makeText(this, "Por favor, complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!contrasena.equals(repetirContrasena)) {
            Log.w(TAG, "Validación fallida: Las contraseñas no coinciden.");
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Validaciones pasadas. Usando la instancia de BD abierta.");
        
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_NOMBRE, nombre);
        values.put(DatabaseHelper.COLUMN_APELLIDO, apellido);
        values.put(DatabaseHelper.COLUMN_CORREO, correo);
        values.put(DatabaseHelper.COLUMN_CELULAR, celular);
        values.put(DatabaseHelper.COLUMN_CONTRASENA, contrasena);

        try {
            // Usamos la instancia 'db' de la clase, sin abrirla ni cerrarla aquí
            long newRowId = db.insertOrThrow(DatabaseHelper.TABLE_USUARIOS, null, values);
            Log.i(TAG, "Registro exitoso! ID de nueva fila: " + newRowId);
            Toast.makeText(this, "Usuario registrado exitosamente", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(registrarse.this, iniciar_sesion.class);
            startActivity(intent);
            finish(); // finish() llamará a onDestroy() y cerrará la BD

        } catch (android.database.sqlite.SQLiteConstraintException e) {
            Log.e(TAG, "Error de restricción de la base de datos (probable correo duplicado): " + e.getMessage());
            Toast.makeText(this, "El correo electrónico ya está registrado", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 3. Cierra la base de datos SÓLO cuando la actividad se destruye
        if (db != null && db.isOpen()) {
            db.close();
            Log.d(TAG, "Conexión con la base de datos cerrada en onDestroy.");
        }
    }
}
