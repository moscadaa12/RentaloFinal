package com.example.rentaloapp;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.TextView;
import android.view.View;

import java.util.ArrayList;

public class VerInquilinosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TenantAdapter adapter;
    private DatabaseHelper dbHelper;
    private TextView textNoTenants;
    private ArrayList<TenantDetail> tenantList;
    private long ownerId; // Declaración de la variable para el ID del Propietario

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver_inquilinos);

        // 1. Obtener el ID del Propietario Logueado (Pasado desde PropietarioHome)
        // CRUCIAL: El ID pasado por Intent reemplaza el valor por defecto
        ownerId = getIntent().getLongExtra("USER_ID", -1);

        // 2. Inicialización de Helper y Vistas
        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_view_tenants);
        textNoTenants = findViewById(R.id.text_no_tenants);

        // Configuración de la barra de título
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Lista de Inquilinos");
        }

        // Configuración inicial del RecyclerView
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            loadTenants();
        } else {
            Toast.makeText(this, "ERROR: El RecyclerView no fue encontrado.", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Consulta la base de datos para obtener SOLO los inquilinos asignados a las propiedades de este dueño.
     */
    private void loadTenants() {
        // Verificar si el ID del dueño es válido antes de consultar la DB
        if (ownerId == -1) {
            Toast.makeText(this, "Error: Propietario no identificado (ID = -1).", Toast.LENGTH_LONG).show();
            // Aseguramos que se muestre el mensaje de error o la lista vacía
            if (textNoTenants != null) textNoTenants.setVisibility(View.VISIBLE);
            return;
        }

        // --- CAMBIO CLAVE: Usar el método que filtra por ID del dueño ---
        tenantList = dbHelper.getOccupiedTenantsByOwner(ownerId);

        if (tenantList == null || tenantList.isEmpty()) {
            Toast.makeText(this, "Aún no hay inquilinos asignados a ninguna habitación.", Toast.LENGTH_LONG).show();

            // Mostrar mensaje de lista vacía
            if (textNoTenants != null) textNoTenants.setVisibility(View.VISIBLE);
            if (recyclerView != null) recyclerView.setVisibility(View.GONE);

        } else {
            // Ocultar mensaje de no hay datos
            if (textNoTenants != null) textNoTenants.setVisibility(View.GONE);
            if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);

            // Crear el adaptador y enlazarlo
            adapter = new TenantAdapter(this, tenantList);

            if (recyclerView != null) {
                recyclerView.setAdapter(adapter);
            }
        }
    }
}