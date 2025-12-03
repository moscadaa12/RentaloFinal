package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

// Importación necesaria para la barra de navegación inferior
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class PropietarioHome extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView propertyCountText;
    private long currentUserId = -1;

    private View btnReportes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_propietario_home);

        dbHelper = new DatabaseHelper(this);

        // Referencias a vistas
        TextView greetingText = findViewById(R.id.text_greeting);
        propertyCountText = findViewById(R.id.text_property_count);

        View btnAddProperty = findViewById(R.id.btn_add_propiedad);
        View btnMisPropiedades = findViewById(R.id.btn_mis_propiedades);
        View btnVerInquilinos = findViewById(R.id.btn_ver_inquilinos);

        btnReportes = findViewById(R.id.btn_reportes);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_navigation);

        // Configuración de Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_propietario_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Obtener el ID y Nombre del usuario (CRUCIAL)
        Bundle extras = getIntent().getExtras();

        if (extras != null) {
            currentUserId = extras.getLong("USER_ID", -1);
            String userName = extras.getString("USER_NAME");

            if (userName != null && !userName.isEmpty()) {
                greetingText.setText("Hola, " + userName);
            } else {
                greetingText.setText("Hola, Propietario");
            }
        } else {
            greetingText.setText("Hola, Propietario");
            currentUserId = -1;
        }

        // 🚨 LLAMADA TEMPORAL DE PRUEBA: ESTO DEBE ELIMINARSE DESPUÉS DE LA DEPURACIÓN
        insertTestRecords();

        // 2. Cargar el conteo de propiedades al iniciar
        updatePropertyCount();

        // 3. Listeners de navegación de la cuadrícula

        // Botón: Añadir Propiedad
        if (btnAddProperty != null) {
            btnAddProperty.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, AddPropertyActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        // Botón: Mis Propiedades
        if (btnMisPropiedades != null) {
            btnMisPropiedades.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, MisPropiedadesActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
            });
        }

        // Botón: Ver Inquilinos
        if (btnVerInquilinos != null) {
            btnVerInquilinos.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, VerInquilinosActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                Toast.makeText(this, "Abriendo lista de inquilinos.", Toast.LENGTH_SHORT).show();
            });
        }

        // ✅ LÓGICA DE NAVEGACIÓN PARA REPORTES (CUADRÍCULA)
        if (btnReportes != null) {
            btnReportes.setOnClickListener(v -> {
                Intent intent = new Intent(PropietarioHome.this, ReportsActivity.class);
                intent.putExtra("USER_ID", currentUserId); // Crucial para filtrar pagos
                startActivity(intent);
            });
        }


        // 4. Lógica de la Barra de Navegación Inferior (BottomNavigationView)
        bottomNavigationView.setSelectedItemId(R.id.nav_home);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_calendar) {
                Intent intent = new Intent(PropietarioHome.this, CalendarActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_chat) {
                Toast.makeText(this, "Navegando a Chat", Toast.LENGTH_SHORT).show();
                return true;
            }
            // nav_reports (ELIMINADO)
            else if (itemId == R.id.nav_profile) {
                Intent intent = new Intent(PropietarioHome.this, ProfileActivity.class);
                intent.putExtra("USER_ID", currentUserId);
                startActivity(intent);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updatePropertyCount();
    }

    // ----------------------------------------------------------------------------------
    // MÉTODO TEMPORAL PARA INSERTAR DATOS DE PRUEBA
    // ----------------------------------------------------------------------------------
    private void insertTestRecords() {
        // IDs de prueba:
        // Asegúrate de que el Propietario logueado (currentUserId) sea el ID del dueño de esta prueba.
        long TEST_OWNER_ID = 1;
        long TEST_PROPERTY_ID = 1;
        long TEST_ROOM_ID = 1;
        long TEST_TENANT_ID = 2;

        // Asumiendo que el usuario Propietario está logueado con ID 1,
        // insertamos datos vinculados a ese ID.
        if (dbHelper != null && currentUserId == TEST_OWNER_ID) {
            // Este método debe existir en DatabaseHelper.java
            dbHelper.insertFullTestData(TEST_OWNER_ID, TEST_PROPERTY_ID, TEST_ROOM_ID, TEST_TENANT_ID);
        } else if (dbHelper != null && currentUserId != -1) {
            // Si el usuario logueado no es el ID 1, al menos podemos intentar
            // insertar los datos para el usuario que esté logueado (aunque esto puede causar inconsistencias)
            // Para pruebas limpias, siempre logueate con el ID 1.
        }
    }

    /**
     * Consulta la base de datos y actualiza el TextView del contador.
     */
    private void updatePropertyCount() {
        if (dbHelper != null && propertyCountText != null) {
            int count = dbHelper.getPropertyCount(currentUserId);
            propertyCountText.setText(String.valueOf(count));
        }
    }
}