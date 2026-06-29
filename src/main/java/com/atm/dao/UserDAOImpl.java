package com.atm.dao;

import com.atm.model.User;
import com.atm.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Implementation of UserDAO interface using JDBC.
 */
public class UserDAOImpl implements UserDAO {

    @Override
    public User getUserByUserId(String userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public User getUserByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateBalance(String userId, double newBalance, Connection conn) throws SQLException {
        String sql = "UPDATE users SET balance = ? WHERE user_id = ?";
        
        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setDouble(1, newBalance);
                pstmt.setString(2, userId);
                return pstmt.executeUpdate() > 0;
            }
        } else {
            try (Connection newConn = DBConnection.getConnection();
                 PreparedStatement pstmt = newConn.prepareStatement(sql)) {
                pstmt.setDouble(1, newBalance);
                pstmt.setString(2, userId);
                return pstmt.executeUpdate() > 0;
            }
        }
    }

    @Override
    public boolean updatePin(String userId, String newPin) throws SQLException {
        String sql = "UPDATE users SET pin = ? WHERE user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPin);
            pstmt.setString(2, userId);
            return pstmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean createUser(User user, Connection conn) throws SQLException {
        String sql = "INSERT INTO users (user_id, full_name, account_number, pin, balance) VALUES (?, ?, ?, ?, ?)";
        if (conn != null) {
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, user.getUserId());
                pstmt.setString(2, user.getFullName());
                pstmt.setString(3, user.getAccountNumber());
                pstmt.setString(4, user.getPin());
                pstmt.setDouble(5, user.getBalance());
                return pstmt.executeUpdate() > 0;
            }
        } else {
            try (Connection newConn = DBConnection.getConnection();
                 PreparedStatement pstmt = newConn.prepareStatement(sql)) {
                pstmt.setString(1, user.getUserId());
                pstmt.setString(2, user.getFullName());
                pstmt.setString(3, user.getAccountNumber());
                pstmt.setString(4, user.getPin());
                pstmt.setDouble(5, user.getBalance());
                return pstmt.executeUpdate() > 0;
            }
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUserId(rs.getString("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setAccountNumber(rs.getString("account_number"));
        user.setPin(rs.getString("pin"));
        user.setBalance(rs.getDouble("balance"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
}
