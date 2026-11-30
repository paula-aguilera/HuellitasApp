package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private static final long DURACION_MS = 2000;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable abrirListado = () -> {
        startActivity(new Intent(this, ListarActivity.class));
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(abrirListado, DURACION_MS);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(abrirListado);
    }
}
