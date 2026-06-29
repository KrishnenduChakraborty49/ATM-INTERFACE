package com.atm.dao;

import com.atm.model.User;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Data Access Object interface for managing User persistence.
 */
public interface UserDAO {
    
    /**
     * Finds a User by their unique login User ID.
     */
    User getUserByUserId(String userId) throws SQLException;
    
    /**
     * Finds a User by their unique account number.
     */
    User getUserByAccountNumber(String accountNumber) throws SQLException;
    
    /**
     * Updates the balance of a user.
     */
    boolean updateBalance(String userId, double newBalance, Connection conn) throws SQLException;
    
    /**
     * Updates the security PIN of a user.
     */
    boolean updatePin(String userId, String newPin) throws SQLException;

    /**
     * Creates a new user record.
     */
    boolean createUser(User user, Connection conn) throws SQLException;
}
