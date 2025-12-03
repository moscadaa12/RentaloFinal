package com.example.rentaloapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import android.content.Intent;

public class PropertyDetailsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private long propertyId = -1;
    private RecyclerView recyclerViewRooms;
    private TextView textNoRooms;
    private RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_details);

        dbHelper = new DatabaseHelper(this);

        TextView headerTitle = findViewById(R.id.text_header_title);
        recyclerViewRooms = findViewById(R.id.recycler_view_rooms);
        textNoRooms = findViewById(R.id.text_no_rooms);
        FloatingActionButton fabAddRoom = findViewById(R.id.fab_add_room);

        // 1. Obtener ID y Nombre de la Propiedad
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            propertyId = extras.getLong("PROPERTY_ID", -1);
            String propertyName = extras.getString("PROPERTY_NAME", "Propiedad Desconocida");
            headerTitle.setText("Habitaciones de: " + propertyName);
        } else {
            // Si no se pasó un ID de propiedad, cierra la actividad.
            Toast.makeText(this, "Error: No se encontró ID de propiedad.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Configuración inicial del RecyclerView
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));

        // 2. Listener para el FAB (Abre el diálogo modal)
        fabAddRoom.setOnClickListener(v -> {
            showAddRoomDialog();
        });

        loadRooms(); // Cargar habitaciones al iniciar
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recargar la lista para mostrar la habitación recién guardada.
        loadRooms();
    }

    public void loadRooms() {
        if (propertyId == -1) {
            return;
        }

        // Consulta a la DB (asumiendo que getRoomsByProperty retorna ArrayList<Room>)
        ArrayList<Room> rooms = dbHelper.getRoomsByProperty(propertyId);

        if (rooms.isEmpty()) {
            textNoRooms.setVisibility(View.VISIBLE);
            recyclerViewRooms.setVisibility(View.GONE);
        } else {
            textNoRooms.setVisibility(View.GONE);
            recyclerViewRooms.setVisibility(View.VISIBLE);

            // Inicializa y establece el RoomAdapter
            roomAdapter = new RoomAdapter(rooms, item -> {
                // ----------------------------------------------------
                // LÓGICA DE NAVEGACIÓN A ASIGNAR INQUILINO
                // ----------------------------------------------------

                // 1. Crear Intent
                Intent intent = new Intent(PropertyDetailsActivity.this, AsignarInquilinoActivity.class);

                // 2. Pasar datos esenciales (ID y Nombre de la habitación)
                intent.putExtra("ROOM_ID", item.id);
                intent.putExtra("ROOM_NAME", item.nameNumber);

                // Opcional: Pasar el ID de la propiedad también si lo necesitas
                intent.putExtra("PROPERTY_ID", propertyId);

                // 3. Iniciar la actividad
                startActivity(intent);

                Toast.makeText(PropertyDetailsActivity.this,
                        "Asignando inquilino a: " + item.nameNumber,
                        Toast.LENGTH_SHORT).show();
            });
            recyclerViewRooms.setAdapter(roomAdapter);
        }
    }

    // Dentro de PropertyDetailsActivity.java

    private void showAddRoomDialog() {
        // Asegúrate de que el propertyId no sea -1 antes de lanzar el diálogo
        if (propertyId != -1) {
            AddRoomDialogFragment dialog = AddRoomDialogFragment.newInstance(propertyId);
            // Usamos getSupportFragmentManager() porque es un DialogFragment
            dialog.show(getSupportFragmentManager(), "AddRoomDialog");
        } else {
            Toast.makeText(this, "Error: Propiedad no seleccionada.", Toast.LENGTH_SHORT).show();
        }
    }
    private void launchContactOwner(long ownerId) {
        // El método ahora devuelve {Nombre, Email, Teléfono}
        String[] ownerData = dbHelper.getOwnerContact(ownerId);

        if (ownerData != null && ownerData.length == 3) { // <-- Ahora esperamos 3 elementos
            Intent intent = new Intent(PropertyDetailsActivity.this, ContactOwnerActivity.class);
            intent.putExtra("OWNER_NAME", ownerData[0]);   // Nombre
            intent.putExtra("OWNER_EMAIL", ownerData[1]);  // ¡NUEVO: Email!
            intent.putExtra("OWNER_PHONE", ownerData[2]);  // Teléfono
            startActivity(intent);
        } else {
            Toast.makeText(this, "No se pudieron obtener los datos de contacto del propietario.", Toast.LENGTH_LONG).show();
        }
    }
}