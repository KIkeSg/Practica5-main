package com.cbtis.plantillabase;

public class Usuario {
    private String correo;
    private String password;
    private String tipo;


    public Usuario() {}


    public Usuario(String correo, String password, String tipo) {
        this.correo = correo;
        this.password = password;
        this.tipo = tipo;
    }

    public String getCorreo() { return correo; }
    public String getPassword() { return password; }
    public String getTipo() { return tipo; }
}

