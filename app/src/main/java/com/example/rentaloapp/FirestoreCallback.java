package com.example.rentaloapp;

import java.util.ArrayList;

// Interfaz para notificar a la Activity cuando la búsqueda termina.
public interface FirestoreCallback {
    void onRoomsLoaded(ArrayList<Room> rooms);
    void onFailure(Exception e);
}
