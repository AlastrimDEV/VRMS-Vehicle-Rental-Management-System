// Penalty.java
package com.rental.model;

import com.rental.util.Constants;
import java.time.LocalDateTime;

public class Penalty {
    private int penaltyId;
    private int bookingId;
    private int userId;
    private int overdueDays;
    private double penaltyAmount;
    private String status;
    private LocalDateTime createdAt;

    // Denormalized
    private String customerName;
    private String vehicleDisplayName;

    public Penalty() {
    }

    public Penalty(int bookingId, int userId, int overdueDays, double penaltyAmount) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.overdueDays = overdueDays;
        this.penaltyAmount = penaltyAmount;
        this.status = Constants.PenaltyStatus.UNPAID;
        this.createdAt = LocalDateTime.now();
    }

    public Penalty(int penaltyId, int bookingId, int userId, int overdueDays,
            double penaltyAmount, String status, LocalDateTime createdAt) {
        this.penaltyId = penaltyId;
        this.bookingId = bookingId;
        this.userId = userId;
        this.overdueDays = overdueDays;
        this.penaltyAmount = penaltyAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public boolean isUnpaid() {
        return Constants.PenaltyStatus.UNPAID.equalsIgnoreCase(status);
    }

    public void markPaid() {
        this.status = Constants.PenaltyStatus.PAID;
    }

    public int getPenaltyId() {
        return penaltyId;
    }

    public void setPenaltyId(int v) {
        this.penaltyId = v;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int v) {
        this.bookingId = v;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int v) {
        this.userId = v;
    }

    public int getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(int v) {
        this.overdueDays = v;
    }

    public double getPenaltyAmount() {
        return penaltyAmount;
    }

    public void setPenaltyAmount(double v) {
        this.penaltyAmount = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime v) {
        this.createdAt = v;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String v) {
        this.customerName = v;
    }

    public String getVehicleDisplayName() {
        return vehicleDisplayName;
    }

    public void setVehicleDisplayName(String v) {
        this.vehicleDisplayName = v;
    }
}
