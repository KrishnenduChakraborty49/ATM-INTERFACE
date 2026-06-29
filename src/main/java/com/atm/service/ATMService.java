package com.atm.service;

import com.atm.dao.UserDAO;
import com.atm.dao.UserDAOImpl;
import com.atm.dao.TransactionDAO;
import com.atm.dao.TransactionDAOImpl;
import com.atm.model.User;
import com.atm.model.Transaction;
import com.atm.util.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service class handling all business operations for the ATM.
 * Implements validation rules and manages database transaction boundaries.
 */
public class ATMService {
    private final UserDAO userDAO;
    private final TransactionDAO transactionDAO;

    public ATMService() {
        this.userDAO = new UserDAOImpl();
        this.transactionDAO = new TransactionDAOImpl();
    }

    /**
     * Authenticates a user with credentials.
     */
    public User authenticate(String userId, String pin) throws SQLException {
        User user = userDAO.getUserByUserId(userId);
        if (user != null && user.getPin().equals(pin)) {
            return user;
        }
        return null;
    }

    /**
     * Refreshes the user state from the database.
     */
    public User refreshUser(String userId) throws SQLException {
        return userDAO.getUserByUserId(userId);
    }

    /**
     * Registers a new user account.
     */
    public User register(String userId, String fullName, String pin, String confirmPin, double initialBalance) 
            throws SQLException, IllegalArgumentException {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full Name cannot be empty.");
        }
        if (pin == null || !pin.matches("\\d{4}")) {
            throw new IllegalArgumentException("PIN must be exactly 4 digits.");
        }
        if (!pin.equals(confirmPin)) {
            throw new IllegalArgumentException("Confirm PIN does not match the PIN.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }

        // Check if User ID already exists
        if (userDAO.getUserByUserId(userId) != null) {
            throw new IllegalArgumentException("User ID '" + userId + "' is already registered.");
        }

        // Generate a unique 6-digit account number
        String accountNumber;
        do {
            accountNumber = String.valueOf((int) (Math.random() * 900000) + 100000);
        } while (userDAO.getUserByAccountNumber(accountNumber) != null);

        User newUser = new User();
        newUser.setUserId(userId);
        newUser.setFullName(fullName);
        newUser.setAccountNumber(accountNumber);
        newUser.setPin(pin);
        newUser.setBalance(initialBalance);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // Save user
                userDAO.createUser(newUser, conn);

                // If initial balance > 0, log it
                if (initialBalance > 0) {
                    Transaction tx = new Transaction();
                    tx.setUserId(userId);
                    tx.setTransactionType("Deposit");
                    tx.setAmount(initialBalance);
                    tx.setBalanceAfter(initialBalance);
                    tx.setRemarks("Initial Deposit on Registration");
                    transactionDAO.saveTransaction(tx, conn);
                }

                conn.commit();
                return newUser;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Processes money withdrawal.
     */
    public double withdraw(User user, double amount) throws SQLException, IllegalArgumentException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (amount % 100 != 0) {
            throw new IllegalArgumentException("Amount must be a multiple of 100.");
        }
        if (user.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        double newBalance = user.getBalance() - amount;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userDAO.updateBalance(user.getUserId(), newBalance, conn);

                Transaction tx = new Transaction();
                tx.setUserId(user.getUserId());
                tx.setTransactionType("Withdraw");
                tx.setAmount(amount);
                tx.setBalanceAfter(newBalance);
                tx.setRemarks("Withdrawal of \u20B9" + amount);
                transactionDAO.saveTransaction(tx, conn);

                conn.commit();
                user.setBalance(newBalance);
                return newBalance;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Processes money deposit.
     */
    public double deposit(User user, double amount) throws SQLException, IllegalArgumentException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        double newBalance = user.getBalance() + amount;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userDAO.updateBalance(user.getUserId(), newBalance, conn);

                Transaction tx = new Transaction();
                tx.setUserId(user.getUserId());
                tx.setTransactionType("Deposit");
                tx.setAmount(amount);
                tx.setBalanceAfter(newBalance);
                tx.setRemarks("Deposit of \u20B9" + amount);
                transactionDAO.saveTransaction(tx, conn);

                conn.commit();
                user.setBalance(newBalance);
                return newBalance;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Processes fund transfer between accounts.
     */
    public void transfer(User sender, String receiverAccountNumber, double amount) throws SQLException, IllegalArgumentException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        if (sender.getAccountNumber().equals(receiverAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to your own account.");
        }
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        User receiver = userDAO.getUserByAccountNumber(receiverAccountNumber);
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver account number does not exist.");
        }

        double newSenderBalance = sender.getBalance() - amount;
        double newReceiverBalance = receiver.getBalance() + amount;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                userDAO.updateBalance(sender.getUserId(), newSenderBalance, conn);
                userDAO.updateBalance(receiver.getUserId(), newReceiverBalance, conn);

                Transaction senderTx = new Transaction();
                senderTx.setUserId(sender.getUserId());
                senderTx.setTransactionType("Transfer Sent");
                senderTx.setAmount(amount);
                senderTx.setBalanceAfter(newSenderBalance);
                senderTx.setReceiverAccount(receiverAccountNumber);
                senderTx.setRemarks("Transferred \u20B9" + amount + " to A/C " + receiverAccountNumber);
                transactionDAO.saveTransaction(senderTx, conn);

                Transaction receiverTx = new Transaction();
                receiverTx.setUserId(receiver.getUserId());
                receiverTx.setTransactionType("Transfer Received");
                receiverTx.setAmount(amount);
                receiverTx.setBalanceAfter(newReceiverBalance);
                receiverTx.setReceiverAccount(sender.getAccountNumber());
                receiverTx.setRemarks("Received \u20B9" + amount + " from A/C " + sender.getAccountNumber());
                transactionDAO.saveTransaction(receiverTx, conn);

                conn.commit();
                sender.setBalance(newSenderBalance);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Changes security PIN.
     */
    public void changePin(User user, String currentPin, String newPin, String confirmNewPin) throws SQLException, IllegalArgumentException {
        if (!user.getPin().equals(currentPin)) {
            throw new IllegalArgumentException("Current PIN is incorrect.");
        }
        if (newPin == null || !newPin.matches("\\d{4}")) {
            throw new IllegalArgumentException("New PIN must be exactly 4 digits.");
        }
        if (!newPin.equals(confirmNewPin)) {
            throw new IllegalArgumentException("Confirm PIN does not match the new PIN.");
        }

        userDAO.updatePin(user.getUserId(), newPin);
        user.setPin(newPin);
    }

    /**
     * Retrieves all transactions for user.
     */
    public List<Transaction> getTransactionHistory(String userId) throws SQLException {
        return transactionDAO.getTransactionsByUserId(userId);
    }
}
