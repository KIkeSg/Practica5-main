package com.cbtis.plantillabase;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnPagina1, btnPagina2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnPagina1 = findViewById(R.id.btnPagina1);
        btnPagina2 = findViewById(R.id.btnPagina2);

        btnPagina1.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SegundaActivity.class );
            startActivity(intent);
        });

        btnPagina2.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, crearcuenta.class);
            startActivity(intent);
        });
    }
}
