package com.example.mikuy_01;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;

public class presentacion extends AppCompatActivity {

    ViewPager2 viewPager;
    ArrayList<Integer> arrayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_presentacion);

        viewPager = findViewById(R.id.viewPager);

        arrayList.add(R.drawable.primero);
        arrayList.add(R.drawable.segundo);
        arrayList.add(R.drawable.tercero);
        arrayList.add(R.drawable.cuarto);

        MyPresentacion myPresentacion = new MyPresentacion(arrayList);
        viewPager.setAdapter(myPresentacion);

        viewPager.setCurrentItem(0);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);

                if (position == arrayList.size() - 1) {
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = new Intent(presentacion.this, MainActivity.class);
                            startActivity(intent);
                        }
                    }, 2000);
                }
            }
        });
    }
}
