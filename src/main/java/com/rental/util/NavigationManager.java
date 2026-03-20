// NavigationManager.java
package com.rental.util;

import com.rental.Main;
import com.rental.model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public final class NavigationManager {
    private NavigationManager() {
    }

    private static final String FXML = "/fxml/";
    private static final String CSS = "/styles/main.css";
    private static final String APP = "Vehicle Rental Management System";

    // ── Customer routes ───────────────────────────────────────────────────────
    public static void navigateToLogin(Stage stage) throws IOException {
        load(stage, "Login.fxml", APP + " – Login", 1024, 640, false);
    }

    public static void navigateToRegister(Stage stage) throws IOException {
        load(stage, "Register.fxml", APP + " – Register", 1024, 768, false);
    }

    public static void navigateToDashboard(Stage stage, User user) throws IOException {
        FXMLLoader loader = fxmlLoader("CustomerDashboard.fxml");
        Parent root = loader.load();
        com.rental.controller.CustomerDashboardController ctrl = loader.getController();
        ctrl.setCurrentUser(user);
        show(stage, root, APP + " – Dashboard", 1366, 850, true);
    }

    // ── Admin routes ──────────────────────────────────────────────────────────
    public static void navigateToAdminDashboard(Stage stage, User user) throws IOException {
        FXMLLoader loader = fxmlLoader("AdminDashboard.fxml");
        Parent root = loader.load();
        com.rental.controller.AdminDashboardController ctrl = loader.getController();
        ctrl.setCurrentUser(user);
        show(stage, root, APP + " – Admin Dashboard", 1400, 900, true);
    }

    // ── helpers ───────────────────────────────────────────────────────────────
    public static Stage getCurrentStage() {
        return Main.getPrimaryStage();
    }

    private static FXMLLoader fxmlLoader(String file) {
        URL url = NavigationManager.class.getResource(FXML + file);
        if (url == null)
            throw new RuntimeException("FXML not found: " + file);
        return new FXMLLoader(url);
    }

    private static void load(Stage stage, String file, String title, int w, int h, boolean resizable)
            throws IOException {
        FXMLLoader loader = fxmlLoader(file);
        show(stage, loader.load(), title, w, h, resizable);
    }

    private static void show(Stage stage, Parent root, String title, int w, int h, boolean resizable) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, w, h);
            scene.getStylesheets().add(NavigationManager.class.getResource(CSS).toExternalForm());
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
        }
        stage.setTitle(title);
        stage.setResizable(resizable);
        stage.setMinWidth(resizable ? w * 0.7 : w);
        stage.setMinHeight(resizable ? h * 0.7 : h);
        stage.show();
    }
}
