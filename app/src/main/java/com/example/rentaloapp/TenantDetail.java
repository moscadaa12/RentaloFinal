// TenantDetail.java
package com.example.rentaloapp;

public class TenantDetail {
    public String fullName;
    public String email;
    public String phoneNumber;
    public String roomNumber;
    public int paymentDay; // El día de pago real (ej. 5, 15)

    public TenantDetail(String fullName, String email, String phoneNumber, String roomNumber, int paymentDay) {
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.roomNumber = roomNumber;
        this.paymentDay = paymentDay;
    }

    // Getters necesarios para el adaptador
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getRoomNumber() { return roomNumber; }
    public int getPaymentDay() { return paymentDay; }
}