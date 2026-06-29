package com.atm.dao;

import com.atm.model.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for managing Transaction logs persistence.
 */
public interface TransactionDAO {
    
    /**
     * Saves a transaction log.
     * Can participate in transaction management via connection parameter.
     * @param transaction Transaction object
     * @param conn Optional shared connection for transactional operations (nullable)
     * @return true if save succeeded, false otherwise
     * @throws SQLException if database error occurs
     */
    boolean saveTransaction(Transaction transaction, Connection conn) throws SQLException;
    
    /**
     * Fetches all transaction records for a specific user.
     * @param userId Login ID of user
     * @return List of transaction logs, ordered chronologically
     * @throws SQLException if database error occurs
     */
    List<Transaction> getTransactionsByUserId(String userId) throws SQLException;
}
