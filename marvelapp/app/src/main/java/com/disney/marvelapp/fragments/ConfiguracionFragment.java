package com.disney.marvelapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.disney.marvelapp.R;
import com.disney.marvelapp.activities.LoginActivity;
import com.disney.marvelapp.utils.SharedPreferencesManager;

public class ConfiguracionFragment extends Fragment {

    private TextView tvUserName, tvUserEmail, tvUserBirthDate;
    private Button btnLogout;
    private SharedPreferencesManager preferencesManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_configuracion, container, false);

        initializeViews(view);
        loadUserData();
        setupListeners();

        return view;
    }

    private void initializeViews(View view) {
        tvUserName = view.findViewById(R.id.tvUserName);
        tvUserEmail = view.findViewById(R.id.tvUserEmail);
        tvUserBirthDate = view.findViewById(R.id.tvUserBirthDate);
        btnLogout = view.findViewById(R.id.btnLogout);

        preferencesManager = new SharedPreferencesManager(getContext());
    }

    private void loadUserData() {
        String name = preferencesManager.getUserName();
        String email = preferencesManager.getUserEmail();
        String birthDate = preferencesManager.getUserBirthDate();

        tvUserName.setText(name);
        tvUserEmail.setText(email);
        tvUserBirthDate.setText(birthDate);
    }

    private void setupListeners() {
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Cerrar Sesión")
                .setMessage("¿Estás seguro de que deseas cerrar sesión?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    logout();
                })
                .setNegativeButton("Cancelar", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void logout() {
        preferencesManager.logout();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }
}