package com.example.huellitasapp;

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

import com.google.firebase.firestore.FirebaseFirestore;

public class AgregarActivity extends AppCompatActivity {

    private EditText inputNombre, inputOtraEspecie, inputEdad, inputDescripcion;
    private View layoutOtraEspecie;
    private Spinner spinnerEspecie, spinnerEstado;
    private RadioGroup radioSexo;
    private CheckBox checkVacunado;
    private Button btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        inputNombre = findViewById(R.id.input_nombre);
        inputOtraEspecie = findViewById(R.id.input_otra_especie);
        layoutOtraEspecie = findViewById(R.id.layout_otra_especie);
        inputEdad = findViewById(R.id.input_edad);
        inputDescripcion = findViewById(R.id.input_descripcion);
        spinnerEspecie = findViewById(R.id.spinner_especie);
        spinnerEstado = findViewById(R.id.spinner_estado);
        radioSexo = findViewById(R.id.radio_sexo);
        checkVacunado = findViewById(R.id.check_vacunado);
        btnGuardar = findViewById(R.id.btn_guardar);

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

        btnGuardar.setOnClickListener(v -> guardar());
        findViewById(R.id.btn_volver).setOnClickListener(v -> finish());
    }

    private void configurarSpinner(Spinner spinner, int arrayId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void guardar() {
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

        Mascota mascota = new Mascota(
                nombre,
                especie,
                otraEspecie,
                sexo,
                edad,
                checkVacunado.isChecked(),
                spinnerEstado.getSelectedItem().toString(),
                descripcion);

        FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .add(mascota)
                .addOnFailureListener(e -> Toast.makeText(getApplicationContext(),
                        "Error al registrar: " + e.getMessage(), Toast.LENGTH_LONG).show());

        Toast.makeText(this, "Mascota registrada correctamente", Toast.LENGTH_SHORT).show();
        finish();
    }
}
