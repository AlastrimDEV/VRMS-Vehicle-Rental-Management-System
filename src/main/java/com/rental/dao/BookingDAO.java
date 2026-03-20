// BookingDAO.java
package com.rental.dao;

import com.rental.exception.DatabaseException;
import com.rental.exception.EntityNotFoundException;
import com.rental.model.Booking;
import com.rental.util.Constants;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO extends BaseDAO {

    private static final String SELECT_WITH_DETAILS = "SELECT b.*, v.make, v.model, v.year, v.license_plate, v.penalty_per_day, u.full_name "
            +
            "FROM bookings b " +
            "JOIN vehicles v ON b.vehicle_id = v.vehicle_id " +
            "JOIN users u ON b.user_id = u.user_id ";

    public boolean createBooking(Booking bk) throws DatabaseException {
        String sql = "INSERT INTO bookings (user_id,vehicle_id,start_date,end_date,total_days,total_cost,status,notes) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, bk.getUserId());
            s.setInt(2, bk.getVehicleId());
            s.setDate(3, Date.valueOf(bk.getStartDate()));
            s.setDate(4, Date.valueOf(bk.getEndDate()));
            s.setInt(5, bk.getTotalDays());
            s.setDouble(6, bk.getTotalCost());
            s.setString(7, bk.getStatus());
            s.setString(8, bk.getNotes());
            if (s.executeUpdate() > 0) {
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next())
                        bk.setBookingId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating booking: " + e.getMessage(), e);
        }
        return false;
    }

    public Booking getBookingById(int id) throws DatabaseException, EntityNotFoundException {
        String sql = SELECT_WITH_DETAILS + "WHERE b.booking_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, id);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return mapWithDetails(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        throw new EntityNotFoundException("Booking", id);
    }

    public List<Booking> getAllBookings() throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "ORDER BY b.created_at DESC", null);
    }

    public List<Booking> getBookingsByUserId(int userId) throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE b.user_id=? ORDER BY b.created_at DESC",
                s -> s.setInt(1, userId));
    }

    public List<Booking> getActiveBookingsByUserId(int userId) throws DatabaseException {
        return query(
                SELECT_WITH_DETAILS
                        + "WHERE b.user_id=? AND b.status IN ('PENDING','CONFIRMED','ACTIVE') ORDER BY b.start_date",
                s -> s.setInt(1, userId));
    }

    public List<Booking> getPastBookingsByUserId(int userId) throws DatabaseException {
        return query(
                SELECT_WITH_DETAILS
                        + "WHERE b.user_id=? AND b.status IN ('COMPLETED','CANCELLED') ORDER BY b.created_at DESC",
                s -> s.setInt(1, userId));
    }

    public List<Booking> getBookingsByStatus(String status) throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE b.status=? ORDER BY b.created_at DESC",
                s -> s.setString(1, status));
    }

    public List<Booking> getOverdueBookings() throws DatabaseException {
        return query(SELECT_WITH_DETAILS + "WHERE b.status='ACTIVE' AND b.end_date < CURDATE() ORDER BY b.end_date",
                null);
    }

    public boolean isVehicleAvailable(int vehicleId, LocalDate start, LocalDate end) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE vehicle_id=? AND status IN (?,?,?) " +
                "AND NOT (end_date < ? OR start_date > ?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, vehicleId);
            s.setString(2, Constants.BookingStatus.PENDING);
            s.setString(3, Constants.BookingStatus.CONFIRMED);
            s.setString(4, Constants.BookingStatus.ACTIVE);
            s.setDate(5, Date.valueOf(start));
            s.setDate(6, Date.valueOf(end));
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error checking availability: " + e.getMessage(), e);
        }
        return false;
    }

    public boolean updateBooking(Booking bk) throws DatabaseException {
        String sql = "UPDATE bookings SET user_id=?,vehicle_id=?,start_date=?,end_date=?,total_days=?,total_cost=?,status=?,pickup_date=?,dropoff_date=?,notes=?,cancellation_reason=? WHERE booking_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, bk.getUserId());
            s.setInt(2, bk.getVehicleId());
            s.setDate(3, Date.valueOf(bk.getStartDate()));
            s.setDate(4, Date.valueOf(bk.getEndDate()));
            s.setInt(5, bk.getTotalDays());
            s.setDouble(6, bk.getTotalCost());
            s.setString(7, bk.getStatus());
            s.setTimestamp(8, bk.getPickupDate() != null ? Timestamp.valueOf(bk.getPickupDate()) : null);
            s.setTimestamp(9, bk.getDropoffDate() != null ? Timestamp.valueOf(bk.getDropoffDate()) : null);
            s.setString(10, bk.getNotes());
            s.setString(11, bk.getCancellationReason());
            s.setInt(12, bk.getBookingId());
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating booking: " + e.getMessage(), e);
        }
    }

    public boolean updateBookingStatus(int bookingId, String status) throws DatabaseException {
        try (PreparedStatement s = getConnection()
                .prepareStatement("UPDATE bookings SET status=? WHERE booking_id=?")) {
            s.setString(1, status);
            s.setInt(2, bookingId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
    }

    public boolean deleteBooking(int bookingId) throws DatabaseException {
        try (PreparedStatement s = getConnection().prepareStatement("DELETE FROM bookings WHERE booking_id=?")) {
            s.setInt(1, bookingId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
    }

    // ── analytics ─────────────────────────────────────────────────────────────
    public int getTotalBookingCount() throws DatabaseException {
        return count("SELECT COUNT(*) FROM bookings");
    }

    public int getBookingCountByStatus(String status) throws DatabaseException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE status=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setString(1, status);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return 0;
    }

    private int count(String sql) throws DatabaseException {
        try (PreparedStatement s = getConnection().prepareStatement(sql);
                ResultSet rs = s.executeQuery()) {
            if (rs.next())
                return rs.getInt(1);
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return 0;
    }

    // ── private helpers ───────────────────────────────────────────────────────
    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement s) throws SQLException;
    }

    private List<Booking> query(String sql, Binder binder) throws DatabaseException {
        List<Booking> list = new ArrayList<>();
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            if (binder != null)
                binder.bind(s);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    list.add(mapWithDetails(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Query error: " + e.getMessage(), e);
        }
        return list;
    }

    private Booking mapWithDetails(ResultSet rs) throws SQLException {
        Timestamp createdTs = rs.getTimestamp("created_at");
        Timestamp pickupTs = rs.getTimestamp("pickup_date");
        Timestamp dropoffTs = rs.getTimestamp("dropoff_date");

        Booking bk = new Booking(
                rs.getInt("booking_id"), rs.getInt("user_id"), rs.getInt("vehicle_id"),
                rs.getDate("start_date").toLocalDate(), rs.getDate("end_date").toLocalDate(),
                rs.getInt("total_days"), rs.getDouble("total_cost"), rs.getString("status"),
                pickupTs != null ? pickupTs.toLocalDateTime() : null,
                dropoffTs != null ? dropoffTs.toLocalDateTime() : null,
                rs.getString("notes"), rs.getString("cancellation_reason"),
                createdTs != null ? createdTs.toLocalDateTime() : null);

        // Enrich with joined columns (may not be present in all queries)
        try {
            bk.setVehicleDisplayName(rs.getInt("year") + " " + rs.getString("make") + " " + rs.getString("model"));
            bk.setVehicleLicensePlate(rs.getString("license_plate"));
            bk.setPenaltyPerDay(rs.getDouble("penalty_per_day"));
            bk.setCustomerName(rs.getString("full_name"));
        } catch (SQLException ignored) {
        }

        return bk;
    }
}
