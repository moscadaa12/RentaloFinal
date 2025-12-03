package com.example.rentaloapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long currentUserId;

    private EditText editFullName, editPhone;
    private TextView textFullNameHeader, textEmail;
    private Button btnSave, btnChangePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DatabaseHelper(this);

        // 1. Inicializar ID y vistas
        currentUserId = getIntent().getLongExtra("USER_ID", -1); // Recuperamos el ID del PropietarioHome

        editFullName = findViewById(R.id.edit_full_name);
        editPhone = findViewById(R.id.edit_phone_number);
        textFullNameHeader = findViewById(R.id.text_user_full_name_header);
        textEmail = findViewById(R.id.text_user_email);
        btnSave = findViewById(R.id.btn_save_profile_changes);
        btnChangePassword = findViewById(R.id.btn_change_password);

        loadProfileData(); // Cargar los datos al inicio

        // 2. Listeners
        btnSave.setOnClickListener(v -> saveChanges());

        btnChangePassword.setOnClickListener(v -> {
            // Navegar a la actividad de cambio de contraseña
            Intent intent = new Intent(ProfileActivity.this, ChangePasswordActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });
    }

    /**
     * Carga los detalles del perfil del usuario logueado desde la base de datos.
     */
    private void loadProfileData() {
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: ID de usuario no válido.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Cursor cursor = dbHelper.getUserDetailsById(currentUserId);

        if (cursor != null && cursor.moveToFirst()) {
            try {
                // Leer las columnas usando los nombres de las constantes de DatabaseHelper
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(dbHelper.COL_2));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(dbHelper.COL_3));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow(dbHelper.COL_5));
                String role = cursor.getString(cursor.getColumnIndexOrThrow(dbHelper.COL_6));

                // Precargar los campos
                textFullNameHeader.setText(fullName + " (" + role + ")");
                editFullName.setText(fullName);
                textEmail.setText(email);
                editPhone.setText(phone);

            } catch (IllegalArgumentException e) {
                Toast.makeText(this, "Error de datos: Columna no encontrada.", Toast.LENGTH_LONG).show();
            } finally {
                cursor.close();
            }
        } else {
            Toast.makeText(this, "No se encontraron datos para este perfil.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    /**
     * Guarda los cambios de nombre y teléfono en la base de datos.
     */
    private void saveChanges() {
        String newName = editFullName.getText().toString().trim();
        String newPhone = editPhone.getText().toString().trim();

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "El nombre y el teléfono son obligatorios.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean success = dbHelper.updateProfile(currentUserId, newName, newPhone);

        if (success) {
            Toast.makeText(this, "Perfil actualizado con éxito!", Toast.LENGTH_SHORT).show();
            loadProfileData(); // Recargar datos para actualizar el encabezado
        } else {
            Toast.makeText(this, "Error al guardar los cambios.", Toast.LENGTH_SHORT).show();
        }
    }
}