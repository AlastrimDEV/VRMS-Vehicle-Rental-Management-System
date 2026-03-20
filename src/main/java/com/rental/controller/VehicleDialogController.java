// VehicleDialogController.java
package com.rental.controller;

import com.rental.exception.BusinessException;
import com.rental.model.Vehicle;
import com.rental.service.VehicleService;
import com.rental.util.Constants;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class VehicleDialogController {
    @FXML
    private Label lblTitle, lblError;
    @FXML
    private TextField txtMake, txtModel, txtYear, txtColor, txtPlate,
            txtBrand, txtRate, txtPenalty, txtSeats;
    @FXML
    private ComboBox<String> cmbType, cmbFuel, cmbStatus;
    @FXML
    private Button btnSave;

    private Vehicle existing;
    private VehicleService vehicleService;

    @FXML
    public void initialize() {
        cmbType.getItems().setAll("Sedan", "SUV", "Truck", "Hatchback", "Van", "Motorcycle", "Bus", "Other");
        cmbFuel.getItems().setAll("PETROL", "DIESEL", "ELECTRIC", "HYBRID");
        cmbStatus.getItems().setAll(
                Constants.VehicleStatus.AVAILABLE,
                Constants.VehicleStatus.RENTED,
                Constants.VehicleStatus.MAINTENANCE);
        cmbType.setValue("Sedan");
        cmbFuel.setValue("PETROL");
        cmbStatus.setValue(Constants.VehicleStatus.AVAILABLE);
    }

    public void setData(Vehicle vehicle, VehicleService service) {
        this.vehicleService = service;
        this.existing = vehicle;

        if (vehicle != null) {
            lblTitle.setText("Edit Vehicle");
            btnSave.setText("Update Vehicle");
            txtMake.setText(vehicle.getMake());
            txtModel.setText(vehicle.getModel());
            txtYear.setText(String.valueOf(vehicle.getYear()));
            txtColor.setText(vehicle.getColor());
            txtPlate.setText(vehicle.getLicensePlate());
            txtBrand.setText(vehicle.getBrand());
            txtRate.setText(String.valueOf(vehicle.getDailyRate()));
            txtPenalty.setText(String.valueOf(vehicle.getPenaltyPerDay()));
            txtSeats.setText(String.valueOf(vehicle.getSeats()));
            cmbType.setValue(vehicle.getVehicleType());
            cmbFuel.setValue(vehicle.getFuelType() != null ? vehicle.getFuelType() : "PETROL");
            cmbStatus.setValue(vehicle.getStatus());
        }
    }

    @FXML
    private void handleSave() {
        lblError.setVisible(false);

        String make = txtMake.getText().trim();
        String model = txtModel.getText().trim();
        String yearStr = txtYear.getText().trim();
        String plate = txtPlate.getText().trim();
        String rateStr = txtRate.getText().trim();
        String penStr = txtPenalty.getText().trim();

        if (make.isEmpty() || model.isEmpty() || yearStr.isEmpty() || plate.isEmpty() || rateStr.isEmpty()) {
            showError("Please fill in all required fields (*).");
            return;
        }

        int year;
        double rate, penalty;
        int seats;
        try {
            year = Integer.parseInt(yearStr);
        } catch (NumberFormatException e) {
            showError("Year must be a number.");
            return;
        }
        try {
            rate = Double.parseDouble(rateStr);
        } catch (NumberFormatException e) {
            showError("Daily rate must be a number.");
            return;
        }
        try {
            penalty = penStr.isEmpty() ? 0 : Double.parseDouble(penStr);
        } catch (NumberFormatException e) {
            showError("Penalty must be a number.");
            return;
        }
        try {
            seats = txtSeats.getText().trim().isEmpty() ? 5 : Integer.parseInt(txtSeats.getText().trim());
        } catch (NumberFormatException e) {
            seats = 5;
        }

        try {
            if (existing == null) {
                // ADD
                Vehicle v = new Vehicle(make, model, year, txtColor.getText().trim(), plate,
                        rate, cmbType.getValue());
                v.setBrand(txtBrand.getText().trim());
                v.setFuelType(cmbFuel.getValue());
                v.setSeats(seats);
                v.setPenaltyPerDay(penalty);
                vehicleService.addVehicle(v);
                new Alert(Alert.AlertType.INFORMATION, "Vehicle added successfully!", ButtonType.OK).showAndWait();
            } else {
                // EDIT
                existing.setMake(make);
                existing.setModel(model);
                existing.setYear(year);
                existing.setColor(txtColor.getText().trim());
                existing.setLicensePlate(plate);
                existing.setBrand(txtBrand.getText().trim());
                existing.setDailyRate(rate);
                existing.setPenaltyPerDay(penalty);
                existing.setSeats(seats);
                existing.setVehicleType(cmbType.getValue());
                existing.setFuelType(cmbFuel.getValue());
                // Check if status is being changed from RENTED manually
                if (Constants.VehicleStatus.RENTED.equals(existing.getStatus()) &&
                        !Constants.VehicleStatus.RENTED.equals(cmbStatus.getValue())) {
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                            "Vehicle is currently RENTED.\nChanging status to " + cmbStatus.getValue()
                                    + " might affect active bookings.\nDo you want to proceed?",
                            ButtonType.YES, ButtonType.NO);
                    alert.showAndWait();
                    if (alert.getResult() == ButtonType.NO)
                        return;
                }
                existing.setStatus(cmbStatus.getValue());
                vehicleService.updateVehicle(existing);
                new Alert(Alert.AlertType.INFORMATION, "Vehicle updated successfully!", ButtonType.OK).showAndWait();
            }
            closeDialog();
        } catch (BusinessException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
    }

    private void closeDialog() {
        ((Stage) txtMake.getScene().getWindow()).close();
    }
}
