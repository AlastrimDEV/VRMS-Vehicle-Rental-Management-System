// InvoiceController.java
package com.rental.controller;

import com.rental.model.Booking;
import com.rental.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class InvoiceController {

    @FXML
    private Label lblInvoiceId, lblDate, lblCustomer, lblVehicle, lblPeriod, lblDuration, lblRate, lblTotal, lblStatus;

    public void setData(Booking bk, User user) {
        if (bk == null)
            return;

        lblInvoiceId.setText("INV-" + String.format("%06d", bk.getBookingId()));
        lblDate.setText(java.time.LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));

        String customerName = bk.getCustomerName();
        if (customerName == null || customerName.isEmpty()) {
            customerName = user.getFullName(); // Fallback if not joined
        }
        lblCustomer.setText(customerName);

        lblVehicle.setText(bk.getVehicleDisplayName());
        lblPeriod.setText(bk.getStartDate().format(DateTimeFormatter.ofPattern("MMM dd")) + " → " +
                bk.getEndDate().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        lblDuration.setText(bk.getTotalDays() + " days");

        double rate = (bk.getTotalDays() > 0) ? bk.getTotalCost() / bk.getTotalDays() : 0;
        lblRate.setText("NPR " + String.format("%.2f", rate) + " / day");
        lblTotal.setText("NPR " + String.format("%.2f", bk.getTotalCost()));
        lblStatus.setText(bk.getStatus()); // e.g. COMPLETED, ACTIVE

        // Color status
        String status = bk.getStatus();
        String color = "#8B949E";
        if ("COMPLETED".equalsIgnoreCase(status) || "PAID".equalsIgnoreCase(status))
            color = "#2DA44E";
        else if ("PENDING".equalsIgnoreCase(status))
            color = "#E3A008";
        else if ("CANCELLED".equalsIgnoreCase(status))
            color = "#D62B2B";

        lblStatus.setStyle("-fx-text-fill:" + color + "; -fx-font-weight:bold; -fx-border-color:" + color
                + "; -fx-border-radius:4; -fx-padding:2 8;");
    }

    @FXML
    private void handleClose() {
        ((Stage) lblInvoiceId.getScene().getWindow()).close();
    }

    @FXML
    private void handlePrint() {
        new Alert(Alert.AlertType.INFORMATION, "Sent to printer.").showAndWait();
    }
}
