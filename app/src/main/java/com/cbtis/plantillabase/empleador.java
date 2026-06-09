package com.cbtis.plantillabase;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class empleador extends AppCompatActivity {

    EditText etUsuario, etPassword;
    Button btnLoginEmpleado, btnCrearCuenta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_segunda);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnLoginEmpleado = findViewById(R.id.btnLoginEmpleado);
        btnCrearCuenta = findViewById(R.id.btnCrearCuenta);


        btnLoginEmpleado.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if(usuario.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            } else if(!validarPassword(password)){
                Toast.makeText(this, "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número", Toast.LENGTH_LONG).show();
            } else {

                if(usuario.equals("empleado") && password.equals("1234")){
                    Toast.makeText(this, "Login correcto", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            }
        });


        btnCrearCuenta.setOnClickListener(v -> {
            Intent intent = new Intent(empleador.this, crearcuenta.class);
            startActivity(intent);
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
