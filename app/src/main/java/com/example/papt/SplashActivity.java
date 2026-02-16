package com.example.papt;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

// Стартовый экран (лаунчер). Показывается 1.5 сек, затем переход на список мероприятий.
public class SplashActivity extends AppCompatActivity {
    private static final long DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        // отложенный переход на главный экран, чтобы не блокировать UI
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            startActivity(new Intent(this, EventListActivity.class));
            finish();
        }, DELAY_MS);
    }
}
