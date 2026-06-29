package com.atm.ui;

import com.atm.model.User;
import com.atm.model.Transaction;
import com.atm.service.ATMService;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Scanner;

/**
 * Command Line Interface for the ATM application.
 * Manages presentation logic, gathers user input securely, and prints formatted output.
 */
public class ATMConsole {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";

    private final ATMService service;
    private final Scanner scanner;
    private User currentUser;

    public ATMConsole() {
        this.service = new ATMService();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Entry point to launch the UI loop.
     */
    public void start() {
        printHeader("WELCOME TO THE ATM INTERFACE");
        
        while (true) {
            if (currentUser == null) {
                System.out.println(BLUE + "\n====== STARTUP MENU ======" + RESET);
                System.out.println("1. Login to Existing Account");
                System.out.println("2. Register New Account");
                System.out.println("3. Exit Application");
                System.out.println(BLUE + "==========================" + RESET);
                
                int choice = readInt("Select an option (1-3): ");
                
                switch (choice) {
                    case 1 -> {
                        if (!runLoginLoop()) {
                            printError("Maximum login attempts exceeded.");
                        }
                    }
                    case 2 -> registerNewAccount();
                    case 3 -> {
                        quit();
                        return;
                    }
                    default -> printError("Invalid choice! Please select 1, 2, or 3.");
                }
            } else {
                runMainMenuLoop();
                if (currentUser == null) {
                    System.out.println(CYAN + "\nReturned to startup menu.\n" + RESET);
                }
            }
        }
    }

    /**
     * Registration flow to create a new custom account.
     */
    private void registerNewAccount() {
        printHeader("REGISTER NEW ACCOUNT");
        String fullName = readString("Enter Full Name: ");
        if (fullName.isEmpty()) {
            printError("Full name cannot be empty.");
            return;
        }

        String userId = readString("Enter Desired User ID: ");
        if (userId.isEmpty()) {
            printError("User ID cannot be empty.");
            return;
        }

        String pin = readString("Enter 4-Digit PIN: ");
        String confirmPin = readString("Confirm PIN: ");
        double initialDeposit = readDouble("Enter Initial Deposit (\u20B90 to skip): ");
        if (initialDeposit < 0) {
            printError("Initial deposit cannot be negative.");
            return;
        }

        try {
            User newUser = service.register(userId, fullName, pin, confirmPin, initialDeposit);
            printSuccess("Account Registration Successful!");
            System.out.println(CYAN + "--------------------------------------" + RESET);
            System.out.printf(CYAN + "%-24s : " + RESET + "%s\n", "Generated Account Number", newUser.getAccountNumber());
            System.out.printf(CYAN + "%-24s : " + RESET + "%s\n", "Registered User ID", newUser.getUserId());
            System.out.printf(CYAN + "%-24s : " + RESET + "%s\n", "Account Holder Name", newUser.getFullName());
            System.out.printf(CYAN + "%-24s : " + RESET + "\u20B9%,.2f\n", "Opening Balance", newUser.getBalance());
            System.out.println(CYAN + "--------------------------------------" + RESET);
            System.out.println(YELLOW + "Please note down your User ID and PIN to log in." + RESET);
        } catch (IllegalArgumentException e) {
            printError("Registration Validation Failed: " + e.getMessage());
        } catch (SQLException e) {
            printError("Database registration transaction failed: " + e.getMessage());
        }
    }

    /**
     * Handles the user authentication process.
     */
    private boolean runLoginLoop() {
        int attempts = 0;
        final int MAX_ATTEMPTS = 3;

        while (attempts < MAX_ATTEMPTS) {
            System.out.println(BLUE + "\n--- AUTHENTICATION ---" + RESET);
            String userId = readString("Enter User ID: ");
            String pin = readString("Enter PIN: ");

            if (userId.isEmpty() || pin.isEmpty()) {
                printError("User ID and PIN cannot be empty.");
                attempts++;
                printRemainingAttempts(MAX_ATTEMPTS - attempts);
                continue;
            }

            try {
                User user = service.authenticate(userId, pin);
                if (user != null) {
                    currentUser = user;
                    printSuccess("Login Successful! Welcome, " + currentUser.getFullName() + ".");
                    return true;
                } else {
                    printError("Invalid User ID or PIN.");
                    attempts++;
                    printRemainingAttempts(MAX_ATTEMPTS - attempts);
                }
            } catch (SQLException e) {
                printError("Database error during authentication: " + e.getMessage());
                attempts++;
                printRemainingAttempts(MAX_ATTEMPTS - attempts);
            }
        }
        return false;
    }

    /**
     * Repeats the main ATM menu choices until the user logs out or exits.
     */
    private void runMainMenuLoop() {
        boolean exitMenu = false;
        while (!exitMenu && currentUser != null) {
            try {
                currentUser = service.refreshUser(currentUser.getUserId());
            } catch (SQLException e) {
                printWarning("Could not refresh account details: " + e.getMessage());
            }

            System.out.println(BLUE + "\n========== ATM ==========" + RESET);
            System.out.println("1. Balance Enquiry");
            System.out.println("2. Transaction History");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Deposit Money");
            System.out.println("5. Transfer Money");
            System.out.println("6. Change PIN");
            System.out.println("7. Logout");
            System.out.println("8. Quit");
            System.out.println(BLUE + "=========================" + RESET);
            
            int choice = readInt("Select an option (1-8): ");
            
            switch (choice) {
                case 1 -> balanceEnquiry();
                case 2 -> transactionHistory();
                case 3 -> withdrawMoney();
                case 4 -> depositMoney();
                case 5 -> transferMoney();
                case 6 -> changePin();
                case 7 -> {
                    logout();
                    exitMenu = true;
                }
                case 8 -> {
                    quit();
                    exitMenu = true;
                }
                default -> printError("Invalid choice! Please select an option between 1 and 8.");
            }
        }
    }

    private void balanceEnquiry() {
        printHeader("BALANCE ENQUIRY");
        System.out.printf(CYAN + "%-24s : " + RESET + "%s\n", "Account Number", currentUser.getAccountNumber());
        System.out.printf(CYAN + "%-24s : " + RESET + "%s\n", "Account Holder Name", currentUser.getFullName());
        System.out.printf(CYAN + "%-24s : " + RESET + "\u20B9%,.2f\n", "Current Balance", currentUser.getBalance());
        System.out.println(BLUE + "--------------------------------------" + RESET);
    }

    private void transactionHistory() {
        printHeader("TRANSACTION HISTORY");
        try {
            List<Transaction> list = service.getTransactionHistory(currentUser.getUserId());
            if (list.isEmpty()) {
                System.out.println(YELLOW + "No transactions found." + RESET);
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            System.out.println(BLUE + "+------+---------------------+--------------------+------------+-----------------+---------------------------------+" + RESET);
            System.out.printf(BLUE + "| %-4s | %-19s | %-18s | %-10s | %-15s | %-31s |\n" + RESET,
                    "ID", "Date & Time", "Type", "Amount", "Balance After", "Remarks");
            System.out.println(BLUE + "+------+---------------------+--------------------+------------+-----------------+---------------------------------+" + RESET);

            for (Transaction tx : list) {
                String formattedDate = sdf.format(tx.getTransactionTime());
                String amountStr = String.format("\u20B9%,.2f", tx.getAmount());
                String balanceStr = String.format("\u20B9%,.2f", tx.getBalanceAfter());
                System.out.printf("| %-4d | %-19s | %-18s | %-10s | %-15s | %-31s |\n",
                        tx.getId(),
                        formattedDate,
                        tx.getTransactionType(),
                        amountStr,
                        balanceStr,
                        tx.getRemarks()
                );
            }
            System.out.println(BLUE + "+------+---------------------+--------------------+------------+-----------------+---------------------------------+" + RESET);
        } catch (SQLException e) {
            printError("Failed to load transaction history: " + e.getMessage());
        }
    }

    private void withdrawMoney() {
        printHeader("WITHDRAW MONEY");
        double amount = readDouble("Enter withdrawal amount (multiples of 100): ");
        if (amount <= 0) {
            printError("Withdrawal amount must be greater than zero.");
            return;
        }

        try {
            double newBalance = service.withdraw(currentUser, amount);
            printSuccess("Withdrawal Successful");
            System.out.printf(CYAN + "Current Balance: " + RESET + "\u20B9%,.2f\n", newBalance);
        } catch (IllegalArgumentException e) {
            printError("Validation Error: " + e.getMessage());
        } catch (SQLException e) {
            printError("Database transaction failed: " + e.getMessage());
        }
    }

    private void depositMoney() {
        printHeader("DEPOSIT MONEY");
        double amount = readDouble("Enter deposit amount: ");
        if (amount <= 0) {
            printError("Deposit amount must be greater than zero.");
            return;
        }

        try {
            double newBalance = service.deposit(currentUser, amount);
            printSuccess("Deposit Successful");
            System.out.printf(CYAN + "Current Balance: " + RESET + "\u20B9%,.2f\n", newBalance);
        } catch (IllegalArgumentException e) {
            printError("Validation Error: " + e.getMessage());
        } catch (SQLException e) {
            printError("Database transaction failed: " + e.getMessage());
        }
    }

    private void transferMoney() {
        printHeader("TRANSFER MONEY");
        String receiverAcc = readString("Enter Receiver Account Number: ");
        if (receiverAcc.isEmpty()) {
            printError("Receiver account number cannot be empty.");
            return;
        }

        double amount = readDouble("Enter transfer amount: ");
        if (amount <= 0) {
            printError("Transfer amount must be greater than zero.");
            return;
        }

        try {
            service.transfer(currentUser, receiverAcc, amount);
            printSuccess("Transfer Successful");
        } catch (IllegalArgumentException e) {
            printError("Validation Error: " + e.getMessage());
        } catch (SQLException e) {
            printError("Database transfer transaction failed. All changes rolled back. Error: " + e.getMessage());
        }
    }

    private void changePin() {
        printHeader("CHANGE PIN");
        String currentPin = readString("Enter Current PIN: ");
        String newPin = readString("Enter New PIN: ");
        String confirmNewPin = readString("Confirm New PIN: ");

        try {
            service.changePin(currentUser, currentPin, newPin, confirmNewPin);
            printSuccess("PIN Updated Successfully!");
        } catch (IllegalArgumentException e) {
            printError("Validation Error: " + e.getMessage());
        } catch (SQLException e) {
            printError("Database update failed: " + e.getMessage());
        }
    }

    private void logout() {
        currentUser = null;
        printSuccess("Logged out successfully.");
    }

    private void quit() {
        currentUser = null;
        System.out.println(GREEN + "\n==============================================");
        System.out.println("Thank you for using ATM Interface.");
        System.out.println("==============================================\n" + RESET);
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                printError("Input cannot be empty. Please enter a valid number.");
                continue;
            }
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                printError("Invalid input! Please enter a valid numeric amount.");
            }
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                printError("Input cannot be empty. Please enter a menu number.");
                continue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Invalid input! Please enter a valid menu number.");
            }
        }
    }

    private void printHeader(String title) {
        System.out.println(PURPLE + "\n--- " + title + " ---" + RESET);
    }

    private void printSuccess(String message) {
        System.out.println(GREEN + "[SUCCESS] " + message + RESET);
    }

    private void printError(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }

    private void printWarning(String message) {
        System.out.println(YELLOW + "[WARNING] " + message + RESET);
    }

    private void printRemainingAttempts(int remaining) {
        if (remaining > 0) {
            System.out.println(YELLOW + "Remaining login attempts: " + remaining + RESET + "\n");
        }
    }
}
