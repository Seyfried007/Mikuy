package com.example.mikuy_01;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;

    private final int[] onboardingImages = {
            R.drawable.primero,
            R.drawable.segundo,
            R.drawable.tercero,
            R.drawable.cuarto
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /* --- TEMPORARILY DISABLED FOR DEBUGGING ---
        SharedPreferences sharedPref = getSharedPreferences("MikuyPrefs", Context.MODE_PRIVATE);
        if (sharedPref.getBoolean("onboarding_completed", false)) {
            launchWelcomeActivity();
            return;
        }
        */

        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.view_pager_onboarding);
        OnboardingAdapter adapter = new OnboardingAdapter(onboardingImages);
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (position == onboardingImages.length - 1) {
                    // User has reached the last page, mark onboarding as completed
                    SharedPreferences sharedPref = getSharedPreferences("MikuyPrefs", Context.MODE_PRIVATE);
                    SharedPreferences.Editor editor = sharedPref.edit();
                    editor.putBoolean("onboarding_completed", true);
                    editor.apply();

                    // Launch the next activity with a small delay
                    new android.os.Handler().postDelayed(this::launchWelcomeActivity, 200);
                }
            }
            
            private void launchWelcomeActivity() {
                Intent intent = new Intent(OnboardingActivity.this, BienvenidoActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void launchWelcomeActivity() {
        Intent intent = new Intent(OnboardingActivity.this, BienvenidoActivity.class);
        startActivity(intent);
        finish();
    }

    private static class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {
        private final int[] images;

        OnboardingAdapter(int[] images) {
            this.images = images;
        }

        @NonNull
        @Override
        public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_onboarding_page, parent, false);
            return new OnboardingViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
            holder.imageView.setImageResource(images[position]);
        }

        @Override
        public int getItemCount() {
            return images.length;
        }

        static class OnboardingViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            OnboardingViewHolder(@NonNull View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.iv_onboarding_image);
            }
        }
    }
}
