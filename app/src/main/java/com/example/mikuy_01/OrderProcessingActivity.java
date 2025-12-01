package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class OrderProcessingActivity extends AppCompatActivity {

    private TextView tvStatusMessage;
    private ProgressBar progressBar;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int statusIndex = 0;
    private final String[] statusMessages = {"Generando orden...", "Confirmando pago...", "¡Orden Añadida!"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_processing);

        tvStatusMessage = findViewById(R.id.tv_status_message);
        progressBar = findViewById(R.id.progress_bar);

        startStatusUpdate();
    }

    private void startStatusUpdate() {
        handler.postDelayed(statusUpdater, 2000); // Start after 2 seconds
    }

    private final Runnable statusUpdater = new Runnable() {
        public void run() {
            if (statusIndex < statusMessages.length) {
                tvStatusMessage.setText(statusMessages[statusIndex]);
                statusIndex++;
                if (statusIndex < statusMessages.length) {
                    handler.postDelayed(this, 2000); // Next update in 2 seconds
                } else {
                    // Last message, hide progress bar and finish
                    progressBar.setVisibility(View.GONE);
                    handler.postDelayed(() -> {
                        Intent intent = new Intent(OrderProcessingActivity.this, Menu.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    }, 2000); // Wait 2 seconds on final message
                }
            }
        }
    };

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(statusUpdater); // Clean up handler
    }
}
