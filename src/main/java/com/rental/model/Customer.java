// Customer.java
package com.rental.model;

import com.rental.util.Constants;

import java.time.LocalDateTime;

public class Customer extends User {
    public Customer() {
        super();
    }

    public Customer(String username, String password, String email, String fullName, String phone) {
        super(username, password, email, fullName, phone, Constants.UserRole.CUSTOMER);
    }

    public Customer(int userId, String username, String password, String email, String fullName, String phone, LocalDateTime createdAt) {
        super(userId, username, password, email, fullName, phone, Constants.UserRole.CUSTOMER, createdAt);
    }

    @Override
    public boolean canAccessAdminPanel() {
        return false;
    }

    public void bookVehicle() {
        System.out.println("Customer booking vehicle...");
    }

    public void viewBookings() {
        System.out.println("Customer viewing bookings...");
    }
}
