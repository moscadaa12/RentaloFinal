package com.example.rentaloapp;

// Dentro de Room.java

public class Room {
    public long id;
    public long propertyId;
    public String nameNumber;
    public double rentPrice;
    public String status;      // <--- NUEVO
    public long tenantId;      // <--- NUEVO

    public int paymentDay;

    // --- ¡CAMPOS FALTANTES QUE DEBEN SER AÑADIDOS! ---
    // Son necesarios para la búsqueda y el mapa.

    public String address;     // Dirección de la propiedad
    public double latitude;    // Latitud de la propiedad
    public double longitude;   // Longitud de la propiedad


    // 1. Nombre de la Propiedad (Añadir este campo)
    public String propertyName;

    public long ownerId;
}
