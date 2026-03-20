// PaymentDAO.java
package com.rental.dao;

import com.rental.exception.DatabaseException;
import com.rental.model.Payment;
import com.rental.util.Constants;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PaymentDAO extends BaseDAO {

    public boolean createPayment(Payment payment) throws DatabaseException {
        String sql = "INSERT INTO payments (booking_id,amount,payment_method,payment_status,transaction_id) VALUES (?,?,?,?,?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            s.setInt(1, payment.getBookingId());
            s.setDouble(2, payment.getAmount());
            s.setString(3, payment.getPaymentMethod());
            s.setString(4, payment.getPaymentStatus());
            s.setString(5, payment.getTransactionId());
            if (s.executeUpdate() > 0) {
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next())
                        payment.setPaymentId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating payment: " + e.getMessage(), e);
        }
        return false;
    }

    public Payment getPaymentByBookingId(int bookingId) throws DatabaseException {
        String sql = "SELECT * FROM payments WHERE booking_id=? ORDER BY payment_date DESC LIMIT 1";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, bookingId);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return map(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Payment> getAllPayments() throws DatabaseException {
        List<Payment> list = new ArrayList<>();
        // Exclude payments for cancelled bookings
        String sql = "SELECT p.* FROM payments p " +
                "JOIN bookings b ON p.booking_id = b.booking_id " +
                "WHERE b.status != 'CANCELLED' " +
                "ORDER BY p.payment_date DESC";
        try (PreparedStatement s = getConnection().prepareStatement(sql);
                ResultSet rs = s.executeQuery()) {
            while (rs.next())
                list.add(map(rs));
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updatePaymentStatus(int paymentId, String status) throws DatabaseException {
        try (PreparedStatement s = getConnection()
                .prepareStatement("UPDATE payments SET payment_status=? WHERE payment_id=?")) {
            s.setString(1, status);
            s.setInt(2, paymentId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
    }

    public Payment getPaymentById(int paymentId) throws DatabaseException {
        String sql = "SELECT * FROM payments WHERE payment_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, paymentId);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return map(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return null;
    }

    public List<Payment> getPaymentsByBookingId(int bookingId) throws DatabaseException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT * FROM payments WHERE booking_id=? ORDER BY payment_date DESC";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setInt(1, bookingId);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    list.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return list;
    }

    public boolean updatePaymentStatusAndTransaction(int paymentId, String status, String txnId)
            throws DatabaseException {
        String sql = "UPDATE payments SET payment_status=?, transaction_id=? WHERE payment_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setString(1, status);
            s.setString(2, txnId);
            s.setInt(3, paymentId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
    }

    // ── Revenue ───────────────────────────────────────────────────────────────
    public double getTotalRevenue() throws DatabaseException {
        return sumRevenue("SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status=?",
                Constants.PaymentStatus.COMPLETED);
    }

    public double getDailyRevenue() throws DatabaseException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status=? AND DATE(payment_date)=CURDATE()";
        return sumRevenue(sql, Constants.PaymentStatus.COMPLETED);
    }

    public double getMonthlyRevenue() throws DatabaseException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status=? AND MONTH(payment_date)=MONTH(NOW()) AND YEAR(payment_date)=YEAR(NOW())";
        return sumRevenue(sql, Constants.PaymentStatus.COMPLETED);
    }

    public double getYearlyRevenue() throws DatabaseException {
        String sql = "SELECT COALESCE(SUM(amount),0) FROM payments WHERE payment_status=? AND YEAR(payment_date)=YEAR(NOW())";
        return sumRevenue(sql, Constants.PaymentStatus.COMPLETED);
    }

    /** Returns last 12 months revenue as {Month-Year -> amount} */
    public Map<String, Double> getMonthlyRevenueChart() throws DatabaseException {
        String sql = "SELECT DATE_FORMAT(payment_date,'%b %Y') AS mon, COALESCE(SUM(amount),0) AS rev " +
                "FROM payments WHERE payment_status=? AND payment_date >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
                "GROUP BY DATE_FORMAT(payment_date,'%Y-%m') ORDER BY MIN(payment_date)";
        Map<String, Double> result = new LinkedHashMap<>();
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setString(1, Constants.PaymentStatus.COMPLETED);
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    result.put(rs.getString("mon"), rs.getDouble("rev"));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return result;
    }

    private double sumRevenue(String sql, String status) throws DatabaseException {
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            s.setString(1, status);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getDouble(1);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return 0.0;
    }

    private Payment map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("payment_date");
        return new Payment(
                rs.getInt("payment_id"), rs.getInt("booking_id"),
                rs.getDouble("amount"), rs.getString("payment_method"),
                rs.getString("payment_status"), rs.getString("transaction_id"),
                ts != null ? ts.toLocalDateTime() : null);
    }
}
