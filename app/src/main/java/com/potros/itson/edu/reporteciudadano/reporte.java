package com.potros.itson.edu.reporteciudadano;

import android.os.Bundle;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.io.ByteArrayOutputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class reporte extends Fragment {

    private EditText etNombre, etDireccion, etCelular, etCorreo, etDescripcion;
    private Spinner spinnerColonia, spinnerTipoReporte;
    private ImageButton btnCapturarImagen;
    private Button btnEnviarReporte;
    private Bitmap imagenCapturada = null;

    // 1. LANZADOR PARA LA CÁMARA (Recibe la foto tomada)
    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                // Si el usuario tomó la foto y le dio a "Aceptar"
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null) {
                        imagenCapturada = (Bitmap) extras.get("data");
                        // Mostramos la foto en el botón
                        btnCapturarImagen.setImageBitmap(imagenCapturada);
                    }
                }
            }
    );

    // 2. LANZADOR PARA PEDIR PERMISO (Muestra el cuadro de diálogo de Android)
    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    // Si el usuario aceptó el permiso, abrimos la cámara
                    abrirCamara();
                } else {
                    // Si lo denegó, le avisamos
                    Toast.makeText(getContext(), "Se requiere permiso de cámara para tomar fotos", Toast.LENGTH_SHORT).show();
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_reporte, container, false);




        // Inicializar vistas
        etNombre = view.findViewById(R.id.et_nombre);
        etDireccion = view.findViewById(R.id.et_direccion);
        etCelular = view.findViewById(R.id.et_celular);
        etCorreo = view.findViewById(R.id.et_correo);
        etDescripcion = view.findViewById(R.id.et_descripcion);
        spinnerColonia = view.findViewById(R.id.spinner_colonia);
        spinnerTipoReporte = view.findViewById(R.id.spinner_tipo_reporte);
        btnCapturarImagen = view.findViewById(R.id.btn_capturar_imagen);
        btnEnviarReporte = view.findViewById(R.id.btn_enviar_reporte);

        // Evento para tomar foto al presionar la imagen
        btnCapturarImagen.setOnClickListener(v -> {
            verificarPermisoYAbrirCamara();
        });

        // Evento para enviar reporte
        btnEnviarReporte.setOnClickListener(v -> {
            // 1. Obtener los textos de los campos
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();
            String celular = etCelular.getText().toString().trim();
            String descripcion = etDescripcion.getText().toString().trim();
            String colonia = spinnerColonia.getSelectedItem().toString();
            String tipo = spinnerTipoReporte.getSelectedItem().toString();
            String correo = etCorreo.getText().toString().trim();

            // 2. VALIDACIÓN: Revisar si los campos están vacíos
            if (nombre.isEmpty()) {
                etNombre.setError("Escribe tu nombre");
                etNombre.requestFocus();
                return; // Detiene la ejecución para que no envíe nada
            }

            if (direccion.isEmpty()) {
                etDireccion.setError("La dirección es obligatoria");
                etDireccion.requestFocus();
                return;
            }

            if (celular.isEmpty()) {
                etCelular.setError("Ingresa un número de contacto");
                etCelular.requestFocus();
                return;
            }

            if (correo.isEmpty()) {
                etCorreo.setError("El correo es obligatorio");
                etCorreo.requestFocus();
                return;
            }

            if (descripcion.isEmpty()) {
                // Mostramos un Toast y también el error en el cuadro de texto
                etDescripcion.setError("Debes redactar una descripción del reporte");
                Toast.makeText(getContext(), "Por favor, redacte su reporte antes de enviar", Toast.LENGTH_LONG).show();
                etDescripcion.requestFocus();
                return;
            }

            // Validación de imagen (opcional, pero recomendada)
            if (imagenCapturada == null) {
                Toast.makeText(getContext(), "Es necesario tomar una foto como evidencia", Toast.LENGTH_LONG).show();
                return;
            }

            String imagenBase64 = convertirBitmapABase64(imagenCapturada);

            // 3. Configurar Retrofit con los datos del Postman
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://mcaconsultores.com.mx/") // URL del servidor de producción
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            ApiService service = retrofit.create(ApiService.class);

            // Creamos el objeto con los datos del formulario
            ReporteRequest reporte = new ReporteRequest(
                    nombre,
                    direccion,
                    colonia,
                    celular,
                    correo,
                    tipo,
                    descripcion,
                    imagenBase64
            );

            // 4. Token de autorización extraído de tu JSON
            String token = "Bearer a0f4dcad-5903-482f-8982-88ec8bc6156e";

            service.enviarReporte(token, reporte).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(getContext(), "Reporte enviado exitosamente", Toast.LENGTH_LONG).show();
                        limpiarFormulario();
                    } else {
                        try {
                            String errorBody = response.errorBody() != null ? response.errorBody().string() : "No error body";
                            android.util.Log.e("REPORTE_ERROR", "Error 400: " + errorBody);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        Toast.makeText(getContext(), "Error del servidor: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(getContext(), "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        return view;

    }

    // Método para checar si ya tenemos permiso o necesitamos pedirlo
    private void verificarPermisoYAbrirCamara() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            // Ya tenemos permiso, abrimos cámara directo
            abrirCamara();
        } else {
            // No tenemos permiso, lanzamos la solicitud al usuario
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    // Método que ejecuta la intención de la cámara de Android
    private void abrirCamara() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "No se encontró una aplicación de cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarFormulario() {
        etNombre.setText("");
        etDireccion.setText("");
        etCelular.setText("");
        etCorreo.setText("");
        etDescripcion.setText("");
        btnCapturarImagen.setImageResource(android.R.drawable.ic_menu_camera);
        imagenCapturada = null;
    }

    private String convertirBitmapABase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        // Redimensionar para evitar que el String sea demasiado largo para el servidor
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, 480, 640, true);
        // Cambiamos a PNG ya que es el formato que muestra el ejemplo del servidor
        resized.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
        byte[] byteArray = byteArrayOutputStream.toByteArray();
        // Usar NO_WRAP para evitar saltos de línea \n que causan errores 400
        String base64 = android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP);
        return "data:image/png;base64," + base64;
    }

}