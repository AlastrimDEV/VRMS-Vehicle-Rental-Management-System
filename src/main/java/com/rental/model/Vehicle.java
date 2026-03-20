// Vehicle.java
package com.rental.model;

import com.rental.util.Constants;
import java.time.LocalDateTime;

public class Vehicle {
    private int vehicleId;
    private String make;
    private String model;
    private int year;
    private String color;
    private String licensePlate;
    private double dailyRate;
    private double penaltyPerDay;
    private String status;
    private String vehicleType;
    private String brand;
    private String fuelType;
    private int seats;
    private String description;
    private String imageUrl;
    private LocalDateTime createdAt;

    // Average rating (computed, not persisted)
    private double averageRating;
    private int reviewCount;

    public Vehicle() {
    }

    // 7-arg convenience constructor used by Add Vehicle dialog
    public Vehicle(String make, String model, int year, String color, String licensePlate,
            double dailyRate, String vehicleType) {
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.licensePlate = licensePlate;
        this.dailyRate = dailyRate;
        this.vehicleType = vehicleType;
        this.status = Constants.VehicleStatus.AVAILABLE;
        this.seats = 5;
        this.penaltyPerDay = 0;
        this.createdAt = java.time.LocalDateTime.now();
    }

    public Vehicle(String make, String model, int year, String color, String licensePlate,
            double dailyRate, double penaltyPerDay, String vehicleType,
            String brand, String fuelType, int seats, String description, String imageUrl) {
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.licensePlate = licensePlate;
        this.dailyRate = dailyRate;
        this.penaltyPerDay = penaltyPerDay;
        this.status = Constants.VehicleStatus.AVAILABLE;
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.fuelType = fuelType;
        this.seats = seats;
        this.description = description;
        this.imageUrl = imageUrl;
        this.createdAt = LocalDateTime.now();
    }

    public Vehicle(int vehicleId, String make, String model, int year, String color, String licensePlate,
            double dailyRate, double penaltyPerDay, String status, String vehicleType,
            String brand, String fuelType, int seats, String description, String imageUrl,
            LocalDateTime createdAt) {
        this.vehicleId = vehicleId;
        this.make = make;
        this.model = model;
        this.year = year;
        this.color = color;
        this.licensePlate = licensePlate;
        this.dailyRate = dailyRate;
        this.penaltyPerDay = penaltyPerDay;
        this.status = status;
        this.vehicleType = vehicleType;
        this.brand = brand;
        this.fuelType = fuelType;
        this.seats = seats;
        this.description = description;
        this.imageUrl = imageUrl;
        this.createdAt = createdAt;
    }

    // ── helpers ──────────────────────────────────────────────────────────────
    public boolean isAvailable() {
        return Constants.VehicleStatus.AVAILABLE.equalsIgnoreCase(status);
    }

    public void setAvailable() {
        this.status = Constants.VehicleStatus.AVAILABLE;
    }

    public void setRented() {
        this.status = Constants.VehicleStatus.RENTED;
    }

    public void setMaintenance() {
        this.status = Constants.VehicleStatus.MAINTENANCE;
    }

    public String getDisplayName() {
        return year + " " + make + " " + model;
    }

    // ── getters / setters ─────────────────────────────────────────────────────
    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int v) {
        this.vehicleId = v;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String v) {
        this.make = v;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String v) {
        this.model = v;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int v) {
        this.year = v;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String v) {
        this.color = v;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String v) {
        this.licensePlate = v;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(double v) {
        this.dailyRate = v;
    }

    public double getPenaltyPerDay() {
        return penaltyPerDay;
    }

    public void setPenaltyPerDay(double v) {
        this.penaltyPerDay = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String v) {
        this.vehicleType = v;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String v) {
        this.brand = v;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String v) {
        this.fuelType = v;
    }

    public int getSeats() {
        return seats;
    }

    public void setSeats(int v) {
        this.seats = v;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String v) {
        this.description = v;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String v) {
        this.imageUrl = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime v) {
        this.createdAt = v;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double v) {
        this.averageRating = v;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int v) {
        this.reviewCount = v;
    }

    @Override
    public String toString() {
        return getDisplayName() + " (" + licensePlate + ") - NPR " + dailyRate + "/day";
    }
}
