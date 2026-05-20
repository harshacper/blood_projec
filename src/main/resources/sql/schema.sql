-- ============================================
-- AI Blood Bank & Student Management System
-- MySQL Schema + Sample Data
-- ============================================

CREATE DATABASE IF NOT EXISTS bloodbank_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE bloodbank_db;

-- ============================================
-- TABLE: admins
-- ============================================
CREATE TABLE IF NOT EXISTS admins (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    role VARCHAR(50) NOT NULL DEFAULT 'ROLE_ADMIN',
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- ============================================
-- TABLE: courses
-- ============================================
CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    duration VARCHAR(20) NOT NULL
);

-- ============================================
-- TABLE: students
-- ============================================
CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(15) NOT NULL,
    course_id BIGINT,
    dob DATE NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    last_donation_date DATE,
    eligible_status BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE SET NULL
);

-- ============================================
-- TABLE: blood_stock
-- ============================================
CREATE TABLE IF NOT EXISTS blood_stock (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    blood_group VARCHAR(5) NOT NULL UNIQUE,
    available_units INT NOT NULL DEFAULT 0,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: blood_requests
-- ============================================
CREATE TABLE IF NOT EXISTS blood_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    patient_name VARCHAR(100) NOT NULL,
    blood_group VARCHAR(5) NOT NULL,
    units_required INT NOT NULL,
    hospital_name VARCHAR(150) NOT NULL,
    request_date DATE NOT NULL,
    status ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    priority_level ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- TABLE: donations
-- ============================================
CREATE TABLE IF NOT EXISTS donations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    donor_id BIGINT NOT NULL,
    donation_date DATE NOT NULL,
    blood_group VARCHAR(5),
    units_donated INT NOT NULL DEFAULT 1,
    notes TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (donor_id) REFERENCES students(id) ON DELETE CASCADE
);

-- ============================================
-- TABLE: notifications
-- ============================================
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    status ENUM('READ','UNREAD') NOT NULL DEFAULT 'UNREAD',
    type ENUM('LOW_STOCK','ELIGIBILITY_REMINDER','EMERGENCY','GENERAL') NOT NULL DEFAULT 'GENERAL',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- INDEXES
-- ============================================
CREATE INDEX IF NOT EXISTS idx_students_blood_group ON students(blood_group);
CREATE INDEX IF NOT EXISTS idx_students_eligible ON students(eligible_status);
CREATE INDEX IF NOT EXISTS idx_blood_requests_status ON blood_requests(status);
CREATE INDEX IF NOT EXISTS idx_blood_requests_priority ON blood_requests(priority_level);
CREATE INDEX IF NOT EXISTS idx_donations_donor ON donations(donor_id);
CREATE INDEX IF NOT EXISTS idx_notifications_status ON notifications(status);

-- ============================================
-- NOTE: Sample data is inserted via DataInitializer.java
-- on application startup. You can also run this manually:
-- ============================================

-- Sample Courses
INSERT IGNORE INTO courses (name, duration) VALUES
('B.Tech Computer Science', '4 Years'),
('B.Tech Electronics', '4 Years'),
('B.Tech Mechanical', '4 Years'),
('B.Tech Civil', '4 Years'),
('M.Tech Computer Science', '2 Years'),
('BCA', '3 Years'),
('MCA', '2 Years'),
('MBA', '2 Years');

-- Blood Stock Initial Values
INSERT IGNORE INTO blood_stock (blood_group, available_units) VALUES
('A+', 25), ('A-', 8), ('B+', 30), ('B-', 4),
('AB+', 12), ('AB-', 3), ('O+', 35), ('O-', 6);

-- Admin User (password: admin123 encoded with BCrypt)
INSERT IGNORE INTO admins (username, password, email, role, enabled) VALUES
('admin', '$2a$10$N/iVyc9S6hfqsRvh0wEJOOFCfF3iiGJ4tUw8K.OdDhFy8TA4H.nUy', 'admin@bloodbank.com', 'ROLE_ADMIN', TRUE);

SELECT 'Schema created successfully!' AS Result;
