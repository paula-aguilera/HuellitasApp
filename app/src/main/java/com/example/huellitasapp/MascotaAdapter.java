package com.example.huellitasapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {
    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    private final List<Mascota> mascotas;
    private final OnMascotaClickListener listener;

    public MascotaAdapter(List<Mascota> mascotas, OnMascotaClickListener listener) {
        this.mascotas = mascotas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);
        return new MascotaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {
        Mascota mascota = mascotas.get(position);

        holder.txtEmoji.setText(emojiEspecie(mascota.getEspecie()));
        holder.txtNombre.setText(mascota.getNombre());
        holder.txtEspecieEdad.setText(textoEspecie(mascota) + (mascota.getSexo() == null ? "" : " · " + mascota.getSexo()) + " · " + textoEdad(mascota.getEdad()));
        holder.txtVacunado.setText(mascota.isVacunado() ? "✔ Vacunas al día" : "✘ Vacunas pendientes");
        holder.txtVacunado.setTextColor(Color.parseColor(mascota.isVacunado() ? "#2E7D32" : "#C62828"));
        holder.txtEstado.setText(mascota.getEstado());
        pintarEstado(holder.txtEstado, mascota.getEstado());

        holder.itemView.setOnClickListener(v -> listener.onMascotaClick(mascota));
    }

    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    public static String emojiEspecie(String especie) {
        if ("Perro".equals(especie)) {
            return "🐶";
        } else if ("Gato".equals(especie)) {
            return "🐱";
        } else {
            return "🐾";
        }
    }

    public static String textoEspecie(Mascota m) {
        if ("Otro".equals(m.getEspecie()) && m.getOtraEspecie() != null && !m.getOtraEspecie().isEmpty()) {
            return m.getOtraEspecie();
        }
        return m.getEspecie();
    }

    public static String textoEdad(int edad) {
        return edad + (edad == 1 ? " año" : " años");
    }

    public static int colorEstado(String estado) {
        if ("Disponible".equals(estado)) {
            return Color.parseColor("#2E7D32");
        } else if ("En proceso".equals(estado)) {
            return Color.parseColor("#EF6C00");
        } else {
            return Color.parseColor("#757575");
        }
    }

    public static void pintarEstado(TextView etiqueta, String estado) {
        etiqueta.getBackground().mutate().setTint(colorEstado(estado));
    }

    static class MascotaViewHolder extends RecyclerView.ViewHolder {
        TextView txtEmoji, txtNombre, txtEspecieEdad, txtVacunado, txtEstado;

        MascotaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtEmoji = itemView.findViewById(R.id.item_emoji);
            txtNombre = itemView.findViewById(R.id.item_nombre);
            txtEspecieEdad = itemView.findViewById(R.id.item_especie_edad);
            txtVacunado = itemView.findViewById(R.id.item_vacunado);
            txtEstado = itemView.findViewById(R.id.item_estado);
        }
    }
}
