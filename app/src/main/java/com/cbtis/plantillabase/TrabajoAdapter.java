package com.cbtis.plantillabase;

import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TrabajoAdapter extends RecyclerView.Adapter<TrabajoAdapter.TrabajoViewHolder> {

    private List<Trabajo> listaTrabajos;

    public TrabajoAdapter(List<Trabajo> listaTrabajos) {
        this.listaTrabajos = listaTrabajos;
    }

    @NonNull
    @Override
    public TrabajoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_trabajo, parent, false);
        return new TrabajoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrabajoViewHolder holder, int position) {
        Trabajo trabajo = listaTrabajos.get(position);

        holder.txtNombreTrabajo.setText(trabajo.getNombre_trabajo());
        holder.txtDescripcion.setText(trabajo.getDescripcion());
        holder.txtTurno.setText("Turno: " + trabajo.getTurno());
        holder.txtCategoria.setText("Categoría: " + trabajo.getCategoria());
        holder.txtEmpresa.setText("Empresa: " + trabajo.getEmpresa());
        holder.txtFechas.setText("Fechas: " + trabajo.getFechas_disponibles().toString());

        // Botón para agendar cita
        holder.btnAgendarCita.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(v.getContext()).inflate(R.layout.citas, null);
            EditText edtDescripcion = dialogView.findViewById(R.id.edtDescripcion);
            EditText edtCorreo = dialogView.findViewById(R.id.edtCorreo);
            Spinner spinnerFechas = dialogView.findViewById(R.id.spinnerFechas);

            // Poblar el spinner con placeholder + fechas del trabajo
            List<String> fechasDisponibles = new ArrayList<>();
            fechasDisponibles.add("Escoge el día de tu cita"); // 👈 texto predeterminado
            fechasDisponibles.addAll(trabajo.getFechas_disponibles());

            ArrayAdapter<String> adapterFechas = new ArrayAdapter<>(
                    v.getContext(),
                    android.R.layout.simple_spinner_item,
                    fechasDisponibles
            );
            adapterFechas.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerFechas.setAdapter(adapterFechas);

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Agendar cita")
                    .setView(dialogView)
                    .setPositiveButton("Guardar", (dialog, which) -> {
                        String descripcion = edtDescripcion.getText().toString().trim();
                        String correo = edtCorreo.getText().toString().trim();
                        String fechaSeleccionada = spinnerFechas.getSelectedItem().toString();

                        if (descripcion.isEmpty() || correo.isEmpty()) {
                            Toast.makeText(v.getContext(), "Debes ingresar descripción y correo", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (fechaSeleccionada.equals("Escoge el día de tu cita")) {
                            Toast.makeText(v.getContext(), "Debes seleccionar una fecha válida", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        SharedPreferences prefs = v.getContext().getSharedPreferences("SesionUsuario", v.getContext().MODE_PRIVATE);
                        String usuarioId = prefs.getString("usuario_id", null);

                        if (usuarioId == null) {
                            Toast.makeText(v.getContext(), "Error: usuario no logueado", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Retrofit retrofit = new Retrofit.Builder()
                                .baseUrl("http://192.168.20.106:5000/")
                                .addConverterFactory(GsonConverterFactory.create())
                                .build();

                        ApiService apiService = retrofit.create(ApiService.class);

                        // Crear objeto Cita con fecha seleccionada
                        Cita nuevaCita = new Cita(
                                descripcion,
                                correo,
                                usuarioId,
                                trabajo.getId(),
                                fechaSeleccionada,
                                trabajo.getEmpleador_id()
                        );

                        Call<Cita> call = apiService.crearCita(nuevaCita);
                        call.enqueue(new Callback<Cita>() {
                            @Override
                            public void onResponse(Call<Cita> call, Response<Cita> response) {
                                if (response.isSuccessful()) {
                                    Toast.makeText(v.getContext(), "Cita creada correctamente", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(v.getContext(), "Error al crear cita", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<Cita> call, Throwable t) {
                                Toast.makeText(v.getContext(), "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return listaTrabajos.size();
    }

    public static class TrabajoViewHolder extends RecyclerView.ViewHolder {
        TextView txtNombreTrabajo, txtDescripcion, txtTurno, txtCategoria, txtEmpresa, txtFechas;
        Button btnAgendarCita;

        public TrabajoViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNombreTrabajo = itemView.findViewById(R.id.txtNombreTrabajo);
            txtDescripcion = itemView.findViewById(R.id.txtDescripcion);
            txtTurno = itemView.findViewById(R.id.txtTurno);
            txtCategoria = itemView.findViewById(R.id.txtCategoria);
            txtEmpresa = itemView.findViewById(R.id.txtEmpresa);
            txtFechas = itemView.findViewById(R.id.txtFechas);
            btnAgendarCita = itemView.findViewById(R.id.btnAgendarCita);
        }
    }
}
