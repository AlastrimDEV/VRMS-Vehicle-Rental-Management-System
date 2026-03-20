// LoginController.java
package com.rental.controller;

import com.rental.exception.BusinessException;
import com.rental.model.User;
import com.rental.service.AuthService;
import com.rental.util.Constants;
import com.rental.util.NavigationManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class LoginController {
    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private Button btnLogin;
    @FXML
    private Label lblError;
    @FXML
    private Hyperlink lnkRegister;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            User user = authService.login(username, password);
            if (user == null) {
                showError("Invalid username or password.");
                return;
            }

            Stage stage = NavigationManager.getCurrentStage();
            if (Constants.UserRole.ADMIN.equals(user.getRole())) {
                NavigationManager.navigateToAdminDashboard(stage, user);
            } else {
                NavigationManager.navigateToDashboard(stage, user);
            }
        } catch (BusinessException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Connection error: " + e.getMessage());
        }
    }

    @FXML
    private void handleRegister() {
        try {
            NavigationManager.navigateToRegister(NavigationManager.getCurrentStage());
        } catch (Exception e) {
            showError("Navigation error: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
    }
}
