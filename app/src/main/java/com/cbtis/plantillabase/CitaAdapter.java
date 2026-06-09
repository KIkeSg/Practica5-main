package com.cbtis.plantillabase;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.List;

public class CitaAdapter extends ArrayAdapter<Cita> {

    public CitaAdapter(Context context, List<Cita> citas) {
        super(context, 0, citas);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Cita cita = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_cita, parent, false);
        }

        TextView txtDescripcion = convertView.findViewById(R.id.txtDescripcion);
        TextView txtCorreo = convertView.findViewById(R.id.txtCorreo);
        TextView txtFecha = convertView.findViewById(R.id.txtFecha);

        txtDescripcion.setText("Descripción: " + cita.getDescripcion());
        txtCorreo.setText("Correo: " + cita.getCorreo());
        txtFecha.setText("Fecha: " + cita.getFecha_disponible());

        return convertView;
    }
}
