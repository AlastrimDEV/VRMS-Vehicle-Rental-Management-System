// RegisterController.java
package com.rental.controller;

import com.rental.exception.BusinessException;
import com.rental.service.AuthService;
import com.rental.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {
    @FXML
    private TextField txtFullName;
    @FXML
    private TextField txtUsername;
    @FXML
    private TextField txtEmail;
    @FXML
    private TextField txtPhone;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private PasswordField txtConfirmPassword;
    @FXML
    private Label lblError;
    @FXML
    private Label lblSuccess;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleRegister() {
        clearMessages();
        String fullName = txtFullName.getText().trim();
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String password = txtPassword.getText();
        String confirm = txtConfirmPassword.getText();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showError("All fields except phone are required.");
            return;
        }
        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return;
        }

        try {
            authService.registerCustomer(username, password, email, fullName, phone);
            showSuccess("Account created! Redirecting to login…");
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        try {
                            NavigationManager.navigateToLogin(NavigationManager.getCurrentStage());
                        } catch (Exception ex) {
                            showError(ex.getMessage());
                        }
                    });
                } catch (InterruptedException ignored) {
                }
            }).start();
        } catch (BusinessException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        try {
            NavigationManager.navigateToLogin(NavigationManager.getCurrentStage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblSuccess.setVisible(false);
    }

    private void showSuccess(String msg) {
        lblSuccess.setText(msg);
        lblSuccess.setVisible(true);
        lblError.setVisible(false);
    }

    private void clearMessages() {
        lblError.setVisible(false);
        lblSuccess.setVisible(false);
    }
}
