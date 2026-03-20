// VehicleDAO.java
package com.rental.dao;

import com.rental.exception.DatabaseException;
import com.rental.exception.EntityNotFoundException;
import com.rental.model.Vehicle;
import com.rental.util.Constants;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO extends BaseDAO {

    private static final String S_COLS = "vehicle_id, make, model, year, color, license_plate, daily_rate, penalty_per_day, "
            +
            "CASE " +
            "  WHEN (SELECT COUNT(*) FROM bookings b WHERE b.vehicle_id = vehicles.vehicle_id AND b.status = 'PENDING') > 0 THEN 'BOOKED' "
            +
            "  WHEN (SELECT COUNT(*) FROM bookings b WHERE b.vehicle_id = vehicles.vehicle_id AND b.status IN ('CONFIRMED','ACTIVE')) > 0 THEN 'RENTED' "
            +
            "  ELSE status " +
            "END as status, " +
            "vehicle_type, brand, fuel_type, seats, description, image_url, created_at";

    public boolean createVehicle(Vehicle v) throws DatabaseException {
        String sql = "INSERT INTO vehicles (make,model,year,color,license_plate,daily_rate,penalty_per_day,status,vehicle_type,brand,fuel_type,seats,description,image_url) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement s = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(s, v);
            if (s.executeUpdate() > 0) {
                try (ResultSet rs = s.getGeneratedKeys()) {
                    if (rs.next())
                        v.setVehicleId(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error creating vehicle: " + e.getMessage(), e);
        }
        return false;
    }

    public Vehicle getVehicleById(int id) throws DatabaseException, EntityNotFoundException {
        try (PreparedStatement s = getConnection().prepareStatement("SELECT * FROM vehicles WHERE vehicle_id=?")) {
            s.setInt(1, id);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return map(rs);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        throw new EntityNotFoundException("Vehicle", id);
    }

    public List<Vehicle> getAllVehicles() throws DatabaseException {
        return query("SELECT " + S_COLS + " FROM vehicles ORDER BY created_at DESC", null);
    }

    public List<Vehicle> getAvailableVehicles() throws DatabaseException {
        return query("SELECT * FROM vehicles WHERE status=? ORDER BY make",
                p -> p.setString(1, Constants.VehicleStatus.AVAILABLE));
    }

    public List<Vehicle> getVehiclesByType(String type) throws DatabaseException {
        return query("SELECT * FROM vehicles WHERE vehicle_type=? ORDER BY make", p -> p.setString(1, type));
    }

    public List<Vehicle> getVehiclesByStatus(String status) throws DatabaseException {
        return query("SELECT * FROM vehicles WHERE status=? ORDER BY make", p -> p.setString(1, status));
    }

    public List<Vehicle> searchVehicles(String keyword, String type, String fuelType, String status)
            throws DatabaseException {
        StringBuilder sql = new StringBuilder("SELECT " + S_COLS + " FROM vehicles WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (make LIKE ? OR model LIKE ? OR brand LIKE ?)");
            String k = "%" + keyword + "%";
            params.add(k);
            params.add(k);
            params.add(k);
        }
        if (type != null && !type.isBlank() && !type.equals("All")) {
            sql.append(" AND vehicle_type=?");
            params.add(type);
        }
        if (fuelType != null && !fuelType.isBlank() && !fuelType.equals("All")) {
            sql.append(" AND fuel_type=?");
            params.add(fuelType);
        }
        if (status != null && !status.isBlank() && !status.equals("All")) {
            sql.append(" AND status=?");
            params.add(status);
        }
        sql.append(" ORDER BY make");
        List<Vehicle> result = new ArrayList<>();
        try (PreparedStatement stmt = getConnection().prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++)
                stmt.setObject(i + 1, params.get(i));
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next())
                    result.add(map(rs));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Search error: " + e.getMessage(), e);
        }
        return result;
    }

    public boolean updateVehicle(Vehicle v) throws DatabaseException {
        String sql = "UPDATE vehicles SET make=?,model=?,year=?,color=?,license_plate=?,daily_rate=?,penalty_per_day=?,status=?,vehicle_type=?,brand=?,fuel_type=?,seats=?,description=?,image_url=? WHERE vehicle_id=?";
        try (PreparedStatement s = getConnection().prepareStatement(sql)) {
            bind(s, v);
            s.setInt(15, v.getVehicleId());
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating vehicle: " + e.getMessage(), e);
        }
    }

    public boolean updateVehicleStatus(int vehicleId, String status) throws DatabaseException {
        try (PreparedStatement s = getConnection()
                .prepareStatement("UPDATE vehicles SET status=? WHERE vehicle_id=?")) {
            s.setString(1, status);
            s.setInt(2, vehicleId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error updating status: " + e.getMessage(), e);
        }
    }

    public boolean deleteVehicle(int vehicleId) throws DatabaseException {
        try (PreparedStatement s = getConnection().prepareStatement("DELETE FROM vehicles WHERE vehicle_id=?")) {
            s.setInt(1, vehicleId);
            return s.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Error deleting vehicle: " + e.getMessage(), e);
        }
    }

    public boolean licensePlateExists(String plate) throws DatabaseException {
        try (PreparedStatement s = getConnection()
                .prepareStatement("SELECT COUNT(*) FROM vehicles WHERE license_plate=?")) {
            s.setString(1, plate);
            try (ResultSet rs = s.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return false;
    }

    public List<String> getDistinctTypes() throws DatabaseException {
        List<String> types = new ArrayList<>();
        try (PreparedStatement s = getConnection()
                .prepareStatement("SELECT DISTINCT vehicle_type FROM vehicles ORDER BY vehicle_type")) {
            try (ResultSet rs = s.executeQuery()) {
                while (rs.next())
                    types.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error: " + e.getMessage(), e);
        }
        return types;
    }

    public double getAverageRating(int vehicleId) throws DatabaseException {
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

    // ── private helpers ───────────────────────────────────────────────────────
    @FunctionalInterface
    interface Binder {
        void bind(PreparedStatement s) throws SQLException;
    }

    private List<Vehicle> query(String sql, Binder binder) throws DatabaseException {
        List<Vehicle> list = new ArrayList<>();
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

    private void bind(PreparedStatement s, Vehicle v) throws SQLException {
        s.setString(1, v.getMake());
        s.setString(2, v.getModel());
        s.setInt(3, v.getYear());
        s.setString(4, v.getColor());
        s.setString(5, v.getLicensePlate());
        s.setDouble(6, v.getDailyRate());
        s.setDouble(7, v.getPenaltyPerDay());
        s.setString(8, v.getStatus());
        s.setString(9, v.getVehicleType());
        s.setString(10, v.getBrand());
        s.setString(11, v.getFuelType());
        s.setInt(12, v.getSeats());
        s.setString(13, v.getDescription());
        s.setString(14, v.getImageUrl());
    }

    private Vehicle map(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Vehicle(
                rs.getInt("vehicle_id"),
                rs.getString("make"), rs.getString("model"),
                rs.getInt("year"), rs.getString("color"),
                rs.getString("license_plate"),
                rs.getDouble("daily_rate"), rs.getDouble("penalty_per_day"),
                rs.getString("status"), rs.getString("vehicle_type"),
                rs.getString("brand"), rs.getString("fuel_type"),
                rs.getInt("seats"), rs.getString("description"),
                rs.getString("image_url"),
                ts != null ? ts.toLocalDateTime() : null);
    }
}
