package com.atm.model;

import java.sql.Timestamp;

/**
 * Model class representing a Transaction in the ATM application.
 * Encapsulates the details of deposit, withdrawal, or transfer.
 */
public class Transaction {
    private int id;
    private String userId;
    private String transactionType;
    private double amount;
    private double balanceAfter;
    private String receiverAccount;
    private String remarks;
    private Timestamp transactionTime;

    // Default Constructor
    public Transaction() {}

    // Parameterized Constructor
    public Transaction(int id, String userId, String transactionType, double amount, double balanceAfter, 
                       String receiverAccount, String remarks, Timestamp transactionTime) {
        this.id = id;
        this.userId = userId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.receiverAccount = receiverAccount;
        this.remarks = remarks;
        this.transactionTime = transactionTime;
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

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public void setBalanceAfter(double balanceAfter) {
        this.balanceAfter = balanceAfter;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public void setReceiverAccount(String receiverAccount) {
        this.receiverAccount = receiverAccount;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public Timestamp getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(Timestamp transactionTime) {
        this.transactionTime = transactionTime;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", transactionType='" + transactionType + "'" +
                ", amount=\u20B9" + amount +
                ", balanceAfter=\u20B9" + balanceAfter +
                ", receiverAccount='" + receiverAccount + "'" +
                ", remarks='" + remarks + "'" +
                ", transactionTime=" + transactionTime +
                "}";
    }
}
