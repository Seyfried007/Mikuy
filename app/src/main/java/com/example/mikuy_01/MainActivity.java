package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log; // Importación añadida

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.material.button.MaterialButton;

import android.widget.ImageView;

public class MainActivity extends AppCompatActivity {

    MaterialButton btnIniciar, btnCrear;
    ImageView btnGoogle;
    GoogleSignInClient mGoogleSignInClient;

    private static final String TAG = "MainActivityGoogle"; // Etiqueta para Logcat

    private final ActivityResultLauncher<Intent> signInLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                Intent data = result.getData();
                if (data == null) {
                    Log.w(TAG, "El intento de inicio de sesión con Google no devolvió datos.");
                    return;
                }
                try {
                    GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(Exception.class);
                    if (account != null) {
                        Log.i(TAG, "Inicio de sesión con Google exitoso para: " + account.getEmail());
                        goToPerfil(account);
                    } else {
                        Log.w(TAG, "La cuenta de Google es null después de un intento de inicio de sesión.");
                    }
                } catch (Exception e) {
                    // Modificado para registrar el error
                    Log.e(TAG, "Error al obtener la cuenta de Google del intent:", e);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bienvenido);

        btnIniciar = findViewById(R.id.btnIniciar);
        btnCrear = findViewById(R.id.btnCrear);
        btnGoogle = findViewById(R.id.r03u1f8kix0lj);

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        btnIniciar.setOnClickListener(v -> startActivity(new Intent(this, iniciar_sesion.class)));
        btnCrear.setOnClickListener(v -> startActivity(new Intent(this, registrarse.class)));
        btnGoogle.setOnClickListener(v -> {
            Log.i(TAG, "Iniciando el flujo de inicio de sesión con Google.");
            signInLauncher.launch(mGoogleSignInClient.getSignInIntent());
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Comprobación de si el usuario ya ha iniciado sesión (silenciosamente)
        GoogleSignInAccount acct = GoogleSignIn.getLastSignedInAccount(this);
        if (acct != null) {
            Log.i(TAG, "Usuario ya logueado con Google: " + acct.getEmail());
            goToPerfil(acct);
        }
    }

    private void goToPerfil(GoogleSignInAccount account) {
        String display = account.getDisplayName();
        String nombre = display, apellido = "";
        if (display != null && display.contains(" ")) {
            int idx = display.lastIndexOf(" ");
            apellido = display.substring(idx + 1);
            nombre = display.substring(0, idx);
        }
        String correo = account.getEmail();
        Log.i(TAG, "Navegando a perfil con Nombre: " + nombre + ", Apellido: " + apellido + ", Correo: " + correo);

        Intent intent = new Intent(this, perfil.class);
        intent.putExtra("USER_NOMBRE", nombre != null ? nombre : "");
        intent.putExtra("USER_APELLIDO", apellido != null ? apellido : "");
        intent.putExtra("USER_CORREO", correo != null ? correo : "");
        startActivity(intent);
        finish();
    }
}
