package com.atm.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Utility class to manage database connections and handle database initialization.
 */
public class DBConnection {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.err.println("Error: db.properties file not found in resources!");
            } else {
                properties.load(input);
                // Register MySQL JDBC Driver
                Class.forName("com.mysql.cj.jdbc.Driver");
            }
        } catch (Exception e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retrieves a connection to the specific ATM database.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        String url = properties.getProperty("db.url") + properties.getProperty("db.name") 
                   + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        return DriverManager.getConnection(
                url, 
                properties.getProperty("db.username"), 
                properties.getProperty("db.password")
        );
    }

    /**
     * Retrieves a connection to the root MySQL server (without selecting a database)
     * for running initial DB creation scripts.
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getRootConnection() throws SQLException {
        String url = properties.getProperty("db.url") + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        return DriverManager.getConnection(
                url, 
                properties.getProperty("db.username"), 
                properties.getProperty("db.password")
        );
    }

    /**
     * Initializes the database by executing the schema.sql script.
     * This makes the application auto-setup on any machine.
     */
    public static void initializeDatabase() {
        try (InputStream sqlStream = DBConnection.class.getClassLoader().getResourceAsStream("schema.sql")) {
            if (sqlStream == null) {
                System.err.println("\u001B[31mError: schema.sql script not found in resources!\u001B[0m");
                return;
            }

            String sqlContent;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(sqlStream))) {
                sqlContent = reader.lines().collect(Collectors.joining("\n"));
            }

            // Remove SQL comments to prevent execution/parsing bugs
            StringBuilder cleanSql = new StringBuilder();
            for (String line : sqlContent.split("\n")) {
                String trimmedLine = line.trim();
                if (!trimmedLine.startsWith("--") && !trimmedLine.startsWith("#")) {
                    cleanSql.append(line).append("\n");
                }
            }

            // Split the script by semicolon, keeping statement components clean
            String[] rawStatements = cleanSql.toString().split(";");

            try (Connection conn = getRootConnection();
                 Statement stmt = conn.createStatement()) {

                for (String rawSql : rawStatements) {
                    String sql = rawSql.trim();
                    // Ignore empty statements
                    if (!sql.isEmpty()) {
                        stmt.execute(sql);
                    }
                }
                System.out.println("\u001B[32m[Database] Verification and initialization completed successfully.\u001B[0m");
            }
        } catch (Exception e) {
            System.err.println("\u001B[31m[Database] Critical setup failure: " + e.getMessage() + "\u001B[0m");
            e.printStackTrace();
        }
    }
}
