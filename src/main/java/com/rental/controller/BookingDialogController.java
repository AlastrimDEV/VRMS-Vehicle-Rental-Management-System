// BookingDialogController.java
package com.rental.controller;

import com.rental.exception.BusinessException;
import com.rental.model.*;
import com.rental.service.BookingService;
import com.rental.util.Constants;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingDialogController {

    @FXML
    private Label lblVehicleName, lblVehicleInfo, lblError;
    @FXML
    private Label lblDays, lblRate, lblTotal;
    @FXML
    private DatePicker dpStart, dpEnd;
    @FXML
    private TextArea txtNotes;
    @FXML
    private ComboBox<String> cmbPaymentMethod;

    private Vehicle vehicle;
    private User currentUser;
    private BookingService bookingService;

    public void setData(Vehicle vehicle, User user, BookingService bookingService) {
        this.vehicle = vehicle;
        this.currentUser = user;
        this.bookingService = bookingService;

        lblVehicleName.setText(vehicle.getDisplayName());
        lblVehicleInfo.setText(vehicle.getLicensePlate() + "  •  " + vehicle.getVehicleType()
                + "  •  NPR " + String.format("%.0f", vehicle.getDailyRate()) + "/day");
        lblRate.setText("NPR " + String.format("%.0f", vehicle.getDailyRate()) + " / day");

        dpStart.setValue(LocalDate.now());
        dpEnd.setValue(LocalDate.now().plusDays(1));

        cmbPaymentMethod.getItems().setAll(Constants.PaymentMethod.CASH, Constants.PaymentMethod.ONLINE);

        recalculate();

        dpStart.setOnAction(e -> recalculate());
        dpEnd.setOnAction(e -> recalculate());
    }

    private void recalculate() {
        LocalDate s = dpStart.getValue();
        LocalDate e = dpEnd.getValue();
        if (s == null || e == null || e.isBefore(s)) {
            lblDays.setText("—");
            lblTotal.setText("NPR —");
            return;
        }
        long days = ChronoUnit.DAYS.between(s, e) + 1;
        lblDays.setText(days + " day" + (days > 1 ? "s" : ""));
        lblTotal.setText("NPR " + String.format("%.2f", days * vehicle.getDailyRate()));
    }

    @FXML
    private void handleCalculate() {
        recalculate();
    }

    @FXML
    private void handleBook() {
        lblError.setVisible(false);
        LocalDate start = dpStart.getValue();
        LocalDate end = dpEnd.getValue();
        if (start == null || end == null) {
            showError("Please select both pickup and return dates.");
            return;
        }
        if (start.isBefore(LocalDate.now())) {
            showError("Pickup date cannot be in the past.");
            return;
        }
        if (end.isBefore(start)) {
            showError("Return date must be after pickup date.");
            return;
        }

        try {
            if (cmbPaymentMethod.getValue() == null) {
                showError("Please select a payment method.");
                return;
            }

            // Calculate total
            long days = ChronoUnit.DAYS.between(start, end) + 1;
            double amount = days * vehicle.getDailyRate();

            // Open Payment Dialog
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/PaymentDialog.fxml"));
            Parent root = loader.load();
            PaymentDialogController ctrl = loader.getController();
            ctrl.setData(amount, cmbPaymentMethod.getValue());

            Stage paymentStage = new Stage();
            paymentStage.initModality(Modality.APPLICATION_MODAL);
            paymentStage.initOwner(lblVehicleName.getScene().getWindow());
            paymentStage.setTitle("Payment");
            paymentStage.setScene(new Scene(root));
            paymentStage.showAndWait();

            if (!ctrl.isConfirmed())
                return;

            Booking bk = bookingService.createBooking(
                    currentUser.getUserId(), vehicle.getVehicleId(), start, end, txtNotes.getText().trim(),
                    cmbPaymentMethod.getValue());

            new Alert(Alert.AlertType.INFORMATION,
                    String.format(
                            "✅ Booking #%d confirmed!\n\nVehicle: %s\nDates: %s → %s\nTotal: NPR %.2f\n\nStatus: %s",
                            bk.getBookingId(), vehicle.getDisplayName(), start, end, bk.getTotalCost(), bk.getStatus()),
                    ButtonType.OK).showAndWait();
            closeDialog();
        } catch (BusinessException | IOException ex) {
            showError(ex.getMessage());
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
        ((Stage) lblVehicleName.getScene().getWindow()).close();
    }
}
