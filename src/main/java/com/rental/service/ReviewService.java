// ReviewService.java
package com.rental.service;

import com.rental.dao.BookingDAO;
import com.rental.dao.ReviewDAO;
import com.rental.exception.BusinessException;
import com.rental.exception.DatabaseException;
import com.rental.model.Booking;
import com.rental.model.Review;
import com.rental.util.Constants;

import java.util.List;

public class ReviewService {
    private final ReviewDAO reviewDAO;
    private final BookingDAO bookingDAO;

    public ReviewService() {
        this.reviewDAO = new ReviewDAO();
        this.bookingDAO = new BookingDAO();
    }

    public Review submitReview(int bookingId, int userId, int vehicleId, int rating, String comment) {
        if (rating < 1 || rating > 5)
            throw new BusinessException("Rating must be between 1 and 5.");
        try {
            Booking bk = bookingDAO.getBookingById(bookingId);
            if (!bk.isCompleted())
                throw new BusinessException("You can only review completed bookings.");
            if (bk.getUserId() != userId)
                throw new BusinessException("You can only review your own bookings.");
            if (reviewDAO.hasReviewForBooking(bookingId))
                throw new BusinessException("You have already reviewed this booking.");

            Review r = new Review(bookingId, userId, vehicleId, rating, comment);
            reviewDAO.createReview(r);
            return r;
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    public List<Review> getVehicleReviews(int vehicleId) {
        try {
            return reviewDAO.getReviewsByVehicleId(vehicleId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Review> getMyReviews(int userId) {
        try {
            return reviewDAO.getReviewsByUserId(userId);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Review> getAllReviews() {
        try {
            return reviewDAO.getAllReviews();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public boolean canReview(int bookingId) {
        try {
            return !reviewDAO.hasReviewForBooking(bookingId);
        } catch (DatabaseException e) {
            return false;
        }
    }

    public double getAverageRating(int vehicleId) {
        try {
            return reviewDAO.getAverageRatingForVehicle(vehicleId);
        } catch (DatabaseException e) {
            return 0.0;
        }
    }
}
