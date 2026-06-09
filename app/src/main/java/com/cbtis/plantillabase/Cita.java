package com.cbtis.plantillabase;

import com.google.gson.annotations.SerializedName;

public class Cita {
    @SerializedName("descripcion")
    private String descripcion;

    @SerializedName("correo")
    private String correo;

    @SerializedName("usuario_id")
    private String usuario_id;

    @SerializedName("trabajo_id")
    private String trabajo_id;

    @SerializedName("fecha_disponible")   // 👈 nuevo campo
    private String fecha_disponible;

    @SerializedName("empleador_id")
    private String empleador_id;

    // Constructor con fecha
    public Cita(String descripcion, String correo, String usuario_id,
                String trabajo_id, String fecha_disponible, String empleador_id) {
        this.descripcion = descripcion;
        this.correo = correo;
        this.usuario_id = usuario_id;
        this.trabajo_id = trabajo_id;
        this.fecha_disponible = fecha_disponible;
        this.empleador_id = empleador_id;
    }

    // Getters
    public String getDescripcion() { return descripcion; }
    public String getCorreo() { return correo; }
    public String getUsuario_id() { return usuario_id; }
    public String getTrabajo_id() { return trabajo_id; }
    public String getFecha_disponible() { return fecha_disponible; }
    public String getEmpleador_id() { return empleador_id; }
}
