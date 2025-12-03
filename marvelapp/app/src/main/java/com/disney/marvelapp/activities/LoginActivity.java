package com.disney.marvelapp.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.disney.marvelapp.R;
import com.disney.marvelapp.utils.SharedPreferencesManager;
import com.disney.marvelapp.utils.VolleyManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvRegisterLink;
    private SharedPreferencesManager preferencesManager;
    private ProgressDialog progressDialog;

    // URL corregida - agregado /login al final
    private static final String API_URL = "http://10.0.2.2:8080/marvelapp/usuarios/login";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferencesManager = new SharedPreferencesManager(this);
        if (preferencesManager.isLoggedIn()) {
            navigateToMain();
            return;
        }

        setContentView(R.layout.activity_login);

        initializeViews();
        setupListeners();
    }

    private void initializeViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Iniciando sesión...");
        progressDialog.setCancelable(false);
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(v -> validateAndLogin());

        tvRegisterLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void validateAndLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.error_invalid_email, Toast.LENGTH_SHORT).show();
            return;
        }

        performLogin(email, password);
    }

    private void performLogin(String email, String password) {
        progressDialog.show();

        // CORREGIDO: Usar los nombres de campos que espera el backend
        JSONObject jsonBody = new JSONObject();
        try {
            jsonBody.put("correo", email);      // Cambiado de "email" a "correo"
            jsonBody.put("contraseña", password); // Cambiado de "password" a "contraseña"

            Log.d(TAG, "Enviando petición de login: " + jsonBody.toString());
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
                    Log.d(TAG, "Respuesta recibida: " + response.toString());
                    handleLoginResponse(response, email);
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "Error en login: " + error.toString());

                    if (error.networkResponse != null) {
                        Log.e(TAG, "Response code: " + error.networkResponse.statusCode);
                        try {
                            String errorData = new String(error.networkResponse.data, "UTF-8");
                            Log.e(TAG, "Error data: " + errorData);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    Toast.makeText(LoginActivity.this,
                            "Error de conexión. Verifica tu servidor.",
                            Toast.LENGTH_LONG).show();
                }
        );

        jsonObjectRequest.setTag(TAG);
        VolleyManager.getInstance(this).addToRequestQueue(jsonObjectRequest);
    }

    private void handleLoginResponse(JSONObject response, String email) {
        try {
            boolean success = response.getBoolean("success");
            String mensaje = response.getString("mensaje");

            if (success) {
                // El backend retorna el correo cuando es exitoso
                String userEmail = response.optString("correo", email);

                // Obtener el perfil completo del usuario
                obtenerPerfilUsuario(userEmail);
            } else {
                Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Error al procesar respuesta: " + e.getMessage());
            Toast.makeText(this, "Error al procesar respuesta", Toast.LENGTH_SHORT).show();
        }
    }

    private void obtenerPerfilUsuario(String correo) {
        progressDialog.setMessage("Cargando perfil...");
        progressDialog.show();

        String perfilUrl = "http://10.0.2.2:8080/marvelapp/usuarios/perfil?correo=" + correo;

        JsonObjectRequest perfilRequest = new JsonObjectRequest(
                Request.Method.GET,
                perfilUrl,
                null,
                response -> {
                    progressDialog.dismiss();
                    procesarPerfilUsuario(response);
                },
                error -> {
                    progressDialog.dismiss();
                    Log.e(TAG, "Error al obtener perfil: " + error.toString());
                    // Continuar con datos básicos
                    preferencesManager.saveUserData("0", "Usuario", correo, "");
                    navigateToMain();
                }
        );

        perfilRequest.setTag(TAG);
        VolleyManager.getInstance(this).addToRequestQueue(perfilRequest);
    }

    private void procesarPerfilUsuario(JSONObject response) {
        try {
            boolean success = response.getBoolean("success");

            if (success && response.has("usuario")) {
                JSONObject usuario = response.getJSONObject("usuario");

                String userId = String.valueOf(usuario.getInt("idusuario"));
                String name = usuario.getString("nombre");
                String email = usuario.getString("correo");
                String birthDate = usuario.optString("fechanacimiento", "");

                preferencesManager.saveUserData(userId, name, email, birthDate);

                Toast.makeText(this, "¡Bienvenido " + name + "!",
                        Toast.LENGTH_SHORT).show();
                navigateToMain();
            } else {
                Toast.makeText(this, "Error al cargar perfil", Toast.LENGTH_SHORT).show();
            }
        } catch (JSONException e) {
            e.printStackTrace();
            Log.e(TAG, "Error al procesar perfil: " + e.getMessage());
            Toast.makeText(this, "Error al procesar perfil", Toast.LENGTH_SHORT).show();
        }
    }

    private void navigateToMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onStop() {
        super.onStop();
        VolleyManager.getInstance(this).cancelAll(TAG);
    }
}