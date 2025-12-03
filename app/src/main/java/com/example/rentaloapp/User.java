package com.example.rentaloapp;

public class User {
    // Es vital que los nombres de variables coincidan con los campos de Firestore
    public String fullName;
    public String email;
    public String phone;
    public String role;
    public String userId;

    // Constructor vacío necesario para Firestore
    public User() {}
}