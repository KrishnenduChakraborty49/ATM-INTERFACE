package com.atm;

import com.atm.ui.ATMConsole;
import com.atm.util.DBConnection;

/**
 * Entry point class for the ATM Interface application.
 * Initializes the database structure and starts the console interface.
 */
public class Main {
    public static void main(String[] args) {
        // Step 1: Perform DB Setup / Schema verification
        System.out.println("Initializing Database Connections...");
        DBConnection.initializeDatabase();

        // Step 2: Start the UI Console
        ATMConsole console = new ATMConsole();
        console.start();
    }
}
