package com.example.huellitasapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private TextView txtEmoji, txtNombre, txtEspecie, txtSexo, txtEdad, txtVacunado, txtEstado, txtEstadoFicha,
            txtDescripcion;
    private String idMascota;
    private DocumentReference documento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        idMascota = getIntent().getStringExtra(ListarActivity.EXTRA_ID);
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtEmoji = findViewById(R.id.ver_emoji);
        txtNombre = findViewById(R.id.ver_nombre);
        txtEspecie = findViewById(R.id.ver_especie);
        txtSexo = findViewById(R.id.ver_sexo);
        txtEdad = findViewById(R.id.ver_edad);
        txtVacunado = findViewById(R.id.ver_vacunado);
        txtEstado = findViewById(R.id.ver_estado);
        txtEstadoFicha = findViewById(R.id.ver_estado_ficha);
        txtDescripcion = findViewById(R.id.ver_descripcion);
        Button btnEditar = findViewById(R.id.btn_editar);
        Button btnEliminar = findViewById(R.id.btn_eliminar);

        findViewById(R.id.btn_volver).setOnClickListener(v -> finish());

        documento = FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .document(idMascota);

        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditarActivity.class);
            intent.putExtra(ListarActivity.EXTRA_ID, idMascota);
            startActivity(intent);
        });

        btnEliminar.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Seguro que deseas eliminar a " + txtNombre.getText()
                        + "? Esta acción no se puede deshacer.")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> eliminar())
                .setNegativeButton("Cancelar", null)
                .show());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (documento != null) {
            cargarMascota();
        }
    }

    private void cargarMascota() {
        documento.get()
                .addOnSuccessListener(snapshot -> {
                    if (!snapshot.exists()) {
                        Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }
                    Mascota m = snapshot.toObject(Mascota.class);
                    if (m != null) {
                        m.setId(snapshot.getId());
                        mostrar(m);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrar(Mascota m) {
        txtEmoji.setText(MascotaAdapter.emojiEspecie(m.getEspecie()));
        txtNombre.setText(m.getNombre());
        txtEspecie.setText(MascotaAdapter.textoEspecie(m));
        txtSexo.setText(m.getSexo() == null ? "Sin información" : m.getSexo());
        txtEdad.setText(MascotaAdapter.textoEdad(m.getEdad()));
        txtVacunado.setText(m.isVacunado() ? "✔ Sí, vacunas al día" : "✘ No, vacunas pendientes");
        txtVacunado.setTextColor(Color.parseColor(m.isVacunado() ? "#2E7D32" : "#C62828"));
        txtEstado.setText(m.getEstado());
        MascotaAdapter.pintarEstado(txtEstado, m.getEstado());
        txtEstadoFicha.setText(m.getEstado());
        txtEstadoFicha.setTextColor(MascotaAdapter.colorEstado(m.getEstado()));
        txtDescripcion.setText(m.getDescripcion());
    }

    private void eliminar() {
        documento.delete()
                .addOnFailureListener(e -> Toast.makeText(getApplicationContext(),
                        "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());

        Toast.makeText(this, "Mascota eliminada", Toast.LENGTH_SHORT).show();
        volverAlListado();
    }

    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
