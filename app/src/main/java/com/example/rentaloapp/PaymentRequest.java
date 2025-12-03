package com.example.rentaloapp;

// Nota: Asume que las importaciones necesarias de Java están disponibles
// (ej. java.time.LocalDate si quieres usarlo para el campo dateRequested)

public class PaymentRequest {

    // Campos de la Tabla PAYMENT_REQUESTS
    public long id;
    public long tenantId;
    public long roomId;
    public double amount;
    public String dateRequested;
    public String status;

    // Campos del Inquilino y Habitación (JOIN de la DB)
    public String tenantName;
    public String roomNumber;
    public String tenantPhone; // Útil para contactar

    // Constructor completo
    public PaymentRequest(long id, long tenantId, long roomId, double amount,
                          String dateRequested, String status, String tenantName,
                          String roomNumber, String tenantPhone) {
        this.id = id;
        this.tenantId = tenantId;
        this.roomId = roomId;
        this.amount = amount;
        this.dateRequested = dateRequested;
        this.status = status;
        this.tenantName = tenantName;
        this.roomNumber = roomNumber;
        this.tenantPhone = tenantPhone;
    }
}