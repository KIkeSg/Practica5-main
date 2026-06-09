package com.cbtis.plantillabase;

public class UsuarioNuevo {
    private String nombre;
    private String password;
    private String correo;
    private String tipo;

    public UsuarioNuevo(String nombre, String password, String correo, String tipo) {
        this.nombre = nombre;
        this.password = password;
        this.correo = correo;
        this.tipo = tipo;
    }
}