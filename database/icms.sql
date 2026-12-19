
-- ==========================================
-- INTERNET CAFE MANAGEMENT SYSTEM
-- DATABASE: icms_db
-- ==========================================

CREATE DATABASE IF NOT EXISTS InternetCafeManagementSystem_db;
USE InternetCafeManagementSystem_db;
-- ==========================================
-- 1. USERS TABLE
-- For admin and staff login
-- ==========================================

CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF') NOT NULL DEFAULT 'STAFF',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- 2. COMPUTERS TABLE
-- Computer unit management
-- ==========================================

CREATE TABLE computers (
    computer_id INT AUTO_INCREMENT PRIMARY KEY,
    computer_name VARCHAR(50) NOT NULL UNIQUE,
    specifications VARCHAR(255),
    status ENUM('AVAILABLE', 'IN_USE', 'MAINTENANCE')
        NOT NULL DEFAULT 'AVAILABLE'
);

-- ==========================================
-- 3. CUSTOMERS TABLE
-- Customer registration and records
-- ==========================================

CREATE TABLE customers (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    contact_number VARCHAR(20),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (contact_number)
);

-- ==========================================
-- 4. SESSIONS TABLE
-- Computer usage and timer management
-- ==========================================

CREATE TABLE sessions (
    session_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    computer_id INT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NULL,
    duration_minutes INT DEFAULT 0,
    hourly_rate DECIMAL(10,2) NOT NULL DEFAULT 15.00,
    amount_due DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status ENUM('ACTIVE', 'COMPLETED', 'CANCELLED')
        NOT NULL DEFAULT 'ACTIVE',

    CONSTRAINT fk_session_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    CONSTRAINT fk_session_computer
        FOREIGN KEY (computer_id)
        REFERENCES computers(computer_id)
);

-- ==========================================
-- 5. PAYMENTS TABLE
-- Payment and transaction records
-- ==========================================

CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    session_id INT NOT NULL,
    amount_paid DECIMAL(10,2) NOT NULL,
    payment_method ENUM('CASH', 'GCASH', 'OTHER')
        NOT NULL DEFAULT 'CASH',
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    received_by INT NULL,

    CONSTRAINT fk_payment_session
        FOREIGN KEY (session_id)
        REFERENCES sessions(session_id),

    CONSTRAINT fk_payment_user
        FOREIGN KEY (received_by)
        REFERENCES users(user_id)
);

-- ==========================================
-- SAMPLE COMPUTER RECORDS
-- ==========================================

INSERT INTO computers
    (computer_name, specifications, status)
VALUES
    ('PC-01', 'Intel Core i5, 8GB RAM', 'AVAILABLE'),
    ('PC-02', 'Intel Core i5, 8GB RAM', 'AVAILABLE'),
    ('PC-03', 'Intel Core i7, 16GB RAM', 'AVAILABLE'),
    ('PC-04', 'Intel Core i7, 16GB RAM', 'AVAILABLE'),
    ('PC-05', 'Intel Core i5, 8GB RAM', 'AVAILABLE');

-- ==========================================
-- END OF DATABASE SCRIPT
-- ==========================================
