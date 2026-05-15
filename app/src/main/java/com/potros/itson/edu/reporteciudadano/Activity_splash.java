package com.potros.itson.edu.reporteciudadano;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class Activity_splash extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Forzar modo claro (blanco)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Usamos un Handler para crear un retraso de 2 segundos
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Iniciar la MainActivity
            Intent intent = new Intent(Activity_splash.this, MainActivity.class);
            startActivity(intent);
            // Cerrar SplashActivity para que el usuario no pueda volver a ella con el botón "Atrás"
            finish();
        }, 2000); // 2000 milisegundos = 2 segundos
    }
}