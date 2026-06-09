package com.cbtis.plantillabase;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;   // 👈 este es el correcto

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;



public class VistaEmpleador extends AppCompatActivity {

    Button citas, Registrar, btnAgregarFecha;
    EditText nombretrabajo, empresa, descripcion;
    Spinner turnos, categoria;
    DatePicker fechaDisponible;
    SharedPreferences prefs;
    ApiService apiService;

    // Lista global de fechas
    List<String> fechas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vistaempleador);

        // Referencias UI
        citas = findViewById(R.id.citas);
        Registrar = findViewById(R.id.Registrar);
        btnAgregarFecha = findViewById(R.id.btnAgregarFecha);
        nombretrabajo = findViewById(R.id.nombretrabajo);
        empresa = findViewById(R.id.empresa);
        descripcion = findViewById(R.id.descripcion);
        turnos = findViewById(R.id.turnos);
        categoria = findViewById(R.id.categoria);
        fechaDisponible = findViewById(R.id.fechaDisponible);

        // Bloquear fechas pasadas en el DatePicker
        Calendar calendar = Calendar.getInstance();
        fechaDisponible.setMinDate(calendar.getTimeInMillis());

        // Recuperar sesión del empleador
        prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
        String empleadorId = prefs.getString("usuario_id", null);

        // Spinners
        String[] opcionesTurno = {"Mañana", "Tarde"};
        ArrayAdapter<String> adapterTurnos = new ArrayAdapter<>(this, R.layout.spinner_item_azul, opcionesTurno);
        adapterTurnos.setDropDownViewResource(R.layout.spinner_dropdwon_azul);
        turnos.setAdapter(adapterTurnos);

        String[] opcionesCategorias = {"Limpieza", "Agricultura", "Construcción", "Salud"};
        ArrayAdapter<String> adapterCategorias = new ArrayAdapter<>(this, R.layout.spinner_item_azul, opcionesCategorias);
        adapterCategorias.setDropDownViewResource(R.layout.spinner_dropdwon_azul);
        categoria.setAdapter(adapterCategorias);

        // Configuración Retrofit directa
        OkHttpClient client = new OkHttpClient.Builder().build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.20.106:5000/")
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        apiService = retrofit.create(ApiService.class);

        // Acción del botón Agregar Fecha
        btnAgregarFecha.setOnClickListener(v -> {
            int day = fechaDisponible.getDayOfMonth();
            int month = fechaDisponible.getMonth() + 1;
            int year = fechaDisponible.getYear();
            String fechaTxt = year + "-" + month + "-" + day;

            if (!fechas.contains(fechaTxt)) {
                fechas.add(fechaTxt);
                Toast.makeText(this, "Fecha agregada: " + fechaTxt, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Esa fecha ya está en la lista", Toast.LENGTH_SHORT).show();
            }
        });

        // Acción del botón Registrar
        Registrar.setOnClickListener(v -> {
            String nombre = nombretrabajo.getText().toString();
            String empresaTxt = empresa.getText().toString();
            String descripcionTxt = descripcion.getText().toString();
            String turnoTxt = turnos.getSelectedItem().toString();
            String categoriaTxt = categoria.getSelectedItem().toString();

            if (fechas.isEmpty()) {
                Toast.makeText(this, "Debes agregar al menos una fecha", Toast.LENGTH_SHORT).show();
                return;
            }

            // Crear objeto Trabajo con empleador_id y todas las fechas
            Trabajo trabajo = new Trabajo(
                    nombre,
                    descripcionTxt,
                    turnoTxt,
                    categoriaTxt,
                    empresaTxt,
                    fechas,
                    empleadorId
            );

            Call<Void> call = apiService.registrarTrabajo(trabajo);
            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(VistaEmpleador.this, "Trabajo registrado correctamente", Toast.LENGTH_SHORT).show();
                        nombretrabajo.setText("");
                        empresa.setText("");
                        descripcion.setText("");
                        fechas.clear(); // limpiar lista después de registrar
                    } else {
                        Toast.makeText(VistaEmpleador.this, "Error al registrar trabajo", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(VistaEmpleador.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });


        citas.setOnClickListener(v -> {
            if (empleadorId == null) {
                Toast.makeText(this, "Error: empleador no logueado", Toast.LENGTH_SHORT).show();
                return;
            }

            Call<List<Cita>> call = apiService.obtenerCitasPorEmpleador(empleadorId);
            call.enqueue(new Callback<List<Cita>>() {
                @Override
                public void onResponse(Call<List<Cita>> call, Response<List<Cita>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Cita> citasList = response.body();

                        if (citasList.isEmpty()) {
                            Toast.makeText(VistaEmpleador.this, "No hay citas registradas", Toast.LENGTH_SHORT).show();
                        } else {
                            // Inflar tu XML del diálogo (miscitas.xml o cita.xml)
                            View dialogView = LayoutInflater.from(VistaEmpleador.this)
                                    .inflate(R.layout.miscitas, null);

                            ListView listView = dialogView.findViewById(R.id.listViewCitas);

                            // Usar tu adaptador personalizado que infla item_cita.xml
                            CitaAdapter adapter = new CitaAdapter(VistaEmpleador.this, citasList);
                            listView.setAdapter(adapter);

                            // Mostrar el AlertDialog con tu XML
                            new AlertDialog.Builder(VistaEmpleador.this)
                                    .setTitle("Citas programadas ")
                                    .setView(dialogView)
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    } else {
                        Toast.makeText(VistaEmpleador.this, "Error al obtener citas", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<List<Cita>> call, Throwable t) {
                    Toast.makeText(VistaEmpleador.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });



    }
}
