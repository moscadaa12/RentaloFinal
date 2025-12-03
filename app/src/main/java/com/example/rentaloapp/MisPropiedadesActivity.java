package com.example.rentaloapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MisPropiedadesActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private PropertyAdapter adapter;
    private TextView textNoProperties;
    private long currentUserId; // ID del usuario logueado

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mis_propiedades);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_view_properties);
        textNoProperties = findViewById(R.id.text_no_properties);

        // 1. Obtener el ID del usuario
        currentUserId = getIntent().getLongExtra("USER_ID", 1);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadProperties();
    }

    /**
     * Consulta la base de datos para obtener las propiedades del usuario actual y actualiza la lista.
     */
    private void loadProperties() {
        // Aseguramos que la llamada a la DB usa el modelo Property
        ArrayList<Property> properties = dbHelper.getPropertiesByUser(currentUserId);

        if (properties.isEmpty()) {
            textNoProperties.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            textNoProperties.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            // Crear el adaptador y manejar el clic en cada propiedad
            // Usando la interfaz OnPropertyClickListener que definimos en PropertyAdapter
            adapter = new PropertyAdapter(properties, item -> {

                // LÓGICA DE NAVEGACIÓN: Abre PropertyDetailsActivity

                Intent intent = new Intent(MisPropiedadesActivity.this, PropertyDetailsActivity.class);

                // Pasar el ID de la propiedad seleccionada y el nombre al Intent
                intent.putExtra("PROPERTY_ID", item.id);
                intent.putExtra("PROPERTY_NAME", item.name);

                startActivity(intent);

                // Mensaje de confirmación (Toast)
                Toast.makeText(MisPropiedadesActivity.this, "Abriendo detalles de: " + item.name, Toast.LENGTH_SHORT).show();
            });

            recyclerView.setAdapter(adapter);
        }
    }
}