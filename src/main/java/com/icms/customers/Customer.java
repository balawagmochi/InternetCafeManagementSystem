package com.icms.customers;

public class Customer {

    private int customerId;
    private String fullName;
    private String contactNumber;
    private String email;

    public Customer(int customerId, String fullName,
                    String contactNumber, String email) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.email = email;
    }

    public Customer(String fullName, String contactNumber, String email) {
        this(0, fullName, contactNumber, email);
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}