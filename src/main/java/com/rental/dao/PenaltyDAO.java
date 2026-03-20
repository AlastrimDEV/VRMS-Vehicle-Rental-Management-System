// PenaltyDAO.java
package com.rental.dao;

import com.rental.exception.DatabaseException;
import com.rental.model.Penalty;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PenaltyDAO extends BaseDAO {

    private static final String SELECT_WITH_DETAILS = "SELECT p.*, u.full_name, v.make, v.model, v.year " +
            "FROM penalties p " +
            "JOIN users u ON p.user_id = u.user_id " +
            "JOIN bookings b ON p.booking_id = b.booking_id " +
            "JOIN vehicles v ON b.vehicle_id = v.vehicle_id ";

    public boolean createPenalty(Penalty penalty) throws DatabaseException {
        String sql = "INSERT INTO penalties (booking_id,user_id,overdue_days,penalty_amount,status) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, penalty.getBookingId());
            s.setInt(2, penalty.getUserId());
            s.setInt(3, penalty.getOverdueDays());
            s.setDouble(4, penalty.getPenaltyAmount());
            s.setString(5, penalty.getStatus());
            if (s.executeUpdate() > 0) {
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next())
                        penalty.setPenaltyId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating penalty: " + e.getMessage(), e);
        }
        return false;
    }

    public List<Penalty> getAllPenalties() throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "ORDER BY p.created_at DESC", null);
    }

    public List<Penalty> getPenaltiesByUserId(int userId) throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE p.user_id=? ORDER BY p.created_at DESC",
                s -> s.setInt(1, userId));
    }

    public boolean hasPenaltyForBooking(int bookingId) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM penalties WHERE booking_id=?";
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

    public boolean markPaid(int penaltyId) throws DatabaseException {
        String sql = "UPDATE penalties SET status='PAID' WHERE penalty_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, penaltyId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
    }

    public double getTotalUnpaidPenalties(int userId) throws DatabaseException {
        String sql = "SELECT SUM(penalty_amount) FROM penalties WHERE user_id=? AND status='UNPAID'";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, userId);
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

    private List<Penalty> query(String sql, Binder binder) throws DatabaseException {
        List<Penalty> list = new ArrayList<>();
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

    private Penalty map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        Penalty p = new Penalty(
                rs.getInt("penalty_id"), rs.getInt("booking_id"),
                rs.getInt("user_id"), rs.getInt("overdue_days"),
                rs.getDouble("penalty_amount"), rs.getString("status"),
                ts != null ? ts.toLocalDateTime() : null);
        try {
            p.setCustomerName(rs.getString("full_name"));
        } catch (SQLException ignored) {
        }
        try {
            p.setVehicleDisplayName(rs.getInt("year") + " " + rs.getString("make") + " " + rs.getString("model"));
        } catch (SQLException ignored) {
        }
        return p;
    }
}
