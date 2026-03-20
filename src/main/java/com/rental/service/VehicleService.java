// VehicleService.java
package com.rental.service;

import com.rental.dao.ReviewDAO;
import com.rental.dao.VehicleDAO;
import com.rental.exception.BusinessException;
import com.rental.exception.DatabaseException;
import com.rental.model.Vehicle;

import java.util.List;

public class VehicleService {
    private final VehicleDAO vehicleDAO;
    private final ReviewDAO reviewDAO;

    public VehicleService() {
        this.vehicleDAO = new VehicleDAO();
        this.reviewDAO = new ReviewDAO();
    }

    public Vehicle addVehicle(Vehicle v) {
        validate(v);
        try {
            if (vehicleDAO.licensePlateExists(v.getLicensePlate()))
                throw new BusinessException("License plate already exists.");
            vehicleDAO.createVehicle(v);
            return v;
        } catch (DatabaseException e) {
            throw new BusinessException("Error adding vehicle: " + e.getMessage(), e);
        }
    }

    public boolean updateVehicle(Vehicle v) {
        validate(v);
        try {
            return vehicleDAO.updateVehicle(v);
        } catch (DatabaseException e) {
            throw new BusinessException("Error updating vehicle: " + e.getMessage(), e);
        }
    }

    public boolean deleteVehicle(int vehicleId) {
        try {
            return vehicleDAO.deleteVehicle(vehicleId);
        } catch (DatabaseException e) {
            throw new BusinessException("Error deleting vehicle: " + e.getMessage(), e);
        }
    }

    public boolean updateStatus(int vehicleId, String status) {
        try {
            return vehicleDAO.updateVehicleStatus(vehicleId, status);
        } catch (DatabaseException e) {
            throw new BusinessException("Error: " + e.getMessage(), e);
        }
    }

    public List<Vehicle> getAllVehicles() {
        try {
            return enrichWithRatings(vehicleDAO.getAllVehicles());
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Vehicle> getAvailableVehicles() {
        try {
            return enrichWithRatings(vehicleDAO.getAvailableVehicles());
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<Vehicle> searchVehicles(String keyword, String type, String fuelType, String status) {
        try {
            return enrichWithRatings(vehicleDAO.searchVehicles(keyword, type, fuelType, status));
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public Vehicle getVehicleById(int id) {
        try {
            return vehicleDAO.getVehicleById(id);
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    public List<String> getDistinctTypes() {
        try {
            return vehicleDAO.getDistinctTypes();
        } catch (DatabaseException e) {
            throw new BusinessException(e.getMessage(), e);
        }
    }

    private List<Vehicle> enrichWithRatings(List<Vehicle> vehicles) throws DatabaseException {
        for (Vehicle v : vehicles) {
            double avg = reviewDAO.getAverageRatingForVehicle(v.getVehicleId());
            v.setAverageRating(avg);
        }
        return vehicles;
    }

    private void validate(Vehicle v) {
        if (v.getMake() == null || v.getMake().isBlank())
            throw new BusinessException("Make is required.");
        if (v.getModel() == null || v.getModel().isBlank())
            throw new BusinessException("Model is required.");
        if (v.getLicensePlate() == null || v.getLicensePlate().isBlank())
            throw new BusinessException("License plate is required.");
        if (v.getDailyRate() <= 0)
            throw new BusinessException("Daily rate must be positive.");
        if (v.getYear() < 1990 || v.getYear() > 2026)
            throw new BusinessException("Year must be between 1990 and 2026.");
    }
}
