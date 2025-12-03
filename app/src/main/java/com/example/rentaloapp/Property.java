package com.example.rentaloapp; // Tu paquete principal

// Esta es la clase modelo (POJO) que representa una fila de la tabla 'properties'.
public class Property {
    public long id;
    public String name;
    public String address;
    public String description;
    public double latitude;
    public double longitude;

    public String userId;
    public Property() { }

    // Opcional: Puedes añadir un constructor, pero los campos públicos son suficientes por ahora.
}

