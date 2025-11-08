package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.text.Html;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class Menu extends AppCompatActivity {

    private TextView tvLocation;
    private ActivityResultLauncher<Intent> locationLauncher;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        tvLocation = findViewById(R.id.tvLocation);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setSelectedItemId(R.id.navigation_home);

        // This launcher now receives the final address from LocationsActivity
        locationLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == AppCompatActivity.RESULT_OK && result.getData() != null) {
                        String addressName = result.getData().getStringExtra("addressName");
                        String fullAddress = result.getData().getStringExtra("fullAddress");

                        if (addressName != null && !addressName.isEmpty() && fullAddress != null && !fullAddress.isEmpty()) {
                            String displayText = "<b>" + addressName + ":</b> " + fullAddress;
                            tvLocation.setText(Html.fromHtml(displayText, Html.FROM_HTML_MODE_COMPACT));
                        }
                    }
                }
        );

        // When the location text is clicked, open the LocationsActivity
        tvLocation.setOnClickListener(v -> {
            Intent intent = new Intent(Menu.this, LocationsActivity.class);
            locationLauncher.launch(intent);
        });

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.navigation_home) {
                return true; // Already on this screen
            } else if (itemId == R.id.navigation_profile) {
                startActivity(new Intent(getApplicationContext(), perfil.class));
                overridePendingTransition(0, 0);
                finish();
                return true;
            } else if (itemId == R.id.navigation_cart) {
                Toast.makeText(this, "Carrito no implementado aún", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}
