// DatabaseConnection.java
package com.rental.database;

import com.rental.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/vehicle_rental_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USERNAME = "root";
    private static final String DB_PASSWORD = "pratik";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";
    private Connection connection;

    private DatabaseConnection() throws DatabaseException {
        initializeConnection();
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            try {
                instance = new DatabaseConnection();
            } catch (DatabaseException e) {
                throw new RuntimeException("Failed to initialize database connection", e);
            }
        }
        return instance;
    }

    public Connection getConnection() throws DatabaseException {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error getting connection", e);
        }
        return connection;
    }

    public void closeConnection() throws DatabaseException {
        try {
            if (connection != null && !connection.isClosed())
                connection.close();
        } catch (SQLException e) {
            throw new DatabaseException("Error closing connection", e);
        }
    }

    public boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private void initializeConnection() throws DatabaseException {
        try {
            Class.forName(DRIVER_CLASS);
            this.connection = DriverManager.getConnection(DB_URL, DB_USERNAME, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            throw new DatabaseException("Database connection failed", e);
        }
    }

    // ── Auto-migration: ensures all required tables and columns exist ─────────
    public void runMigrations() {
        try (Statement stmt = getConnection().createStatement()) {

            // users
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        user_id    INT PRIMARY KEY AUTO_INCREMENT,
                        username   VARCHAR(50)  UNIQUE NOT NULL,
                        password   VARCHAR(255) NOT NULL,
                        email      VARCHAR(100) UNIQUE NOT NULL,
                        full_name  VARCHAR(100) NOT NULL,
                        phone      VARCHAR(20),
                        role       ENUM('ADMIN','CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )""");

            // vehicles
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS vehicles (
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
                    )""");

            // bookings
            stmt.executeUpdate(
                    """
                            CREATE TABLE IF NOT EXISTS bookings (
                                booking_id          INT PRIMARY KEY AUTO_INCREMENT,
                                user_id             INT          NOT NULL,
                                vehicle_id          INT          NOT NULL,
                                start_date          DATE         NOT NULL,
                                end_date            DATE         NOT NULL,
                                total_days          INT          NOT NULL,
                                total_cost          DECIMAL(10,2) NOT NULL,
                                status              ENUM('PENDING','CONFIRMED','ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING',
                                pickup_date         DATETIME,
                                dropoff_date        DATETIME,
                                notes               TEXT,
                                cancellation_reason TEXT,
                                created_at          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                FOREIGN KEY (user_id)    REFERENCES users(user_id)    ON DELETE CASCADE,
                                FOREIGN KEY (vehicle_id) REFERENCES vehicles(vehicle_id) ON DELETE CASCADE
                            )""");

            // payments
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS payments (
                        payment_id     INT PRIMARY KEY AUTO_INCREMENT,
                        booking_id     INT          NOT NULL,
                        amount         DECIMAL(10,2) NOT NULL,
                        payment_method VARCHAR(50)  NOT NULL DEFAULT 'CASH',
                        payment_status ENUM('PENDING','COMPLETED','FAILED','REFUNDED') NOT NULL DEFAULT 'PENDING',
                        transaction_id VARCHAR(100),
                        payment_date   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE
                    )""");

            // penalties
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS penalties (
                        penalty_id     INT PRIMARY KEY AUTO_INCREMENT,
                        booking_id     INT          NOT NULL,
                        user_id        INT          NOT NULL,
                        overdue_days   INT          NOT NULL DEFAULT 0,
                        penalty_amount DECIMAL(10,2) NOT NULL,
                        status         ENUM('UNPAID','PAID') NOT NULL DEFAULT 'UNPAID',
                        created_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
                        FOREIGN KEY (user_id)    REFERENCES users(user_id)    ON DELETE CASCADE
                    )""");

            // reviews
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS reviews (
                        review_id   INT PRIMARY KEY AUTO_INCREMENT,
                        booking_id  INT NOT NULL,
                        user_id     INT NOT NULL,
                        vehicle_id  INT NOT NULL,
                        rating      INT NOT NULL,
                        comment     TEXT,
                        created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        UNIQUE KEY unique_booking_review (booking_id),
                        FOREIGN KEY (booking_id)  REFERENCES bookings(booking_id)  ON DELETE CASCADE,
                        FOREIGN KEY (user_id)     REFERENCES users(user_id)        ON DELETE CASCADE,
                        FOREIGN KEY (vehicle_id)  REFERENCES vehicles(vehicle_id)  ON DELETE CASCADE
                    )""");

            // Alter vehicles: add missing columns if upgrading from old schema
            silentAlter(stmt, "ALTER TABLE vehicles ADD COLUMN penalty_per_day DECIMAL(10,2) NOT NULL DEFAULT 10.00");
            silentAlter(stmt, "ALTER TABLE vehicles ADD COLUMN brand VARCHAR(50)");
            silentAlter(stmt,
                    "ALTER TABLE vehicles ADD COLUMN fuel_type ENUM('PETROL','DIESEL','ELECTRIC','HYBRID') DEFAULT 'PETROL'");
            silentAlter(stmt, "ALTER TABLE vehicles ADD COLUMN seats INT DEFAULT 5");
            silentAlter(stmt, "ALTER TABLE vehicles ADD COLUMN description TEXT");
            silentAlter(stmt, "ALTER TABLE vehicles ADD COLUMN image_url VARCHAR(500)");
            silentAlter(stmt, "ALTER TABLE bookings ADD COLUMN pickup_date DATETIME");
            silentAlter(stmt, "ALTER TABLE bookings ADD COLUMN dropoff_date DATETIME");
            silentAlter(stmt, "ALTER TABLE bookings ADD COLUMN notes TEXT");
            silentAlter(stmt, "ALTER TABLE bookings ADD COLUMN cancellation_reason TEXT");
            silentAlter(stmt,
                    "ALTER TABLE bookings MODIFY COLUMN status ENUM('PENDING','CONFIRMED','ACTIVE','COMPLETED','CANCELLED') NOT NULL DEFAULT 'PENDING'");

            // Seed admin if not exists
            stmt.executeUpdate("""
                    INSERT IGNORE INTO users (username, password, email, full_name, phone, role)
                    VALUES ('admin','admin123','admin@rental.com','System Administrator','9800000001','ADMIN')
                    """);

            // Seed vehicles if table is empty
            stmt.executeUpdate(
                    """
                            INSERT IGNORE INTO vehicles (make,model,year,color,license_plate,daily_rate,penalty_per_day,status,vehicle_type,brand,fuel_type,seats,description,image_url)
                            VALUES
                            ('Toyota','Camry',2022,'Silver','BA-1-CHA-1234',3500,500,'AVAILABLE','Sedan','Toyota','PETROL',5,'Comfortable family sedan.','https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?w=600'),
                            ('Honda','CR-V',2023,'White','BA-2-CHA-5678',4500,600,'AVAILABLE','SUV','Honda','PETROL',5,'Spacious SUV for city and highway.','https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?w=600'),
                            ('Ford','Ranger',2022,'Black','BA-3-TRU-9012',5500,700,'AVAILABLE','Truck','Ford','DIESEL',5,'Powerful pickup truck.','https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=600'),
                            ('BMW','5 Series',2023,'Blue','BA-4-LUX-3456',9000,1200,'AVAILABLE','Sedan','BMW','PETROL',5,'Luxury performance sedan.','https://images.unsplash.com/photo-1555215695-3004980ad54e?w=600'),
                            ('Hyundai','Tucson',2022,'Red','BA-5-CHA-2345',4000,550,'AVAILABLE','SUV','Hyundai','PETROL',5,'Modern SUV with advanced safety.','https://images.unsplash.com/photo-1617654112368-307921291f42?w=600'),
                            ('Tesla','Model 3',2023,'White','BA-6-ELE-6789',7500,900,'AVAILABLE','Sedan','Tesla','ELECTRIC',5,'Electric sedan with autopilot.','https://images.unsplash.com/photo-1560958089-b8a1929cea89?w=600'),
                            ('Suzuki','Swift',2022,'Orange','BA-7-CHA-1111',2000,350,'AVAILABLE','Hatchback','Suzuki','PETROL',5,'Nimble city car.','https://images.unsplash.com/photo-1583121274602-3e2820c69888?w=600'),
                            ('Mercedes','GLE',2023,'Black','BA-8-LUX-2222',12000,1500,'AVAILABLE','SUV','Mercedes','DIESEL',7,'Ultra-luxury 7-seater SUV.','https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?w=600'),
                            ('Kia','Seltos',2022,'Silver','BA-9-CHA-3333',3800,500,'AVAILABLE','SUV','Kia','PETROL',5,'Compact SUV with panoramic sunroof.','https://images.unsplash.com/photo-1494976388531-d1058494cdd8?w=600'),
                            ('Hyundai','Creta',2023,'Blue','BA-10-CH-4444',3600,480,'AVAILABLE','SUV','Hyundai','PETROL',5,'Best-selling SUV for reliability.','https://images.unsplash.com/photo-1502877338535-766e1452684a?w=600')
                            """);

        } catch (Exception e) {
            System.err.println("Migration warning: " + e.getMessage());
        }
    }

    private void silentAlter(Statement stmt, String sql) {
        try {
            stmt.executeUpdate(sql);
        } catch (SQLException ignored) {
        }
    }
}
