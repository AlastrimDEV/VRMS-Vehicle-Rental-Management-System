// Review.java
package com.rental.model;

import java.time.LocalDateTime;

public class Review {
    private int reviewId;
    private int bookingId;
    private int userId;
    private int vehicleId;
    private int rating; // 1-5
    private String comment;
    private LocalDateTime createdAt;

    // Denormalized
    private String customerName;
    private String vehicleDisplayName;

    public Review() {
    }

    public Review(int bookingId, int userId, int vehicleId, int rating, String comment) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    public Review(int reviewId, int bookingId, int userId, int vehicleId,
            int rating, String comment, LocalDateTime createdAt) {
        this.reviewId = reviewId;
        this.bookingId = bookingId;
        this.userId = userId;
        this.vehicleId = vehicleId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getStars() {
        return "★".repeat(rating) + "☆".repeat(5 - rating);
    }

    public int getReviewId() {
        return reviewId;
    }

    public void setReviewId(int v) {
        this.reviewId = v;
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

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int v) {
        this.vehicleId = v;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int v) {
        this.rating = v;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String v) {
        this.comment = v;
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
