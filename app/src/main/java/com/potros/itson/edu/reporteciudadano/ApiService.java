package com.potros.itson.edu.reporteciudadano;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    @POST("apireporte/reporte.php")
    Call<Void> enviarReporte(
            @Header("Authorization") String token,
            @Body ReporteRequest reporte
    );
}