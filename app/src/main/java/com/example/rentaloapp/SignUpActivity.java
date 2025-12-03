package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// --- Importaciones para el Guardado de Credenciales (Smart Lock) ---
import com.google.android.gms.auth.api.credentials.Credential;
import com.google.android.gms.auth.api.credentials.Credentials;
import com.google.android.gms.auth.api.credentials.CredentialsClient;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
// ------------------------------------------------------------------

public class SignUpActivity extends AppCompatActivity {

    private static final String TAG = "SignUpActivity";

    DatabaseHelper dbHelper;
    private EditText fullname, email, password, phone;
    private Spinner roleSpinner;
    private Button createAccountButton;
    private TextView signInText;

    private CredentialsClient mCredentialsClient; // Cliente para guardar credenciales

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        dbHelper = new DatabaseHelper(this);
        mCredentialsClient = Credentials.getClient(this); // Inicializar el cliente de credenciales

        // 1. Enlazar vistas del XML
        fullname = findViewById(R.id.edit_text_full_name);
        email = findViewById(R.id.edit_text_email);
        password = findViewById(R.id.edit_text_password);
        phone = findViewById(R.id.edit_text_phone);
        roleSpinner = findViewById(R.id.spinner_role);
        createAccountButton = findViewById(R.id.button_create_account);
        signInText = findViewById(R.id.text_sign_in);

        // 2. Manejar el clic del botón de registro
        createAccountButton.setOnClickListener(v -> attemptRegistration());

        // 3. Navegación a Login
        signInText.setOnClickListener(v -> {
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void attemptRegistration() {
        // Reiniciar errores
        fullname.setError(null);
        email.setError(null);
        password.setError(null);

        // Obtener valores
        String sFullname = fullname.getText().toString().trim();
        String sEmail = email.getText().toString().trim();
        String sPassword = password.getText().toString();
        String sPhone = phone.getText().toString().trim();
        String sUserRole = roleSpinner.getSelectedItem().toString();

        boolean cancel = false;
        View focusView = null;

        // 1. Validaciones
        if (sPassword.isEmpty() || sPassword.length() < 6) {
            password.setError("Contraseña requiere al menos 6 caracteres.");
            focusView = password;
            cancel = true;
        }
        if (sEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(sEmail).matches()) {
            email.setError("Correo electrónico inválido.");
            focusView = email;
            cancel = true;
        }
        if (sFullname.isEmpty()) {
            fullname.setError("Nombre requerido.");
            focusView = fullname;
            cancel = true;
        }
        // Validar que se haya seleccionado un rol válido (no el texto de guía)
        if (sUserRole.equals("Selecciona tu rol")) {
            Toast.makeText(this, "Por favor, selecciona tu rol.", Toast.LENGTH_SHORT).show();
            focusView = roleSpinner;
            cancel = true;
        }

        if (cancel) {
            if (focusView != null) focusView.requestFocus();
        } else {
            // 2. Insertar en SQLite
            boolean isInserted = dbHelper.insertUser(sFullname, sEmail, sPassword, sPhone, sUserRole);

            if (isInserted) {
                // Registro Exitoso: Llamar a la función para guardar credenciales
                saveCredentials(sEmail, sPassword);

                Toast.makeText(this, "¡Registro Exitoso!", Toast.LENGTH_LONG).show();

                // Redirigir a Login
                Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Error: El correo ya está registrado.", Toast.LENGTH_LONG).show();
            }
        }
    }

    /**
     * Muestra la ventana de diálogo para guardar las credenciales en Google Smart Lock/Autofill.
     */
    private void saveCredentials(String email, String password) {
        if (mCredentialsClient == null) {
            Log.e(TAG, "mCredentialsClient no inicializado. No se intentará guardar.");
            return;
        }

        // 1. Crear el objeto Credential con el correo (ID) y la contraseña
        Credential credential = new Credential.Builder(email)
                .setPassword(password)
                .setName(email)
                .build();

        // 2. Solicitar al gestor de credenciales que guarde la credencial
        mCredentialsClient.save(credential).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    // La solicitud fue aceptada por Google Play Services.
                    // El diálogo DEBERÍA aparecer al usuario.
                    Log.d(TAG, "SUCCESS: Solicitud de guardado enviada a Google.");
                } else {
                    // Falla al comunicarse con el servicio o el usuario ya canceló antes.
                    Log.e(TAG, "ERROR: Fallo al intentar guardar credenciales: " + task.getException());
                }
            }
        });
    }
}