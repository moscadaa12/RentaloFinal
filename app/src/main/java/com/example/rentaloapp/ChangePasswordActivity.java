package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ChangePasswordActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long currentUserId;

    private EditText editCurrentPassword, editNewPassword;
    private Button btnConfirmChange;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        dbHelper = new DatabaseHelper(this);

        // 1. Recuperar el ID del usuario
        currentUserId = getIntent().getLongExtra("USER_ID", -1);
        if (currentUserId == -1) {
            Toast.makeText(this, "Error: No se pudo cargar el ID de usuario.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 2. Inicializar vistas
        editCurrentPassword = findViewById(R.id.edit_current_password);
        editNewPassword = findViewById(R.id.edit_new_password);
        btnConfirmChange = findViewById(R.id.btn_confirm_change);

        // 3. Listener del botón
        btnConfirmChange.setOnClickListener(v -> attemptChangePassword());
    }

    /**
     * Intenta cambiar la contraseña, validando los campos y la contraseña actual.
     */
    private void attemptChangePassword() {
        String currentPassword = editCurrentPassword.getText().toString();
        String newPassword = editNewPassword.getText().toString();

        // Limpiar errores
        editCurrentPassword.setError(null);
        editNewPassword.setError(null);

        boolean cancel = false;

        // Validación de campos
        if (currentPassword.isEmpty()) {
            editCurrentPassword.setError("Requerido.");
            cancel = true;
        }

        if (newPassword.isEmpty() || newPassword.length() < 6) {
            editNewPassword.setError("La nueva contraseña debe tener al menos 6 caracteres.");
            cancel = true;
        }

        if (newPassword.equals(currentPassword)) {
            editNewPassword.setError("La nueva contraseña no puede ser igual a la actual.");
            cancel = true;
        }

        if (cancel) {
            return;
        }

        // Llamada a la DB para actualizar la contraseña
        boolean success = dbHelper.updatePassword(currentUserId, currentPassword, newPassword);

        if (success) {
            Toast.makeText(this, "Contraseña actualizada con éxito.", Toast.LENGTH_LONG).show();
            finish(); // Cierra la actividad para volver al perfil
        } else {
            // Este fallo usualmente significa que la contraseña actual fue incorrecta
            Toast.makeText(this, "Error: Contraseña actual incorrecta.", Toast.LENGTH_LONG).show();
            editCurrentPassword.requestFocus();
        }
    }
}