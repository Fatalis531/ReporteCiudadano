package com.potros.itson.edu.reporteciudadano;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class Contacto extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_contacto, container, false);

        Button btnMapa = view.findViewById(R.id.btn_abrir_mapa);
        Button btnCorreo = view.findViewById(R.id.btn_enviar_correo);
        Button btnLlamar = view.findViewById(R.id.btn_llamar);

        // 1. Abrir Mapa
        btnMapa.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:51.2763,30.2219?q=Chernobyl");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (getContext() != null && mapIntent.resolveActivity(getContext().getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback si Google Maps no está instalado
                startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
            }
        });

        // 2. Enviar Correo
        btnCorreo.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:contacto@itson.edu.mx"));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Duda sobre aplicación Reporte Ciudadano");
            startActivity(emailIntent);
        });

        // 3. Abrir Marcador de Teléfono
        btnLlamar.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:6221234567"));
            startActivity(callIntent);
        });

        return view;
    }
}