package com.example.rentaloapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.EdgeToEdge;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.Toolbar;
import android.widget.Button;
import android.view.View;

import java.util.ArrayList;
import java.util.Locale;

// Importar la interfaz del adaptador para poder inicializarlo
import com.example.rentaloapp.SearchRoomAdapter.OnRoomClickListener;

public class SearchActivity extends AppCompatActivity {

    private EditText searchInput;
    private RecyclerView searchResultsRecyclerView;
    private Button searchButton;
    private TextView noResultsTextView;
    private Button contactOwnerSearchScreenButton;

    private DatabaseHelper dbHelper;
    private SearchRoomAdapter adapter;
    private long currentUserId;

    // Variables para almacenar la información del propietario de la PRIMERA propiedad encontrada
    private long firstPropertyOwnerId = -1;
    private String firstPropertyOwnerName = null;
    private String firstPropertyOwnerEmail = null;
    private String firstPropertyOwnerPhone = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);

        // 1. Inicialización y Enlace de Vistas
        dbHelper = new DatabaseHelper(this);
        currentUserId = getIntent().getLongExtra("USER_ID", -1);

        searchInput = findViewById(R.id.edit_text_search_input);
        searchResultsRecyclerView = findViewById(R.id.recycler_view_search_results);
        searchButton = findViewById(R.id.btn_search_submit);
        noResultsTextView = findViewById(R.id.text_no_results);
        contactOwnerSearchScreenButton = findViewById(R.id.btn_contact_owner_search_screen);

        Toolbar toolbar = findViewById(R.id.toolbar_search);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Configurar RecyclerView y Adaptador
        // SOLUCIÓN: Usamos una clase anónima para implementar AMBOS métodos de OnRoomClickListener.
        adapter = new SearchRoomAdapter(this, new ArrayList<Room>(), new OnRoomClickListener() {
            @Override
            public void onRoomClick(Room room) {
                // 1. Lógica para el clic en la TARJETA COMPLETA (Mapa)
                viewPropertyLocation(room.latitude, room.longitude, room.address);
            }

            @Override
            public void onContactClick(long ownerId) {
                // 2. Lógica para el clic en el BOTÓN DE CONTACTO de la tarjeta
                String[] ownerData = dbHelper.getOwnerContact(ownerId);

                if (ownerData != null && ownerData.length == 3) {
                    launchContactOwner(ownerData[0], ownerData[1], ownerData[2]);
                } else {
                    Toast.makeText(SearchActivity.this, "Datos de contacto no encontrados para esta propiedad.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchResultsRecyclerView.setAdapter(adapter);

        // 3. Lógica de búsqueda (Enter y Botón)
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                performSearch(searchInput.getText().toString());
                return true;
            }
            return false;
        });

        searchButton.setOnClickListener(v -> {
            performSearch(searchInput.getText().toString());
        });

        // 4. Listener para el botón "Contactar Propietario" (General de la pantalla)
        contactOwnerSearchScreenButton.setOnClickListener(v -> {
            if (firstPropertyOwnerId != -1) {
                // Llama al método de contacto con los datos pre-cargados
                launchContactOwner(firstPropertyOwnerName, firstPropertyOwnerEmail, firstPropertyOwnerPhone);
            } else {
                Toast.makeText(this, "Información de propietario no disponible.", Toast.LENGTH_SHORT).show();
            }
        });


        // 5. Cargar todos los cuartos disponibles al iniciar la actividad
        loadInitialRooms();
    }

    // ----------------------------------------------------------------------------------
    // MÉTODOS DE LA ACTIVIDAD
    // ----------------------------------------------------------------------------------


    private void loadInitialRooms() {
        performSearch("");
    }

    /**
     * Realiza la búsqueda en la base de datos y actualiza el RecyclerView.
     */
    private void performSearch(String query) {
        if (dbHelper == null) return;

        // Limpiar información previa del propietario antes de la nueva búsqueda
        firstPropertyOwnerId = -1;
        contactOwnerSearchScreenButton.setVisibility(View.GONE);

        ArrayList<Room> searchResults = dbHelper.getSearchRooms(query);

        if (searchResults.isEmpty()) {
            // No hay resultados: Ocultar lista y botón de contacto
            noResultsTextView.setVisibility(View.VISIBLE);
            searchResultsRecyclerView.setVisibility(View.GONE);
            contactOwnerSearchScreenButton.setVisibility(View.GONE);

            if (!query.isEmpty()) {
                Toast.makeText(this, "No se encontraron cuartos disponibles para esa búsqueda.", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Hay resultados: Mostrar lista
            noResultsTextView.setVisibility(View.GONE);
            searchResultsRecyclerView.setVisibility(View.VISIBLE);

            // ------------------------------------------------------------------------
            // LÓGICA DE CONTACTO DEL ENCABEZADO: Obtener el propietario de la PRIMERA propiedad
            // ------------------------------------------------------------------------
            Room firstRoom = searchResults.get(0);

            // Validación crucial: Asegurar que el propertyId es válido
            if (firstRoom.propertyId > 0) {
                // 1. Obtener el ID del Propietario
                long ownerId = dbHelper.getOwnerIdByPropertyId(firstRoom.propertyId);

                if (ownerId != -1) {
                    // 2. Obtener los detalles de contacto {Nombre, Email, Teléfono}
                    String[] ownerData = dbHelper.getOwnerContact(ownerId);

                    if (ownerData != null && ownerData.length == 3) {
                        // Almacenar datos en variables de instancia
                        firstPropertyOwnerId = ownerId;
                        firstPropertyOwnerName = ownerData[0];
                        firstPropertyOwnerEmail = ownerData[1];
                        firstPropertyOwnerPhone = ownerData[2];

                        // 3. ¡Hacer visible el botón del encabezado!
                        contactOwnerSearchScreenButton.setVisibility(View.VISIBLE);
                    }
                }
            }
        }

        adapter.updateRooms(searchResults);
    }

    /**
     * Lanza Google Maps con la ubicación de la propiedad.
     */
    private void viewPropertyLocation(double latitude, double longitude, String address) {
        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(this, "Ubicación no disponible para esta propiedad.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uri = String.format(Locale.getDefault(), "geo:%f,%f?z=16&q=%s", latitude, longitude, Uri.encode(address));

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
        mapIntent.setPackage("com.google.android.apps.maps");

        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("http://maps.google.com/maps?q=" + latitude + "," + longitude));
            startActivity(webIntent);
        }
    }

    /**
     * Lanza ContactOwnerActivity con los datos del propietario.
     */
    private void launchContactOwner(String name, String email, String phone) {
        Intent intent = new Intent(SearchActivity.this, ContactOwnerActivity.class);
        intent.putExtra("OWNER_NAME", name);
        intent.putExtra("OWNER_EMAIL", email);
        intent.putExtra("OWNER_PHONE", phone);
        startActivity(intent);
    }
}