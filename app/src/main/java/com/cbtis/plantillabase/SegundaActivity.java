package com.cbtis.plantillabase;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class SegundaActivity extends AppCompatActivity {

    EditText etUsuario, etPassword;
    Button btnLoginEmpleado, btnCrearCuenta;
    RadioButton rbEmpleado, rbEmpleador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_segunda);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLoginEmpleado = findViewById(R.id.btnLoginEmpleado);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);
        rbEmpleado = findViewById(R.id.rbEmpleado);
        rbEmpleador = findViewById(R.id.rbEmpleador);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.20.106:5000/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService apiService = retrofit.create(ApiService.class);

        btnLoginEmpleado.setOnClickListener(v -> {
            String correo = etUsuario.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String tipo = rbEmpleado.isChecked() ? "empleado" : rbEmpleador.isChecked() ? "empleador" : "";

            if (correo.isEmpty() || password.isEmpty() || tipo.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos y selecciona tipo", Toast.LENGTH_SHORT).show();
                return;
            }

            Usuario usuario = new Usuario(correo, password, tipo);

            apiService.loginUsuario(usuario).enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String mensaje = response.body().getMensaje();
                        String tipoBD = response.body().getTipo();

                        Toast.makeText(SegundaActivity.this, mensaje, Toast.LENGTH_SHORT).show();

                        if (mensaje.equals("inicia sesion")) {
                            // Guardar datos de sesión en SharedPreferences
                            SharedPreferences prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();
                            editor.putString("usuario_id", response.body().getUsuarioId());
                            editor.putString("correo", response.body().getCorreo());
                            editor.putString("rol", tipoBD);
                            editor.apply();

                            // Redirigir según el rol
                            if (tipoBD.equals("empleado")) {
                                startActivity(new Intent(SegundaActivity.this, VistaEmpleado.class));
                            } else if (tipoBD.equals("empleador")) {
                                startActivity(new Intent(SegundaActivity.this, VistaEmpleador.class));
                            }
                            finish();
                        } else if (mensaje.equals("tipo incorrecto")) {
                            Toast.makeText(SegundaActivity.this, "El tipo seleccionado no coincide con la cuenta", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(SegundaActivity.this, "Cuenta inexistente", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Toast.makeText(SegundaActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        btnCrearCuenta.setOnClickListener(v -> {
            startActivity(new Intent(SegundaActivity.this, crearcuenta.class));
        });
    }
}
