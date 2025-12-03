package com.example.rentaloapp;

public class TenantPaymentDetail {

    private long contractId;
    private String ownerName;
    private String ownerPhone;
    private double amount;
    private String propertyAddress;

    public TenantPaymentDetail(long contractId, String ownerName, String ownerPhone, double amount, String propertyAddress) {
        this.contractId = contractId;
        this.ownerName = ownerName;
        this.ownerPhone = ownerPhone;
        this.amount = amount;
        this.propertyAddress = propertyAddress;
    }

    // --- Getters ---
    public long getContractId() { return contractId; }
    public String getOwnerName() { return ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public double getAmount() { return amount; }
    public String getPropertyAddress() { return propertyAddress; }
}