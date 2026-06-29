package com.atm.model;

import java.sql.Timestamp;

/**
 * Model class representing a User / Account Holder in the ATM application.
 * Encapsulates the user's profile and account state.
 */
public class User {
    private int id;
    private String userId;
    private String fullName;
    private String accountNumber;
    private String pin;
    private double balance;
    private Timestamp createdAt;

    // Default Constructor
    public User() {}

    // Parameterized Constructor
    public User(int id, String userId, String fullName, String accountNumber, String pin, double balance, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + "'" +
                ", fullName='" + fullName + "'" +
                ", accountNumber='" + accountNumber + "'" +
                ", balance=\u20B9" + balance +
                "}";
    }
}
