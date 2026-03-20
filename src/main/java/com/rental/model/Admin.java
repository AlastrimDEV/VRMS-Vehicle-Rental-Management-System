// Admin.java
package com.rental.model;

import com.rental.util.Constants;

import java.time.LocalDateTime;

public class Admin extends User {
    public Admin() {
        super();
    }

    public Admin(String username, String password, String email, String fullName, String phone) {
        super(username, password, email, fullName, phone, Constants.UserRole.ADMIN);
    }

    public Admin(int userId, String username, String password, String email, String fullName, String phone, LocalDateTime createdAt) {
        super(userId, username, password, email, fullName, phone, Constants.UserRole.ADMIN, createdAt);
    }

    @Override
    public boolean canAccessAdminPanel() {
        return true;
    }

    public void addVehicle() {
        System.out.println("Admin adding vehicle...");
    }

    public void updateVehicle() {
        System.out.println("Admin updating vehicle...");
    }

    public void deleteVehicle() {
        System.out.println("Admin deleting vehicle...");
    }

    public void viewAllBookings() {
        System.out.println("Admin viewing all bookings...");
    }

    public void manageUsers() {
        System.out.println("Admin managing users...");
    }
}
