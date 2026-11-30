package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private EditText inputNombre, inputOtraEspecie, inputEdad, inputDescripcion;
    private View layoutOtraEspecie;
    private Spinner spinnerEspecie, spinnerEstado;
    private RadioGroup radioSexo;
    private CheckBox checkVacunado;
    private Button btnActualizar;
    private DocumentReference documento;
    private ListenerRegistration registroCarga;
    private boolean datosCargados = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        String idMascota = getIntent().getStringExtra(ListarActivity.EXTRA_ID);
        if (idMascota == null) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        inputNombre = findViewById(R.id.input_nombre);
        inputOtraEspecie = findViewById(R.id.input_otra_especie);
        layoutOtraEspecie = findViewById(R.id.layout_otra_especie);
        inputEdad = findViewById(R.id.input_edad);
        inputDescripcion = findViewById(R.id.input_descripcion);
        spinnerEspecie = findViewById(R.id.spinner_especie);
        spinnerEstado = findViewById(R.id.spinner_estado);
        radioSexo = findViewById(R.id.radio_sexo);
        checkVacunado = findViewById(R.id.check_vacunado);
        btnActualizar = findViewById(R.id.btn_actualizar);

        configurarSpinner(spinnerEspecie, R.array.especies);
        configurarSpinner(spinnerEstado, R.array.estados);

        spinnerEspecie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean esOtro = "Otro".equals(parent.getItemAtPosition(position).toString());
                layoutOtraEspecie.setVisibility(esOtro ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        documento = FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .document(idMascota);

        cargarDatos();

        btnActualizar.setOnClickListener(v -> actualizar());
        findViewById(R.id.btn_volver).setOnClickListener(v -> finish());
    }

    private void configurarSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void seleccionarEnSpinner(Spinner spinner, String valor) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(valor)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void cargarDatos() {
        registroCarga = documento.addSnapshotListener((snapshot, e) -> {
            if (e != null) {
                Toast.makeText(this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
            if (datosCargados || snapshot == null) {
                return;
            }
            if (!snapshot.exists()) {
                if (snapshot.getMetadata().isFromCache()) {
                    return;
                }
                Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            Mascota m = snapshot.toObject(Mascota.class);
            if (m != null) {
                llenarFormulario(m);
                datosCargados = true;
                registroCarga.remove();
            }
        });
    }

    private void llenarFormulario(Mascota m) {
        inputNombre.setText(m.getNombre());
        if ("Macho".equals(m.getSexo())) {
            radioSexo.check(R.id.radio_macho);
        } else if ("Hembra".equals(m.getSexo())) {
            radioSexo.check(R.id.radio_hembra);
        }
        seleccionarEnSpinner(spinnerEspecie, m.getEspecie());
        inputOtraEspecie.setText(m.getOtraEspecie());
        layoutOtraEspecie.setVisibility("Otro".equals(m.getEspecie()) ? View.VISIBLE : View.GONE);
        inputEdad.setText(String.valueOf(m.getEdad()));
        checkVacunado.setChecked(m.isVacunado());
        seleccionarEnSpinner(spinnerEstado, m.getEstado());
        inputDescripcion.setText(m.getDescripcion());
        btnActualizar.setEnabled(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (registroCarga != null) {
            registroCarga.remove();
        }
    }

    private void actualizar() {
        String nombre = inputNombre.getText().toString().trim();
        String edadTexto = inputEdad.getText().toString().trim();
        String descripcion = inputDescripcion.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            inputNombre.setError("Ingresa el nombre");
            inputNombre.requestFocus();
            return;
        }
        int sexoSeleccionado = radioSexo.getCheckedRadioButtonId();
        if (sexoSeleccionado == -1) {
            Toast.makeText(this, "Selecciona el sexo", Toast.LENGTH_SHORT).show();
            return;
        }
        if (spinnerEspecie.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecciona la especie", Toast.LENGTH_SHORT).show();
            return;
        }
        String especie = spinnerEspecie.getSelectedItem().toString();
        String otraEspecie = inputOtraEspecie.getText().toString().trim();
        if ("Otro".equals(especie) && TextUtils.isEmpty(otraEspecie)) {
            inputOtraEspecie.setError("Indica qué especie es");
            inputOtraEspecie.requestFocus();
            return;
        }
        if (!"Otro".equals(especie)) {
            otraEspecie = null;
        }
        if (TextUtils.isEmpty(edadTexto)) {
            inputEdad.setError("Ingresa la edad");
            inputEdad.requestFocus();
            return;
        }
        int edad = Integer.parseInt(edadTexto);
        if (spinnerEstado.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Selecciona el estado", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(descripcion)) {
            inputDescripcion.setError("Ingresa una descripción");
            inputDescripcion.requestFocus();
            return;
        }

        String sexo = sexoSeleccionado == R.id.radio_macho ? "Macho" : "Hembra";

        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", nombre);
        cambios.put("especie", especie);
        cambios.put("otraEspecie", otraEspecie);
        cambios.put("sexo", sexo);
        cambios.put("edad", edad);
        cambios.put("vacunado", checkVacunado.isChecked());
        cambios.put("estado", spinnerEstado.getSelectedItem().toString());
        cambios.put("descripcion", descripcion);

        documento.update(cambios)
                .addOnFailureListener(e -> Toast.makeText(getApplicationContext(),
                        "Error al actualizar: " + e.getMessage(), Toast.LENGTH_LONG).show());

        Toast.makeText(this, "Cambios guardados correctamente", Toast.LENGTH_SHORT).show();
        volverAlListado();
    }

    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
