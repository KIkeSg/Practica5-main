package com.cbtis.plantillabase;

import java.util.List;

public class Trabajo {
    private String id;
    private String nombre_trabajo;
    private String descripcion;
    private String turno;
    private String categoria;
    private String empresa;
    private List<String> fechas_disponibles;
    private String empleador_id;

    // Constructor con id (para cuando lo recibes de la API)
    public Trabajo(String id, String nombre_trabajo, String descripcion, String turno,
                   String categoria, String empresa, List<String> fechas_disponibles,
                   String empleador_id) {
        this.id = id;
        this.nombre_trabajo = nombre_trabajo;
        this.descripcion = descripcion;
        this.turno = turno;
        this.categoria = categoria;
        this.empresa = empresa;
        this.fechas_disponibles = fechas_disponibles;
        this.empleador_id = empleador_id;
    }

    // Constructor sin id (para compatibilidad con tu código anterior)
    public Trabajo(String nombre_trabajo, String descripcion, String turno,
                   String categoria, String empresa, List<String> fechas_disponibles,
                   String empleador_id) {
        this.nombre_trabajo = nombre_trabajo;
        this.descripcion = descripcion;
        this.turno = turno;
        this.categoria = categoria;
        this.empresa = empresa;
        this.fechas_disponibles = fechas_disponibles;
        this.empleador_id = empleador_id;
    }

    // Getters
    public String getId() { return id; } // 👈 ahora sí existe
    public String getNombre_trabajo() { return nombre_trabajo; }
    public String getDescripcion() { return descripcion; }
    public String getTurno() { return turno; }
    public String getCategoria() { return categoria; }
    public String getEmpresa() { return empresa; }
    public List<String> getFechas_disponibles() { return fechas_disponibles; }
    public String getEmpleador_id() { return empleador_id; }
}
