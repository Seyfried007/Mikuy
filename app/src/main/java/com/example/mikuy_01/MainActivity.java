package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivityGoogle";

    private MaterialButton btnIniciar, btnCrear;
    private ImageView btnGoogle;
    private GoogleSignInClient mGoogleSignInClient;
    private FirebaseAuth mAuth;
    private FirebaseFirestore mFirestore;

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        Log.d(TAG, "firebaseAuthWithGoogle:" + account.getId());
                        firebaseAuthWithGoogle(account.getIdToken());
                    } catch (ApiException e) {
                        Log.w(TAG, "Google sign in failed", e);
                        Toast.makeText(this, "Error al iniciar sesión con Google.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bienvenido);

        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();

        btnIniciar = findViewById(R.id.btnIniciar);
        btnCrear = findViewById(R.id.btnCrear);
        btnGoogle = findViewById(R.id.r03u1f8kix0lj);

        configureGoogleSignIn();

        btnIniciar.setOnClickListener(v -> startActivity(new Intent(this, iniciar_sesion.class)));
        btnCrear.setOnClickListener(v -> startActivity(new Intent(this, registrarse.class)));
        btnGoogle.setOnClickListener(v -> {
            Log.i(TAG, "Iniciando el flujo de inicio de sesión con Google.");
            googleSignInLauncher.launch(mGoogleSignInClient.getSignInIntent());
        });
    }

    private void configureGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("774099288883-2ca95ehd45o2uq9inpgpa3p3b3d1niju.apps.googleusercontent.com")
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // --- CÓDIGO DE AUTO-LOGIN DESACTIVADO ---
        // Para forzar que siempre aparezca la pantalla de bienvenida,
        // hemos comentado el siguiente bloque de código.
        /*
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            Log.i(TAG, "Usuario ya logueado con Firebase: " + currentUser.getEmail());
            goToApp();
        }
        */
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "signInWithCredential:success");
                        FirebaseUser user = mAuth.getCurrentUser();
                        verificarUsuarioEnFirestore(user);
                    } else {
                        Log.w(TAG, "signInWithCredential:failure", task.getException());
                        Toast.makeText(this, "Error de autenticación con Firebase.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void verificarUsuarioEnFirestore(FirebaseUser user) {
        if (user == null) return;

        mFirestore.collection("usuarios").document(user.getUid()).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (!document.exists()) {
                            // Si el documento no existe, es un usuario nuevo, lo creamos
                            crearNuevoUsuarioGoogleEnFirestore(user);
                        } else {
                            // El usuario ya existe, simplemente procedemos
                            goToApp();
                        }
                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                        Toast.makeText(this, "Error al verificar datos.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void crearNuevoUsuarioGoogleEnFirestore(FirebaseUser user) {
        String email = user.getEmail();
        String displayName = user.getDisplayName();
        String nombre = "";
        String apellido = "";

        if (displayName != null && !displayName.isEmpty()) {
            String[] nameParts = displayName.split("\\s+", 2);
            nombre = nameParts[0];
            if (nameParts.length > 1) {
                apellido = nameParts[1];
            }
        }

        Map<String, Object> userData = new HashMap<>();
        userData.put("nombre", nombre);
        userData.put("apellido", apellido);
        userData.put("correo", email);
        userData.put("celular", "");
        userData.put("estatus", true);

        mFirestore.collection("usuarios").document(user.getUid()).set(userData)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Nuevo usuario de Google creado en Firestore");
                    goToApp();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error al crear usuario de Google en Firestore", e);
                    Toast.makeText(this, "Error al guardar datos del nuevo usuario.", Toast.LENGTH_SHORT).show();
                });
    }

    private void goToApp() {
        // Una vez autenticado, vamos a la actividad principal de la app
        Intent intent = new Intent(this, concluido.class);
        startActivity(intent);
        finish(); // Finalizamos para que el usuario no pueda volver a la bienvenida
    }
}
