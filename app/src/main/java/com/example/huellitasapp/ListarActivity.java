package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class ListarActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "id_mascota";
    public static final String COLECCION = "mascotas";

    private final List<Mascota> mascotas = new ArrayList<>();
    private MascotaAdapter adapter;
    private View vistaVacia;

    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        RecyclerView recycler = findViewById(R.id.recycler_mascotas);
        vistaVacia = findViewById(R.id.vista_vacia);
        ExtendedFloatingActionButton fabAgregar = findViewById(R.id.fab_agregar);

        adapter = new MascotaAdapter(mascotas, mascota -> {
            Intent intent = new Intent(this, VerActivity.class);
            intent.putExtra(EXTRA_ID, mascota.getId());
            startActivity(intent);
        });
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        fabAgregar.setOnClickListener(v ->
                startActivity(new Intent(this, AgregarActivity.class)));

        findViewById(R.id.btn_salir).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Salir")
                .setMessage("¿Deseas salir de HuellitasApp?")
                .setPositiveButton("Salir", (dialog, which) -> finishAffinity())
                .setNegativeButton("Cancelar", null)
                .show());

        db = FirebaseFirestore.getInstance();
    }

    @Override
    protected void onStart() {
        super.onStart();
        escucharTiempoReal();
    }

    private void escucharTiempoReal() {
        listener = db.collection(COLECCION)
                .orderBy("nombre", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error al leer: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    mascotas.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Mascota m = doc.toObject(Mascota.class);
                            if (m != null) {
                                m.setId(doc.getId());
                                mascotas.add(m);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    vistaVacia.setVisibility(mascotas.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }
}
