package com.example.mikuy_01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditarPerfilActivity extends AppCompatActivity {

    // Views
    private TextInputEditText etNombre, etApellido, etCorreo, etCelular, etContrasena;
    private MaterialButton btnGuardarCambios;
    private ImageView ivPerfil, ivFondo;
    private ImageButton btnCambiarPerfil, btnCambiarFondo;

    // Helpers
    private DatabaseHelper dbHelper;
    private ActivityResultLauncher<Intent> profileImagePickerLauncher, backgroundImagePickerLauncher;

    // User data
    private long currentUserId;
    private String currentUserPassword;
    
    // SharedPreferences Keys for images
    public static final String KEY_PROFILE_IMAGE_URI = "PROFILE_IMAGE_URI";
    public static final String KEY_BACKGROUND_IMAGE_URI = "BACKGROUND_IMAGE_URI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_perfil);

        dbHelper = new DatabaseHelper(this);
        
        // Initialize Views
        setupViews();
        
        // Initialize Image Pickers
        setupImagePickers();

        // Load user data into fields
        cargarDatosActuales();

        // Set Listeners
        btnGuardarCambios.setOnClickListener(v -> guardarCambios());
        btnCambiarPerfil.setOnClickListener(v -> openGalleryFor(profileImagePickerLauncher));
        btnCambiarFondo.setOnClickListener(v -> openGalleryFor(backgroundImagePickerLauncher));
    }

    private void setupViews() {
        etNombre = findViewById(R.id.etNombreEditar);
        etApellido = findViewById(R.id.etApellidoEditar);
        etCorreo = findViewById(R.id.etCorreoEditar);
        etCelular = findViewById(R.id.etCelularEditar);
        etContrasena = findViewById(R.id.etContrasenaEditar);
        btnGuardarCambios = findViewById(R.id.btnGuardarCambios);
        ivPerfil = findViewById(R.id.ivPerfilEditar);
        ivFondo = findViewById(R.id.ivFondoEditar);
        btnCambiarPerfil = findViewById(R.id.btnCambiarPerfil);
        btnCambiarFondo = findViewById(R.id.btnCambiarFondo);
    }

    private void setupImagePickers() {
        profileImagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        ivPerfil.setImageURI(imageUri);
                        saveImageUri(KEY_PROFILE_IMAGE_URI, imageUri);
                    }
                });

        backgroundImagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        ivFondo.setImageURI(imageUri);
                        saveImageUri(KEY_BACKGROUND_IMAGE_URI, imageUri);
                    }
                });
    }

    private void openGalleryFor(ActivityResultLauncher<Intent> launcher) {
        Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        launcher.launch(intent);
    }

    private void cargarDatosActuales() {
        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        String correoUsuario = sharedPreferences.getString(iniciar_sesion.KEY_USER_EMAIL, null);

        // Load images from SharedPreferences
        loadImageFromUri(KEY_PROFILE_IMAGE_URI, ivPerfil, R.drawable.chica);
        loadImageFromUri(KEY_BACKGROUND_IMAGE_URI, ivFondo, R.drawable.comida);

        if (correoUsuario != null) {
            Cursor cursor = dbHelper.getUserByEmail(correoUsuario);
            if (cursor != null && cursor.moveToFirst()) {
                currentUserId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                currentUserPassword = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CONTRASENA));

                etNombre.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOMBRE)));
                etApellido.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_APELLIDO)));
                etCorreo.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CORREO)));
                etCelular.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CELULAR)));

                cursor.close();
            }
        }
    }

    private void guardarCambios() {
        String nombre = etNombre.getText().toString().trim();
        String apellido = etApellido.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String celular = etCelular.getText().toString().trim();
        String nuevaContrasena = etContrasena.getText().toString().trim();

        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(apellido) || TextUtils.isEmpty(correo) || TextUtils.isEmpty(celular)) {
            Toast.makeText(this, "Por favor, complete todos los campos (excepto la contraseña)", Toast.LENGTH_SHORT).show();
            return;
        }

        String contrasenaFinal = nuevaContrasena.isEmpty() ? currentUserPassword : nuevaContrasena;

        int rowsAffected = dbHelper.updateUser(currentUserId, nombre, apellido, correo, celular, contrasenaFinal);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Perfil actualizado exitosamente", Toast.LENGTH_SHORT).show();
            SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
            sharedPreferences.edit().putString(iniciar_sesion.KEY_USER_EMAIL, correo).apply();
            finish();
        } else {
            Toast.makeText(this, "Error al actualizar el perfil", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageUri(String key, Uri uri) {
        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        sharedPreferences.edit().putString(key, uri.toString()).apply();
    }
    
    private void loadImageFromUri(String key, ImageView imageView, int defaultDrawable) {
        SharedPreferences sharedPreferences = getSharedPreferences(iniciar_sesion.PREFS_NAME, MODE_PRIVATE);
        String uriString = sharedPreferences.getString(key, null);
        if (uriString != null) {
            imageView.setImageURI(Uri.parse(uriString));
        } else {
            imageView.setImageResource(defaultDrawable);
        }
    }
}
