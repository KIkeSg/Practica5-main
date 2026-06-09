package com.cbtis.plantillabase;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {
    // Login
    @POST("usuarios/login")
    Call<LoginResponse> loginUsuario(@Body Usuario usuario);

    // Registro usuario
    @POST("usuarios")
    Call<Void> registrarUsuario(@Body UsuarioNuevo usuarioNuevo);

    // Registro trabajo
    @POST("trabajos")
    Call<Void> registrarTrabajo(@Body Trabajo trabajo);

    // Obtener todos los trabajos
    @GET("trabajos")
    Call<List<Trabajo>> obtenerTrabajos();

    // Obtener trabajos filtrados por categoría
    @GET("trabajos/categoria/{categoria}")
    Call<List<Trabajo>> obtenerTrabajosPorCategoria(@Path("categoria") String categoria);

    // Crear cita
    @POST("citas")
    Call<Cita> crearCita(@Body Cita cita);

    // Obtener citas por usuario
    @GET("citas/usuario/{id_usuario}")
    Call<List<Cita>> obtenerCitasPorUsuario(@Path("id_usuario") String idUsuario);

    // Obtener citas por empleador
    @GET("citas/empleador/{id_empleador}")
    Call<List<Cita>> obtenerCitasPorEmpleador(@Path("id_empleador") String idEmpleador);


}
