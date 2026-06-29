-- Database Setup Script for ATM Interface
CREATE DATABASE IF NOT EXISTS atm_db;
USE atm_db;

-- 1. Create users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    pin VARCHAR(4) NOT NULL,
    balance DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    balance_after DECIMAL(15, 2) NOT NULL,
    receiver_account VARCHAR(20) DEFAULT NULL,
    remarks VARCHAR(255) DEFAULT NULL,
    transaction_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- 3. Insert sample users if not already present
INSERT INTO users (user_id, full_name, account_number, pin, balance)
SELECT 'user101', 'John Doe', '100101', '1234', 10000.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE user_id = 'user101');

INSERT INTO users (user_id, full_name, account_number, pin, balance)
SELECT 'user102', 'Jane Smith', '100102', '5678', 25000.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE user_id = 'user102');

INSERT INTO users (user_id, full_name, account_number, pin, balance)
SELECT 'user103', 'Bob Johnson', '100103', '9012', 5000.00 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE user_id = 'user103');
