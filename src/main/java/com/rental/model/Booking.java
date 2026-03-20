// Booking.java
package com.rental.model;

import com.rental.util.Constants;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Booking {
    private int bookingId;
    private int userId;
    private int vehicleId;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalDays;
    private double totalCost;
    private String status;
    private LocalDateTime pickupDate;
    private LocalDateTime dropoffDate;
    private String notes;
    private String cancellationReason;
    private LocalDateTime createdAt;

    // Denormalized for display (not in bookings table)
    private String vehicleDisplayName;
    private String vehicleLicensePlate;
    private String customerName;
    private double penaltyPerDay;

    public Booking() {
    }

    public Booking(int userId, int vehicleId, LocalDate startDate, LocalDate endDate, double dailyRate) {
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
        this.totalCost = this.totalDays * dailyRate;
        this.status = Constants.BookingStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public Booking(int bookingId, int userId, int vehicleId, LocalDate startDate, LocalDate endDate,
            int totalDays, double totalCost, String status, LocalDateTime pickupDate,
            LocalDateTime dropoffDate, String notes, String cancellationReason, LocalDateTime createdAt) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalDays = totalDays;
        this.totalCost = totalCost;
        this.status = status;
        this.pickupDate = pickupDate;
        this.dropoffDate = dropoffDate;
        this.notes = notes;
        this.cancellationReason = cancellationReason;
        this.createdAt = createdAt;
    }

    // ── helpers ──────────────────────────────────────────────────────────────
    public void recalculate(double dailyRate) {
        if (startDate != null && endDate != null) {
            this.totalDays = (int) ChronoUnit.DAYS.between(startDate, endDate) + 1;
            this.totalCost = this.totalDays * dailyRate;
        }
    }

    public boolean isPending() {
        return Constants.BookingStatus.PENDING.equalsIgnoreCase(status);
    }

    public boolean isConfirmed() {
        return Constants.BookingStatus.CONFIRMED.equalsIgnoreCase(status);
    }

    public boolean isActive() {
        return Constants.BookingStatus.ACTIVE.equalsIgnoreCase(status);
    }

    public boolean isCompleted() {
        return Constants.BookingStatus.COMPLETED.equalsIgnoreCase(status);
    }

    public boolean isCancelled() {
        return Constants.BookingStatus.CANCELLED.equalsIgnoreCase(status);
    }

    public void confirm() {
        this.status = Constants.BookingStatus.CONFIRMED;
    }

    public void activate() {
        this.status = Constants.BookingStatus.ACTIVE;
    }

    public void complete() {
        this.status = Constants.BookingStatus.COMPLETED;
    }

    public void cancel() {
        this.status = Constants.BookingStatus.CANCELLED;
    }

    /** Days overdue (positive = overdue, 0 = on time) */
    public long overdueDays() {
        if (!isActive())
            return 0;
        long diff = ChronoUnit.DAYS.between(endDate, LocalDate.now());
        return Math.max(0, diff);
    }

    // ── getters / setters ─────────────────────────────────────────────────────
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

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int v) {
        this.vehicleId = v;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate v) {
        this.startDate = v;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate v) {
        this.endDate = v;
    }

    public int getTotalDays() {
        return totalDays;
    }

    public void setTotalDays(int v) {
        this.totalDays = v;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double v) {
        this.totalCost = v;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String v) {
        this.status = v;
    }

    public LocalDateTime getPickupDate() {
        return pickupDate;
    }

    public void setPickupDate(LocalDateTime v) {
        this.pickupDate = v;
    }

    public LocalDateTime getDropoffDate() {
        return dropoffDate;
    }

    public void setDropoffDate(LocalDateTime v) {
        this.dropoffDate = v;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String v) {
        this.notes = v;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String v) {
        this.cancellationReason = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime v) {
        this.createdAt = v;
    }

    public String getVehicleDisplayName() {
        return vehicleDisplayName;
    }

    public void setVehicleDisplayName(String v) {
        this.vehicleDisplayName = v;
    }

    public String getVehicleLicensePlate() {
        return vehicleLicensePlate;
    }

    public void setVehicleLicensePlate(String v) {
        this.vehicleLicensePlate = v;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String v) {
        this.customerName = v;
    }

    public double getPenaltyPerDay() {
        return penaltyPerDay;
    }

    public void setPenaltyPerDay(double v) {
        this.penaltyPerDay = v;
    }

    @Override
    public String toString() {
        return "Booking#" + bookingId + " [" + status + "] " + startDate + " to " + endDate;
    }
}
