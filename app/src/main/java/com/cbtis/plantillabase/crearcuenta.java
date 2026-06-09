package com.cbtis.plantillabase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.*;
import retrofit2.converter.gson.GsonConverterFactory;

public class crearcuenta extends AppCompatActivity {

    EditText etNuevoUsuario, etNuevaPassword, etCorreo;
    RadioGroup rgRoles;
    RadioButton rbEmpleado, rbEmpleador;
    Button btnRegistrar;

    ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.crearcuenta);

        etNuevoUsuario = findViewById(R.id.etNuevoUsuario);
        etNuevaPassword = findViewById(R.id.etNuevaPassword);
        etCorreo = findViewById(R.id.etCorreo);
        rgRoles = findViewById(R.id.rgRoles);
        rbEmpleado = findViewById(R.id.rbEmpleado);
        rbEmpleador = findViewById(R.id.rbEmpleador);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        // Configurar Retrofit
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(logging).build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.20.106:5000/") // tu API
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        apiService = retrofit.create(ApiService.class);

        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = etNuevoUsuario.getText().toString().trim();
        String password = etNuevaPassword.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        int selectedId = rgRoles.getCheckedRadioButtonId();

        if(nombre.isEmpty() || password.isEmpty() || correo.isEmpty() || selectedId == -1){
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if(!validarPassword(password)){
            Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número", Toast.LENGTH_LONG).show();
            return;
        }

        String tipo = (selectedId == R.id.rbEmpleado) ? "empleado" : "empleador";

        UsuarioNuevo nuevoUsuario = new UsuarioNuevo(nombre, password, correo, tipo);

        apiService.registrarUsuario(nuevoUsuario).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if(response.isSuccessful()){
                    Toast.makeText(crearcuenta.this, "Usuario registrado correctamente", Toast.LENGTH_LONG).show();

                    // Ir a SegundaActivity
                    Intent intent = new Intent(crearcuenta.this, SegundaActivity.class);
                    startActivity(intent);

                    finish(); // opcional
                } else {
                    Toast.makeText(crearcuenta.this, "Error al registrar: " + response.code(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(crearcuenta.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean validarPassword(String password){
        if(password.length() < 8) return false;
        boolean tieneMayuscula = false;
        boolean tieneNumero = false;

        for(char c : password.toCharArray()){
            if(Character.isUpperCase(c)) tieneMayuscula = true;
            if(Character.isDigit(c)) tieneNumero = true;
        }

        return tieneMayuscula && tieneNumero;
    }
}
