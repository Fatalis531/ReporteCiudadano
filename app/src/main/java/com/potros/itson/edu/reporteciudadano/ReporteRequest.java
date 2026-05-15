package com.potros.itson.edu.reporteciudadano;

import com.google.gson.annotations.SerializedName;

public class ReporteRequest {
    @SerializedName("nombre_interesado")
    public String nombre_interesado;

    @SerializedName("direccion")
    public String direccion;

    @SerializedName("colonia")
    public String colonia;

    @SerializedName("celular")
    public String celular;

    @SerializedName("correo")
    public String correo;

    @SerializedName("tipo")
    public String tipo;

    @SerializedName("descripcion")
    public String descripcion;

    @SerializedName("imagen")
    public String imagen;

    public ReporteRequest(String nombre, String dir, String col, String cel, String mail, String tip, String desc, String img) {
        this.nombre_interesado = nombre;
        this.direccion = dir;
        this.colonia = col;
        this.celular = cel;
        this.correo = mail;
        this.tipo = tip;
        this.descripcion = desc;
        this.imagen = img;
    }
}
