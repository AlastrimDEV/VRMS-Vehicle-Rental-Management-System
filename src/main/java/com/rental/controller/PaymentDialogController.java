package com.rental.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class PaymentDialogController {

    @FXML
    private Label lblTotalAmount;
    @FXML
    private Label lblMethod;
    @FXML
    private TextField txtAmount;
    @FXML
    private Label lblError;

    private boolean confirmed = false;
    private double totalAmount;
    private String method;

    public void setData(double totalAmount, String method) {
        this.totalAmount = totalAmount;
        this.method = method;
        lblTotalAmount.setText(String.format("NPR %.2f", totalAmount));
        lblMethod.setText(method != null ? method : "N/A");
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public double getAmount() {
        try {
            return Double.parseDouble(txtAmount.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    @FXML
    private void handleConfirm() {
        try {
            String input = txtAmount.getText();
            if (input == null || input.isBlank()) {
                showError("Please enter the amount.");
                return;
            }
            double entered = Double.parseDouble(input);
            if (entered < totalAmount) {
                showError("Partial payment is currently not supported. Please pay full amount.");
                return;
            }
            // If entered > total, maybe warn? or accept. Let's accept exact or greater.
            confirmed = true;
            closeDialog();
        } catch (NumberFormatException e) {
            showError("Invalid amount format.");
        }
    }

    @FXML
    private void handleCancel() {
        confirmed = false;
        closeDialog();
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void closeDialog() {
        ((Stage) txtAmount.getScene().getWindow()).close();
    }
}
