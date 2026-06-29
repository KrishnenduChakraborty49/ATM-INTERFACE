package com.atm.dao;

import com.atm.model.Transaction;
import com.atm.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of TransactionDAO interface using JDBC.
 */
public class TransactionDAOImpl implements TransactionDAO {

    @Override
    public boolean saveTransaction(Transaction transaction, Connection conn) throws SQLException {
        String sql = "INSERT INTO transactions (user_id, transaction_type, amount, balance_after, receiver_account, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        
        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                setParameters(pstmt, transaction);
                return pstmt.executeUpdate() > 0;
            }
        } else {
            try (Connection newConn = DBConnection.getConnection();
                 PreparedStatement pstmt = newConn.prepareStatement(sql)) {
                setParameters(pstmt, transaction);
                return pstmt.executeUpdate() > 0;
            }
        }
    }

    private void setParameters(PreparedStatement pstmt, Transaction transaction) throws SQLException {
        pstmt.setString(1, transaction.getUserId());
        pstmt.setString(2, transaction.getTransactionType());
        pstmt.setDouble(3, transaction.getAmount());
        pstmt.setDouble(4, transaction.getBalanceAfter());
        if (transaction.getReceiverAccount() != null) {
            pstmt.setString(5, transaction.getReceiverAccount());
        } else {
            pstmt.setNull(5, Types.VARCHAR);
        }
        pstmt.setString(6, transaction.getRemarks());
    }

    @Override
    public List<Transaction> getTransactionsByUserId(String userId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY transaction_time ASC";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction();
                    tx.setId(rs.getInt("id"));
                    tx.setUserId(rs.getString("user_id"));
                    tx.setTransactionType(rs.getString("transaction_type"));
                    tx.setAmount(rs.getDouble("amount"));
                    tx.setBalanceAfter(rs.getDouble("balance_after"));
                    tx.setReceiverAccount(rs.getString("receiver_account"));
                    tx.setRemarks(rs.getString("remarks"));
                    tx.setTransactionTime(rs.getTimestamp("transaction_time"));
                    list.add(tx);
                }
            }
        }
        return list;
    }
}
