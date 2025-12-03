package com.example.rentaloapp;

public class Debtor {
    private String name;
    private double amount;
    private String phoneNumber;
    private String ownerName; // <-- ¡NUEVO CAMPO PARA EL PROPIETARIO!

    // Constructor actualizado
    public Debtor(String name, double amount, String phoneNumber, String ownerName) {
        this.name = name;
        this.amount = amount;
        this.phoneNumber = phoneNumber;
        this.ownerName = ownerName;
    }

    // Getters
    public String getName() { return name; }
    public double getAmount() { return amount; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getOwnerName() { return ownerName; } // <-- Nuevo Getter
}