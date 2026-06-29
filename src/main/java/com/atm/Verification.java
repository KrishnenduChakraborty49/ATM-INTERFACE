package com.atm;

import com.atm.model.User;
import com.atm.model.Transaction;
import com.atm.service.ATMService;
import com.atm.util.DBConnection;

import java.sql.SQLException;
import java.util.List;

/**
 * Programmatic verification test for the ATM Interface application.
 * Executes scenarios programmatically to ensure JDBC, transaction commit/rollback,
 * and database updates work flawlessly.
 */
public class Verification {
    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String BLUE = "\u001B[34m";

    public static void main(String[] args) {
        System.out.println(BLUE + "=== ATM INTERFACE PROGRAMMATIC VERIFICATION ===" + RESET);
        
        // 1. Initialize DB
        DBConnection.initializeDatabase();
        
        ATMService service = new ATMService();
        
        try {
            // Reset users' states for verification run
            System.out.println("Preparing test data...");
            try (var conn = DBConnection.getConnection();
                 var stmt = conn.createStatement()) {
                stmt.execute("UPDATE users SET balance = 10000.00, pin = '1234' WHERE user_id = 'user101'");
                stmt.execute("UPDATE users SET balance = 25000.00, pin = '5678' WHERE user_id = 'user102'");
                stmt.execute("UPDATE users SET balance = 5000.00, pin = '9012' WHERE user_id = 'user103'");
                stmt.execute("DELETE FROM users WHERE user_id = 'user999'");
                stmt.execute("DELETE FROM transactions WHERE user_id IN ('user101', 'user102', 'user103', 'user999')");
            }
            
            // Scenario 1: Authentication Verification
            System.out.println("\nScenario 1: Authentication");
            User authUser = service.authenticate("user101", "1234");
            if (authUser != null && authUser.getFullName().equals("John Doe")) {
                printSuccess("Authentication successful for user101!");
            } else {
                printFail("Authentication failed for user101.");
            }
            
            User badAuth = service.authenticate("user101", "9999");
            if (badAuth == null) {
                printSuccess("Invalid PIN correctly rejected!");
            } else {
                printFail("Invalid PIN was accepted.");
            }

            // Scenario 2: Deposit Verification
            System.out.println("\nScenario 2: Deposit Money");
            User user101 = service.refreshUser("user101");
            double newBal = service.deposit(user101, 1500.00);
            
            User refreshedUser101 = service.refreshUser("user101");
            if (newBal == 11500.00 && refreshedUser101.getBalance() == 11500.00) {
                printSuccess("Deposit of ₹1,500.00 succeeded. New Balance: " + refreshedUser101.getBalance());
            } else {
                printFail("Deposit failed. Balance expected 11500.00 but got " + refreshedUser101.getBalance());
            }

            // Scenario 3: Withdraw Money
            System.out.println("\nScenario 3: Withdraw Money");
            double postWithdrawBal = service.withdraw(refreshedUser101, 800.00);
            User user101PostWithdraw = service.refreshUser("user101");
            if (postWithdrawBal == 10700.00 && user101PostWithdraw.getBalance() == 10700.00) {
                printSuccess("Withdrawal of ₹800.00 succeeded. New Balance: " + user101PostWithdraw.getBalance());
            } else {
                printFail("Withdrawal failed. Balance expected 10700.00 but got " + user101PostWithdraw.getBalance());
            }

            // Scenario 3b: Withdraw invalid rules (not multiple of 100)
            try {
                service.withdraw(user101PostWithdraw, 250.00);
                printFail("Withdrawal of non-multiple of 100 allowed!");
            } catch (IllegalArgumentException e) {
                printSuccess("Withdrawal of ₹250.00 correctly rejected: " + e.getMessage());
            }

            // Scenario 4: Transfer Money (Valid)
            System.out.println("\nScenario 4: Transfer Money (Valid)");
            User user102Initial = service.refreshUser("user102");
            double user101PreTransferBal = user101PostWithdraw.getBalance();
            double user102PreTransferBal = user102Initial.getBalance();
            
            service.transfer(user101PostWithdraw, "100102", 3000.00);
            
            User user101PostTransfer = service.refreshUser("user101");
            User user102PostTransfer = service.refreshUser("user102");
            
            if (user101PostTransfer.getBalance() == (user101PreTransferBal - 3000.00) &&
                user102PostTransfer.getBalance() == (user102PreTransferBal + 3000.00)) {
                printSuccess("Transfer of ₹3,000.00 from user101 to user102 succeeded.");
                System.out.println("Sender Balance: " + user101PostTransfer.getBalance());
                System.out.println("Receiver Balance: " + user102PostTransfer.getBalance());
            } else {
                printFail("Transfer failed to update balances correctly.");
            }

            // Scenario 5: Transfer Money (Rollback verification on Insufficient Balance)
            System.out.println("\nScenario 5: Transfer Money Rollback on Insufficient Balance");
            double senderBalPre = user101PostTransfer.getBalance();
            double receiverBalPre = user102PostTransfer.getBalance();
            try {
                service.transfer(user101PostTransfer, "100102", 50000.00);
                printFail("Transfer of ₹50,000.00 (insufficient funds) was mistakenly allowed!");
            } catch (IllegalArgumentException e) {
                printSuccess("Transfer correctly rejected: " + e.getMessage());
                // Verify no balances changed
                User senderVerify = service.refreshUser("user101");
                User receiverVerify = service.refreshUser("user102");
                if (senderVerify.getBalance() == senderBalPre && receiverVerify.getBalance() == receiverBalPre) {
                    printSuccess("Rollback verified: Account balances remained unchanged.");
                } else {
                    printFail("Rollback failed: Balances were altered despite transaction rejection!");
                }
            }

            // Scenario 6: PIN Change
            System.out.println("\nScenario 6: Change PIN");
            User user103 = service.refreshUser("user103");
            service.changePin(user103, "9012", "4321", "4321");
            User user103PostPin = service.refreshUser("user103");
            if (user103PostPin.getPin().equals("4321")) {
                printSuccess("PIN successfully changed from 9012 to 4321.");
            } else {
                printFail("PIN change failed.");
            }

            // Scenario 7: Registration of New Account (Option B)
            System.out.println("\nScenario 7: User Registration");
            User registeredUser = service.register("user999", "Test User", "9999", "9999", 500.00);
            if (registeredUser != null && registeredUser.getUserId().equals("user999") && 
                registeredUser.getFullName().equals("Test User") && registeredUser.getBalance() == 500.00) {
                printSuccess("Successfully registered user999 programmatically with initial deposit!");
                System.out.println("Generated Account Number: " + registeredUser.getAccountNumber());
            } else {
                printFail("Registration failed.");
            }

            // Scenario 8: Authenticating Registered User
            System.out.println("\nScenario 8: Login with Registered User");
            User registeredAuth = service.authenticate("user999", "9999");
            if (registeredAuth != null && registeredAuth.getFullName().equals("Test User")) {
                printSuccess("Successfully authenticated registered user999!");
            } else {
                printFail("Failed to authenticate registered user.");
            }

            // Scenario 9: Transaction History
            System.out.println("\nScenario 9: Transaction History Log Content");
            List<Transaction> txHistory = service.getTransactionHistory("user101");
            if (txHistory.size() == 3) {
                printSuccess("Correct number of transactions logged for user101 (3 expected).");
                for (Transaction tx : txHistory) {
                    System.out.println("  - Tx: " + tx.getTransactionType() + " | Amount: ₹" + tx.getAmount() + " | Remarks: " + tx.getRemarks());
                }
            } else {
                printFail("Transaction logging failed. Expected 3 transactions but found " + txHistory.size());
            }

            // Scenario 10: Registration initial deposit history
            System.out.println("\nScenario 10: Initial deposit transaction history");
            List<Transaction> regHistory = service.getTransactionHistory("user999");
            if (regHistory.size() == 1 && regHistory.get(0).getTransactionType().equals("Deposit")) {
                printSuccess("Correctly logged initial deposit transaction for user999.");
                System.out.println("  - Tx: " + regHistory.get(0).getTransactionType() + " | Balance After: " + regHistory.get(0).getBalanceAfter() + " | Remarks: " + regHistory.get(0).getRemarks());
            } else {
                printFail("Failed to log registration initial deposit. Found: " + regHistory.size());
            }

            System.out.println("\n" + GREEN + "=== VERIFICATION COMPLETED SUCCESSFULLY ===" + RESET);
        } catch (Exception e) {
            printFail("Verification script encountered an unexpected exception: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void printSuccess(String message) {
        System.out.println(GREEN + "[PASS] " + message + RESET);
    }

    private static void printFail(String message) {
        System.out.println(RED + "[FAIL] " + message + RESET);
    }
}
