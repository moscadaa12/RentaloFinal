package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    // Declaración de variables para las vistas
    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private TextView recoverPasswordText;
    private TextView registerText;
    private Button googleButton;
    private Button facebookButton;

    // Declaración del manejador de la base de datos
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Inicializar la Base de Datos
        dbHelper = new DatabaseHelper(this);

        // Configuración de Insets para EdgeToEdge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Inicializar las vistas con sus IDs
        emailEditText = findViewById(R.id.edit_text_email);
        passwordEditText = findViewById(R.id.edit_text_password);
        loginButton = findViewById(R.id.button_login);
        recoverPasswordText = findViewById(R.id.text_recover_password);
        registerText = findViewById(R.id.text_register);
        googleButton = findViewById(R.id.button_google);
        facebookButton = findViewById(R.id.button_facebook);

        // 2. Lógica para el botón de Login (autenticación contra DB)
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        // 3. Navegación a la pantalla de Registro (SignUpActivity)
        registerText.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        // 4. Lógica básica para otros botones
        recoverPasswordText.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Abriendo recuperación de contraseña", Toast.LENGTH_SHORT).show());
        googleButton.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Iniciar con Google", Toast.LENGTH_SHORT).show());
        facebookButton.setOnClickListener(v -> Toast.makeText(MainActivity.this, "Iniciar con Facebook", Toast.LENGTH_SHORT).show());
    }

    /**
     * Intenta el proceso de inicio de sesión validando los campos y autenticando contra la DB.
     */
    private void attemptLogin() {
        // Obtener valores y limpiar espacios
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString();

        // Reiniciar errores
        emailEditText.setError(null);
        passwordEditText.setError(null);

        boolean cancel = false;
        View focusView = null;

        // Validar campos requeridos
        if (password.isEmpty()) {
            passwordEditText.setError("Contraseña requerida.");
            focusView = passwordEditText;
            cancel = true;
        }
        if (email.isEmpty()) {
            emailEditText.setError("Correo electrónico requerido.");
            focusView = emailEditText;
            cancel = true;
        } else if (!isEmailValid(email)) {
            emailEditText.setError("Correo electrónico inválido.");
            focusView = emailEditText;
            cancel = true;
        }

        if (cancel) {
            focusView.requestFocus();
        } else {
            // *** AUTENTICACIÓN CONTRA LA BASE DE DATOS ***
            boolean isValid = dbHelper.checkUser(email, password);

            if (isValid) {

                // 1. OBTENER DATOS CRUCIALES
                // Nota: Asumimos que getUserIdByEmail ya está implementado en DatabaseHelper
                long userId = dbHelper.getUserIdByEmail(email);
                String userName = dbHelper.getFullName(email);
                String userRole = dbHelper.getRole(email);

                Toast.makeText(this, "¡Bienvenido! Sesión iniciada.", Toast.LENGTH_LONG).show();

                // 2. Determinar la Activity de destino
                Class<?> destinationActivity;
                if ("Propietario".equals(userRole)) {
                    destinationActivity = PropietarioHome.class;
                } else if ("Inquilino".equals(userRole)) {
                    destinationActivity = InquilinoHomeActivity.class;
                } else {
                    destinationActivity = MainActivity.class;
                }

                // 3. Redirigir y pasar el ID
                Intent intent = new Intent(MainActivity.this, destinationActivity);

                // PASAR EL ID Y EL NOMBRE DEL USUARIO LOGUEADO
                intent.putExtra("USER_ID", userId);
                if (userName != null) {
                    intent.putExtra("USER_NAME", userName);
                }

                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();

            } else {
                // FALLO DE AUTENTICACIÓN
                Toast.makeText(this, "Credenciales incorrectas. Verifique correo y contraseña.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean isEmailValid(String email) {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private boolean isPasswordValid(String password) {
        return password.length() >= 6;
    }
}