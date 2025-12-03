package com.example.rentaloapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class AddPropertyActivity extends AppCompatActivity
        implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private FusedLocationProviderClient fusedLocationClient;
    private DatabaseHelper dbHelper;
    private EditText etName, etAddress, etDescription;

    private GoogleMap googleMap; // Objeto del mapa
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;
    private long currentUserId = 1; // ID temporal, se actualiza al recibir extras

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Referencias a vistas
        etName = findViewById(R.id.edit_text_property_name);
        etAddress = findViewById(R.id.edit_text_address);
        etDescription = findViewById(R.id.edit_text_description);
        Button btnUseLocation = findViewById(R.id.button_use_current_location);
        Button btnSave = findViewById(R.id.button_save_property);

        // 1. Inicializar el mapa
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_container_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // 2. Obtener el ID del usuario logueado
        if (getIntent().hasExtra("USER_ID")) {
            currentUserId = getIntent().getLongExtra("USER_ID", 1);
        }

        // 3. Listeners
        btnUseLocation.setOnClickListener(v -> checkLocationPermission());
        btnSave.setOnClickListener(v -> attemptSaveProperty());
    }

    // --- MANEJO DEL MAPA ---

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        googleMap = map;

        // Configuración inicial centrada en Cusco, Perú
        LatLng initialLocation = new LatLng(-13.531950, -71.967464);
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialLocation, 14));
        googleMap.getUiSettings().setZoomControlsEnabled(true);

        // Listener para que el usuario pueda seleccionar la ubicación tocando el mapa
        googleMap.setOnMapClickListener(latLng -> {
            googleMap.clear();
            googleMap.addMarker(new MarkerOptions().position(latLng).title("Ubicación de Propiedad"));
            currentLatitude = latLng.latitude;
            currentLongitude = latLng.longitude;
            Toast.makeText(this, "Ubicación seleccionada en el mapa.", Toast.LENGTH_SHORT).show();
            // Aquí puedes añadir lógica para obtener la dirección inversa (Geocoding)
        });
    }


    // --- MANEJO DE UBICACIÓN Y PERMISOS ---

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                currentLatitude = location.getLatitude();
                currentLongitude = location.getLongitude();

                // Actualizar el mapa y la cámara a la ubicación actual
                LatLng currentLocation = new LatLng(currentLatitude, currentLongitude);
                googleMap.clear();
                googleMap.addMarker(new MarkerOptions().position(currentLocation).title("Mi Ubicación Actual"));
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 16));

                Toast.makeText(this, "Ubicación actual obtenida.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "No se pudo obtener la ubicación actual.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado. No se puede usar ubicación actual.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // --- MANEJO DE GUARDADO ---

    private void attemptSaveProperty() {
        String name = etName.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty() || address.isEmpty()) {
            Toast.makeText(this, "Por favor, completa el nombre y la dirección.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentLatitude == 0.0 && currentLongitude == 0.0) {
            Toast.makeText(this, "Por favor, selecciona o usa la ubicación en el mapa.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Guardar en la DB
        boolean isSaved = dbHelper.insertProperty(
                currentUserId,
                name,
                address,
                description,
                currentLatitude,
                currentLongitude
        );

        if (isSaved) {
            Toast.makeText(this, "¡Propiedad guardada con éxito!", Toast.LENGTH_LONG).show();
            // Redirigir a la pantalla de Mis Propiedades
            Intent intent = new Intent(AddPropertyActivity.this, MisPropiedadesActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Error al guardar la propiedad.", Toast.LENGTH_LONG).show();
        }
    }
}