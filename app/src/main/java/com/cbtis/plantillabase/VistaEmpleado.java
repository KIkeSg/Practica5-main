package com.cbtis.plantillabase;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class VistaEmpleado extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TrabajoAdapter adapter;
    private TextView txtEmpty;
    private Spinner spinnerCategorias;
    private ListView listViewCitas;
    private Button btnMisCitas;

    private ApiService apiService;
    private boolean mostrandoCitas = false; // bandera para alternar

    // Tus categorías reales
    private String[] categorias = {"Todos", "Limpieza", "Agricultura", "Construcción", "Salud"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.vistaempleado);

        recyclerView = findViewById(R.id.recyclerTrabajos);
        txtEmpty = findViewById(R.id.txtEmpty);
        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        listViewCitas = findViewById(R.id.listViewCitas);
        btnMisCitas = findViewById(R.id.btnMisCitas);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Configurar Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://192.168.20.106:5000/") // tu API base
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);

        // Configurar Spinner con tus categorías
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categorias);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategorias.setAdapter(adapterSpinner);

        // Seleccionar "Todos" por defecto
        spinnerCategorias.setSelection(0);

        // Listener del Spinner
        spinnerCategorias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!mostrandoCitas) { // solo carga trabajos si no estás viendo citas
                    String categoria = categorias[position];
                    if (categoria.equals("Todos")) {
                        cargarTrabajos();
                    } else {
                        cargarTrabajosPorCategoria(categoria);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Botón Mis Citas (toggle)
        btnMisCitas.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
            String usuarioId = prefs.getString("usuario_id", null);

            if (!mostrandoCitas) {
                // Mostrar citas
                if (usuarioId != null) {
                    cargarCitasUsuario(usuarioId);
                    mostrandoCitas = true;
                    btnMisCitas.setText("Ver Trabajos");
                } else {
                    mostrarError("Error: usuario no logueado");
                }
            } else {
                // Volver a mostrar trabajos
                cargarTrabajos();
                mostrandoCitas = false;
                btnMisCitas.setText("Mis Citas");
            }
        });

        cargarTrabajos();
    }

    private void cargarTrabajos() {
        Call<List<Trabajo>> call = apiService.obtenerTrabajos();
        call.enqueue(new Callback<List<Trabajo>>() {
            @Override
            public void onResponse(Call<List<Trabajo>> call, Response<List<Trabajo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarTrabajos(response.body());
                } else {
                    mostrarError("Error al obtener trabajos");
                }
            }

            @Override
            public void onFailure(Call<List<Trabajo>> call, Throwable t) {
                mostrarError("Fallo de conexión: " + t.getMessage());
            }
        });
    }

    private void cargarTrabajosPorCategoria(String categoria) {
        Call<List<Trabajo>> call = apiService.obtenerTrabajosPorCategoria(categoria);
        call.enqueue(new Callback<List<Trabajo>>() {
            @Override
            public void onResponse(Call<List<Trabajo>> call, Response<List<Trabajo>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarTrabajos(response.body());
                } else {
                    mostrarError("Error al obtener trabajos por categoría");
                }
            }

            @Override
            public void onFailure(Call<List<Trabajo>> call, Throwable t) {
                mostrarError("Fallo de conexión: " + t.getMessage());
            }
        });
    }

    private void cargarCitasUsuario(String idUsuario) {
        Call<List<Cita>> call = apiService.obtenerCitasPorUsuario(idUsuario);
        call.enqueue(new Callback<List<Cita>>() {
            @Override
            public void onResponse(Call<List<Cita>> call, Response<List<Cita>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    mostrarCitas(response.body());
                } else {
                    mostrarError("Error al obtener citas");
                }
            }

            @Override
            public void onFailure(Call<List<Cita>> call, Throwable t) {
                mostrarError("Fallo de conexión: " + t.getMessage());
            }
        });
    }

    // 🔥 Este método lo llamas después de crear una cita nueva para refrescar automáticamente
    public void refrescarCitasDespuesDeCrear() {
        SharedPreferences prefs = getSharedPreferences("SesionUsuario", MODE_PRIVATE);
        String usuarioId = prefs.getString("usuario_id", null);
        if (usuarioId != null) {
            cargarCitasUsuario(usuarioId);
            mostrandoCitas = true;
            btnMisCitas.setText("Ver Trabajos");
        }
    }

    private void mostrarTrabajos(List<Trabajo> listaTrabajos) {
        if (listaTrabajos.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            listViewCitas.setVisibility(View.GONE);
            txtEmpty.setText("No hay trabajos disponibles");
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            listViewCitas.setVisibility(View.GONE);
            adapter = new TrabajoAdapter(listaTrabajos);
            recyclerView.setAdapter(adapter);
        }
    }

    private void mostrarCitas(List<Cita> listaCitas) {
        if (listaCitas.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            listViewCitas.setVisibility(View.GONE);
            txtEmpty.setText("No tienes citas registradas");
        } else {
            txtEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.GONE);
            listViewCitas.setVisibility(View.VISIBLE);

            CitaAdapter citaAdapter = new CitaAdapter(this, listaCitas);
            listViewCitas.setAdapter(citaAdapter);
        }
    }

    private void mostrarError(String mensaje) {
        txtEmpty.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        listViewCitas.setVisibility(View.GONE);
        txtEmpty.setText(mensaje);
    }
}
