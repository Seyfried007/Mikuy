package com.example.mikuy_01;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditarPerfilActivity extends AppCompatActivity {

    private static final String TAG = "EditarPerfilFirebase";

    private TextInputEditText etNombre, etApellido, etCorreo, etCelular, etContrasena;
    private MaterialButton btnGuardarCambios;
    private ImageView ivPerfil, ivFondo;
    private ImageButton btnCambiarPerfil, btnCambiarFondo;

    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;
    private FirebaseUser currentUser;

    private ActivityResultLauncher<Intent> profileImagePickerLauncher, backgroundImagePickerLauncher;

    public static final String KEY_PROFILE_IMAGE_URI = "PROFILE_IMAGE_URI";
    public static final String KEY_BACKGROUND_IMAGE_URI = "BACKGROUND_IMAGE_URI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_perfil);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            Toast.makeText(this, "Sesión no válida, por favor inicie sesión de nuevo", Toast.LENGTH_LONG).show();
            // Opcional: redirigir al inicio de sesión
            finish();
            return;
        }

        setupViews();
        setupImagePickers();
        cargarDatosActuales();
        setupListeners();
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

    private void setupListeners() {
        btnGuardarCambios.setOnClickListener(v -> guardarCambios());
        btnCambiarPerfil.setOnClickListener(v -> openGalleryFor(profileImagePickerLauncher));
        btnCambiarFondo.setOnClickListener(v -> openGalleryFor(backgroundImagePickerLauncher));
    }

    private void cargarDatosActuales() {
        loadImageFromUri(KEY_PROFILE_IMAGE_URI, ivPerfil, R.drawable.chica);
        loadImageFromUri(KEY_BACKGROUND_IMAGE_URI, ivFondo, R.drawable.comida);

        mFirestore.collection("usuarios").document(currentUser.getUid()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        etNombre.setText(documentSnapshot.getString("nombre"));
                        etApellido.setText(documentSnapshot.getString("apellido"));
                        etCorreo.setText(documentSnapshot.getString("correo"));
                        etCelular.setText(documentSnapshot.getString("celular"));
                    } else {
                        Toast.makeText(this, "No se encontraron datos del usuario.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar los datos.", Toast.LENGTH_SHORT).show());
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

        // Crear mapa para actualizar datos en Firestore
        Map<String, Object> updates = new HashMap<>();
        updates.put("nombre", nombre);
        updates.put("apellido", apellido);
        updates.put("correo", correo);
        updates.put("celular", celular);

        // Actualizar el documento en Firestore
        mFirestore.collection("usuarios").document(currentUser.getUid()).update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(EditarPerfilActivity.this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
                    // Si se actualizó el correo en Firestore, también hay que actualizarlo en Auth
                    if (!currentUser.getEmail().equals(correo)) {
                        currentUser.updateEmail(correo).addOnCompleteListener(task -> {
                            if(task.isSuccessful()) Log.d(TAG, "Email de Auth actualizado");
                        });
                    }
                    // Si se proveyó una nueva contraseña, actualizarla en Auth
                    if(!nuevaContrasena.isEmpty()){
                        actualizarContrasena(nuevaContrasena);
                    } else {
                        finish(); // Terminar solo si no hay que actualizar contraseña
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(EditarPerfilActivity.this, "Error al actualizar el perfil", Toast.LENGTH_SHORT).show());
    }

    private void actualizarContrasena(String nuevaContrasena){
         if (nuevaContrasena.length() < 6) {
            Toast.makeText(this, "La nueva contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }
        currentUser.updatePassword(nuevaContrasena)
            .addOnCompleteListener(task -> {
                if(task.isSuccessful()){
                    Toast.makeText(this, "Contraseña actualizada exitosamente", Toast.LENGTH_SHORT).show();
                    finish(); // Terminar después de actualizar la contraseña
                } else {
                    Toast.makeText(this, "Error al actualizar contraseña: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            });
    }

    // --- Métodos para manejar imágenes (sin cambios) ---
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
