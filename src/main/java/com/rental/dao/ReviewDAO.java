// ReviewDAO.java
package com.rental.dao;

import com.rental.exception.DatabaseException;
import com.rental.model.Review;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO extends BaseDAO {

    private static final String SELECT_WITH_DETAILS = "SELECT r.*, u.full_name, v.make, v.model, v.year " +
            "FROM reviews r " +
            "JOIN users u ON r.user_id = u.user_id " +
            "JOIN vehicles v ON r.vehicle_id = v.vehicle_id ";

    public boolean createReview(Review review) throws DatabaseException {
        String sql = "INSERT INTO reviews (booking_id,user_id,vehicle_id,rating,comment) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, review.getBookingId());
            s.setInt(2, review.getUserId());
            s.setInt(3, review.getVehicleId());
            s.setInt(4, review.getRating());
            s.setString(5, review.getComment());
            if (s.executeUpdate() > 0) {
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next())
                        review.setReviewId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating review: " + e.getMessage(), e);
        }
        return false;
    }

    public List<Review> getAllReviews() throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "ORDER BY r.created_at DESC", null);
    }

    public List<Review> getReviewsByVehicleId(int vehicleId) throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE r.vehicle_id=? ORDER BY r.created_at DESC",
                s -> s.setInt(1, vehicleId));
    }

    public List<Review> getReviewsByUserId(int userId) throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE r.user_id=? ORDER BY r.created_at DESC",
                s -> s.setInt(1, userId));
    }

    public boolean hasReviewForBooking(int bookingId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM reviews WHERE booking_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, bookingId);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return false;
    }

    public double getAverageRatingForVehicle(int vehicleId) throws DatabaseException {
        String sql = "SELECT AVG(rating) FROM reviews WHERE vehicle_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, vehicleId);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return 0.0;
    }

    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement s) throws SQLException;
    }

    private List<Review> query(String sql, Binder binder) throws DatabaseException {
        List<Review> list = new ArrayList<>();
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            if (binder != null)
                binder.bind(s);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Query error: " + e.getMessage(), e);
        }
        return list;
    }

    private Review map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        Review r = new Review(
                rs.getInt("review_id"), rs.getInt("booking_id"),
                rs.getInt("user_id"), rs.getInt("vehicle_id"),
                rs.getInt("rating"), rs.getString("comment"),
                ts != null ? ts.toLocalDateTime() : null);
        try {
            r.setCustomerName(rs.getString("full_name"));
        } catch (SQLException ignored) {
        }
        try {
            r.setVehicleDisplayName(rs.getInt("year") + " " + rs.getString("make") + " " + rs.getString("model"));
        } catch (SQLException ignored) {
        }
        return r;
    }
}
