package com.disney.marvelapp.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.disney.marvelapp.R;
import com.disney.marvelapp.utils.VolleyManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private TextInputEditText etName, etEmail, etPassword, etBirthDate;
    private MaterialButton btnRegister;
    private TextView tvLoginLink;
    private ImageButton btnBack;
    private ProgressDialog progressDialog;
    private Calendar calendar;
    private SimpleDateFormat dateFormatterDisplay; // Para mostrar dd/MM/yyyy
    private SimpleDateFormat dateFormatterBackend; // Para enviar yyyy-MM-dd

    private static final String API_URL = "http://10.0.2.2:8080/marvelapp/usuarios/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        calendar = Calendar.getInstance();
        dateFormatterDisplay = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        dateFormatterBackend = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etBirthDate = findViewById(R.id.etBirthDate);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
        btnBack = findViewById(R.id.btnBack);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Registrando usuario...");
        progressDialog.setCancelable(false);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> validateAndRegister());

        tvLoginLink.setOnClickListener(v -> finish());

        btnBack.setOnClickListener(v -> finish());

        etBirthDate.setOnClickListener(v -> showDatePicker());

        // Evitar que el usuario escriba manualmente en el campo de fecha
        etBirthDate.setFocusable(false);
        etBirthDate.setClickable(true);
    }

    private void showDatePicker() {
        // Establecer edad máxima de 13 años
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, -13);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    // Mostrar en formato dd/MM/yyyy para el usuario
                    etBirthDate.setText(dateFormatterDisplay.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR) - 20, // Edad por defecto 20 años
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());
        datePickerDialog.show();
    }

    private void validateAndRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String birthDate = etBirthDate.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || birthDate.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.length() < 3) {
            Toast.makeText(this, "El nombre debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        performRegister(name, email, password, birthDate);
    }

    private void performRegister(String name, String email, String password, String birthDate) {
        Log.d(TAG, "========================================");
        Log.d(TAG, "INICIANDO REGISTRO");
        Log.d(TAG, "URL: " + API_URL);
        Log.d(TAG, "Nombre: " + name);
        Log.d(TAG, "Email: " + email);
        Log.d(TAG, "========================================");

        progressDialog.show();

        // Convertir fecha de dd/MM/yyyy a yyyy-MM-dd para el backend
        String birthDateBackend = convertDateFormat(birthDate);

        // CORREGIDO: Usar los nombres de campos que espera el backend
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("nombre", name);                    // Cambiado de "name" a "nombre"
            jsonBody.put("correo", email);                   // Cambiado de "email" a "correo"
            jsonBody.put("contraseña", password);            // Cambiado de "password" a "contraseña"
            jsonBody.put("fechanacimiento", birthDateBackend); // Cambiado de "birthDate" a "fechanacimiento"

            Log.d(TAG, "JSON creado: " + jsonBody.toString());
        } catch (JSONException e) {
            e.printStackTrace();
            progressDialog.dismiss();
            Toast.makeText(this, "Error al crear petición", Toast.LENGTH_SHORT).show();
            return;
        }

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(
                Request.Method.POST,
                API_URL,
                jsonBody,
                response -> {
                    progressDialog.dismiss();
                    Log.d(TAG, "========================================");
                    Log.d(TAG, "RESPUESTA EXITOSA");
                    Log.d(TAG, "Response: " + response.toString());
                    Log.d(TAG, "========================================");
                    handleRegisterResponse(response);
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "========================================");
                    Log.e(TAG, "ERROR EN REGISTRO");
                    Log.e(TAG, "Error: " + error.toString());

                    if (error.networkResponse != null) {
                        Log.e(TAG, "Status code: " + error.networkResponse.statusCode);
                        try {
                            String errorData = new String(error.networkResponse.data, "UTF-8");
                            Log.e(TAG, "Error data: " + errorData);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    } else {
                        Log.e(TAG, "No network response - Problema de conexión");
                    }
                    Log.e(TAG, "========================================");

                    String errorMessage = "Error de conexión. Verifica tu servidor.";
                    if (error.networkResponse != null) {
                        try {
                            String errorData = new String(error.networkResponse.data, "UTF-8");
                            JSONObject errorJson = new JSONObject(errorData);
                            errorMessage = errorJson.optString("mensaje", "Error en el registro");
                        } catch (Exception e) {
                            errorMessage = "Error al registrar (Código: " + error.networkResponse.statusCode + ")";
                        }
                    }

                    Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
        );

        jsonObjectRequest.setTag(TAG);
        VolleyManager.getInstance(this).addToRequestQueue(jsonObjectRequest);

        Log.d(TAG, "Petición agregada a la cola de Volley");
    }

    private String convertDateFormat(String dateStr) {
        try {
            // Convertir de dd/MM/yyyy (para mostrar) a yyyy-MM-dd (para backend)
            java.util.Date date = dateFormatterDisplay.parse(dateStr);
            return dateFormatterBackend.format(date);
        } catch (Exception e) {
            Log.e(TAG, "Error al convertir fecha: " + e.getMessage());
            return dateStr; // Retornar la fecha original si hay error
        }
    }

    private void handleRegisterResponse(JSONObject response) {
        try {
            boolean success = response.getBoolean("success");
            String mensaje = response.optString("mensaje", ""); // Cambiado de "message" a "mensaje"

            Log.d(TAG, "Success: " + success);
            Log.d(TAG, "Mensaje: " + mensaje);

            if (success) {
                Toast.makeText(this, "¡Registro exitoso! Inicia sesión", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Error al procesar respuesta: " + e.getMessage());
            Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        VolleyManager.getInstance(this).cancelAll(TAG);
    }
}