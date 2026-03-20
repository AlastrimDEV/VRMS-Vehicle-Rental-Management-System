-- Vehicle Rental Management System - Complete MySQL Schema
-- Run this script to set up / reset the database

DROP DATABASE IF EXISTS vehicle_rental_db;
CREATE DATABASE vehicle_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vehicle_rental_db;

-- ─────────────────────────────────────────────────────────────
-- USERS
-- ─────────────────────────────────────────────────────────────
CREATE TABLE users (
    user_id    INT PRIMARY KEY AUTO_INCREMENT,
    username   VARCHAR(50)  UNIQUE NOT NULL,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(100) UNIQUE NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    phone      VARCHAR(20),
    role       ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────────────────────
-- VEHICLES
-- ─────────────────────────────────────────────────────────────
CREATE TABLE vehicles (
    vehicle_id      INT PRIMARY KEY AUTO_INCREMENT,
    make            VARCHAR(50)  NOT NULL,
    model           VARCHAR(50)  NOT NULL,
    year            INT          NOT NULL,
    color           VARCHAR(30),
    license_plate   VARCHAR(20)  UNIQUE NOT NULL,
    daily_rate      DECIMAL(10,2) NOT NULL,
    penalty_per_day DECIMAL(10,2) NOT NULL DEFAULT 10.00,
    status          ENUM('AVAILABLE','RENTED','MAINTENANCE') NOT NULL DEFAULT 'AVAILABLE',
    vehicle_type    VARCHAR(50)  NOT NULL,
    brand           VARCHAR(50),
    fuel_type       ENUM('PETROL','DIESEL','ELECTRIC','HYBRID') DEFAULT 'PETROL',
    seats           INT          DEFAULT 5,
    description     TEXT,
    image_url       VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ─────────────────────────────────────────────────────────────
-- BOOKINGS
-- ─────────────────────────────────────────────────────────────
CREATE TABLE bookings (
    booking_id      INT PRIMARY KEY AUTO_INCREMENT,
    user_id         INT          NOT NULL,
    vehicle_id      INT          NOT NULL,
    start_date      DATE         NOT NULL,
    end_date        DATE         NOT NULL,
    total_days      INT          NOT NULL,
    total_cost      DECIMAL(10,2) NOT NULL,
    status          ENUM('PENDING','CONFIRMED','ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
    pickup_date     DATETIME,
    dropoff_date    DATETIME,
    notes           TEXT,
    cancellation_reason TEXT,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id)    REFERENCES users(user_id)    ON DELETE CASCADE,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────────────
-- PAYMENTS
-- ─────────────────────────────────────────────────────────────
CREATE TABLE payments (
    payment_id      INT PRIMARY KEY AUTO_INCREMENT,
    booking_id      INT          NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    payment_method  VARCHAR(50)  NOT NULL DEFAULT 'CASH',
    payment_status  ENUM('PENDING','COMPLETED','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
    transaction_id  VARCHAR(100),
    payment_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────────────
-- PENALTIES  (late returns)
-- ─────────────────────────────────────────────────────────────
CREATE TABLE penalties (
    penalty_id      INT PRIMARY KEY AUTO_INCREMENT,
    booking_id      INT          NOT NULL,
    user_id         INT          NOT NULL,
    overdue_days    INT          NOT NULL DEFAULT 0,
    penalty_amount  DECIMAL(10,2) NOT NULL,
    status          ENUM('UNPAID','PAID') NOT NULL DEFAULT 'UNPAID',
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id)    REFERENCES users(user_id)    ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────────────
-- REVIEWS
-- ─────────────────────────────────────────────────────────────
CREATE TABLE reviews (
    review_id   INT PRIMARY KEY AUTO_INCREMENT,
    booking_id  INT          NOT NULL,
    user_id     INT          NOT NULL,
    vehicle_id  INT          NOT NULL,
    rating      INT          NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     TEXT,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_booking_review (booking_id),
    FOREIGN KEY (booking_id)  REFERENCES bookings(booking_id)  ON DELETE CASCADE,
    FOREIGN KEY (user_id)     REFERENCES users(user_id)        ON DELETE CASCADE,
    FOREIGN KEY (vehicle_id)  REFERENCES vehicles(vehicle_id)  ON DELETE CASCADE
);

-- ─────────────────────────────────────────────────────────────
-- SEED DATA
-- ─────────────────────────────────────────────────────────────

-- Admin user  (password: admin123)
INSERT INTO users (username, password, email, full_name, phone, role)
VALUES ('admin', 'admin123', 'admin@rental.com', 'System Administrator', '9800000001', 'ADMIN');

-- Sample vehicles
INSERT INTO vehicles (make, model, year, color, license_plate, daily_rate, penalty_per_day, status, vehicle_type, brand, fuel_type, seats, description, image_url) VALUES
('Toyota',     'Camry',    2022, 'Silver', 'BA-1-CHA-1234', 3500.00,  500.00, 'AVAILABLE',   'Sedan',   'Toyota', 'PETROL',   5,  'Comfortable family sedan with excellent fuel economy.',           'https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?w=600'),
('Honda',      'CR-V',     2023, 'White',  'BA-2-CHA-5678', 4500.00,  600.00, 'AVAILABLE',   'SUV',     'Honda',  'PETROL',   5,  'Spacious SUV ideal for city and highway trips.',                  'https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=600'),
('Ford',       'Ranger',   2022, 'Black',  'BA-3-TRU-9012', 5500.00,  700.00, 'AVAILABLE',   'Truck',   'Ford',   'DIESEL',   5,  'Powerful pickup truck for tough terrains.',                       'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600'),
('BMW',        '5 Series', 2023, 'Blue',   'BA-4-LUX-3456', 9000.00, 1200.00, 'AVAILABLE',   'Sedan',   'BMW',    'PETROL',   5,  'Luxury performance sedan for a premium experience.',              'https://images.unsplash.com/photo-1555215695-3004980ad54e?w=600'),
('Hyundai',    'Tucson',   2022, 'Red',    'BA-5-CHA-2345', 4000.00,  550.00, 'AVAILABLE',   'SUV',     'Hyundai','PETROL',   5,  'Modern design with advanced safety and infotainment.',            'https://images.unsplash.com/photo-1617654112368-307921291f42?w=600'),
('Tesla',      'Model 3',  2023, 'White',  'BA-6-ELE-6789', 7500.00,  900.00, 'AVAILABLE',   'Sedan',   'Tesla',  'ELECTRIC', 5,  'Cutting-edge electric sedan with autopilot.',                     'https://images.unsplash.com/photo-1560958089-b8a1929cea89?w=600'),
('Suzuki',     'Swift',    2022, 'Orange', 'BA-7-CHA-1111', 2000.00,  350.00, 'AVAILABLE',   'Hatchback','Suzuki','PETROL',   5,  'Nimble city car perfect for tight streets.',                      'https://images.unsplash.com/photo-1583121274602-3e2820c69888?w=600'),
('Mercedes',   'GLE',      2023, 'Black',  'BA-8-LUX-2222', 12000.00,1500.00, 'AVAILABLE',   'SUV',     'Mercedes','DIESEL',  7,  'Ultra-luxury 7-seater SUV for the discerning traveller.',         'https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=600'),
('Kia',        'Seltos',   2022, 'Silver', 'BA-9-CHA-3333', 3800.00,  500.00, 'MAINTENANCE', 'SUV',     'Kia',    'PETROL',   5,  'Feature-packed compact SUV with panoramic sunroof.',             'https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=600'),
('Hyundai',    'Creta',    2023, 'Blue',   'BA-10-CH-4444', 3600.00,  480.00, 'AVAILABLE',   'SUV',     'Hyundai','PETROL',   5,  'Best-selling SUV known for reliability and comfort.',             'https://images.unsplash.com/photo-1502877338535-766e1452684a?w=600');
