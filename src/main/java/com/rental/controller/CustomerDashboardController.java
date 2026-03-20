// CustomerDashboardController.java
package com.rental.controller;

import com.rental.dao.PenaltyDAO;
import com.rental.model.*;
import com.rental.service.*;
import com.rental.util.NavigationManager;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class CustomerDashboardController {

    // ── Sidebar nav buttons ────────────────────────────────────────
    @FXML
    private Button btnNavBrowse, btnNavBookings, btnNavReviews, btnNavPenalties;
    @FXML
    private Label lblUserName, lblTopUser, lblPageTitle, lblTotalDue;

    // ── Pages ──────────────────────────────────────────────────────
    @FXML
    private VBox pageBrowse, pageBookings, pageReviews, pagePenalties;

    // ── Browse ─────────────────────────────────────────────────────
    @FXML
    private TextField txtSearch;
    @FXML
    private ComboBox<String> cmbType, cmbFuel, cmbStatus2;
    @FXML
    private FlowPane vehicleGrid;

    // ── Active bookings table ──────────────────────────────────────
    @FXML
    private TableView<Booking> tblActiveBookings;
    @FXML
    private TableColumn<Booking, String> colAB_Id, colAB_Vehicle, colAB_Start, colAB_End,
            colAB_Days, colAB_Cost, colAB_Status, colAB_Actions;

    // ── Past bookings table ────────────────────────────────────────
    @FXML
    private TableView<Booking> tblPastBookings;
    @FXML
    private TableColumn<Booking, String> colPB_Id, colPB_Vehicle, colPB_Start, colPB_End,
            colPB_Days, colPB_Cost, colPB_Status, colPB_Actions;

    // ── Reviews table ──────────────────────────────────────────────
    @FXML
    private TableView<Review> tblReviews;
    @FXML
    private TableColumn<Review, String> colR_Vehicle, colR_Rating, colR_Comment, colR_Date;

    // ── Penalties table ────────────────────────────────────────────
    @FXML
    private TableView<Penalty> tblPenalties;
    @FXML
    private TableColumn<Penalty, String> colP_Booking, colP_Vehicle, colP_Days, colP_Amount, colP_Status, colP_Date;

    // ── Services ───────────────────────────────────────────────────
    private final VehicleService vehicleService = new VehicleService();
    private final BookingService bookingService = new BookingService();
    private final ReviewService reviewService = new ReviewService();
    private final PenaltyDAO penaltyDAO = new PenaltyDAO();

    private User currentUser;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    // ── Init ───────────────────────────────────────────────────────
    public void setCurrentUser(User user) {
        this.currentUser = user;
        lblUserName.setText(user.getFullName());
        lblTopUser.setText("👤 " + user.getFullName());
        initFilters();
        initTables();
        loadVehicles();
    }

    @FXML
    public void initialize() {
    }

    // ── Navigation ─────────────────────────────────────────────────
    @FXML
    private void showBrowse() {
        switchPage(pageBrowse, "Browse Vehicles", btnNavBrowse);
        loadVehicles();
    }

    @FXML
    private void showBookings() {
        switchPage(pageBookings, "My Bookings", btnNavBookings);
        refreshBookings();
    }

    @FXML
    private void showReviews() {
        switchPage(pageReviews, "My Reviews", btnNavReviews);
        refreshReviews();
    }

    @FXML
    private void showPenalties() {
        switchPage(pagePenalties, "Penalties", btnNavPenalties);
        refreshPenalties();
    }

    private void switchPage(VBox show, String title, Button activeBtn) {
        pageBrowse.setVisible(false);
        pageBookings.setVisible(false);
        pageReviews.setVisible(false);
        pagePenalties.setVisible(false);
        show.setVisible(true);
        lblPageTitle.setText(title);
        for (Button b : new Button[] { btnNavBrowse, btnNavBookings, btnNavReviews, btnNavPenalties }) {
            b.getStyleClass().remove("active");
        }
        activeBtn.getStyleClass().add("active");
    }

    @FXML
    private void handleLogout() {
        try {
            NavigationManager.navigateToLogin(NavigationManager.getCurrentStage());
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Browse / Search ────────────────────────────────────────────
    private void initFilters() {
        cmbType.getItems().setAll("All", "Sedan", "SUV", "Truck", "Hatchback", "Van", "Motorcycle");
        cmbFuel.getItems().setAll("All", "PETROL", "DIESEL", "ELECTRIC", "HYBRID");
        cmbStatus2.getItems().setAll("All", "AVAILABLE", "RENTED", "MAINTENANCE");
        cmbType.setValue("All");
        cmbFuel.setValue("All");
        cmbStatus2.setValue("All");
    }

    @FXML
    private void handleSearch() {
        loadVehicles();
    }

    @FXML
    private void clearSearch() {
        txtSearch.clear();
        cmbType.setValue("All");
        cmbFuel.setValue("All");
        cmbStatus2.setValue("All");
        loadVehicles();
    }

    private void loadVehicles() {
        vehicleGrid.getChildren().clear();
        try {
            String keyword = txtSearch.getText();
            String type = "All".equals(cmbType.getValue()) ? null : cmbType.getValue();
            String fuel = "All".equals(cmbFuel.getValue()) ? null : cmbFuel.getValue();
            String status = "All".equals(cmbStatus2.getValue()) ? null : cmbStatus2.getValue();

            List<Vehicle> vehicles = vehicleService.searchVehicles(keyword, type, fuel, status);
            if (vehicles.isEmpty()) {
                Label empty = new Label("No vehicles found.");
                empty.setStyle("-fx-text-fill:#8B949E; -fx-font-size:14px;");
                vehicleGrid.getChildren().add(empty);
                return;
            }
            for (Vehicle v : vehicles)
                vehicleGrid.getChildren().add(buildVehicleCard(v));
        } catch (Exception e) {
            showError("Failed to load vehicles: " + e.getMessage());
        }
    }

    private VBox buildVehicleCard(Vehicle v) {
        VBox card = new VBox(10);
        card.setPrefWidth(270);
        card.setMaxWidth(270);
        card.getStyleClass().add("vehicle-card");
        card.setStyle("-fx-padding: 0 0 14 0;");

        // Image placeholder (colored bar)
        String barColor = switch (v.getStatus()) {
            case "RENTED" -> "#D62B2B";
            case "BOOKED" -> "#D29922";
            case "MAINTENANCE" -> "#E3A008";
            default -> "#1F6FEB";
        };
        Pane imageBar = new Pane();
        imageBar.setPrefHeight(120);
        imageBar.setStyle("-fx-background-color: " + barColor + "22; -fx-background-radius: 12 12 0 0;");
        Label carIcon = new Label("🚗");
        carIcon.setStyle("-fx-font-size: 52px;");
        carIcon.setLayoutX(107);
        carIcon.setLayoutY(30);
        imageBar.getChildren().add(carIcon);

        // Status badge
        Label badge = new Label(v.getStatus());
        badge.getStyleClass().add(switch (v.getStatus()) {
            case "RENTED" -> "vehicle-badge-rented";
            case "BOOKED" -> "vehicle-badge-booked";
            case "MAINTENANCE" -> "vehicle-badge-maint";
            default -> "vehicle-badge";
        });
        badge.setLayoutX(10);
        badge.setLayoutY(10);
        imageBar.getChildren().add(badge);

        // Info area
        VBox info = new VBox(6);
        info.setStyle("-fx-padding: 0 14 0 14;");

        Label title = new Label(v.getDisplayName());
        title.getStyleClass().add("vehicle-title");
        title.setWrapText(true);

        Label plate = new Label("📋 " + v.getLicensePlate() + "  •  " + v.getVehicleType());
        plate.getStyleClass().add("vehicle-subtitle");

        Label fuel = new Label("⛽ " + (v.getFuelType() != null ? v.getFuelType() : "—") +
                "  🪑 " + v.getSeats() + " seats");
        fuel.getStyleClass().add("vehicle-subtitle");

        // Stars
        double rating = v.getAverageRating();
        String stars = rating > 0
                ? "★".repeat((int) Math.round(rating)) + "☆".repeat(5 - (int) Math.round(rating))
                        + String.format(" %.1f", rating)
                : "No ratings yet";
        Label ratingLbl = new Label(stars);
        ratingLbl.setStyle("-fx-text-fill: #F0A500; -fx-font-size: 12px;");

        Label price = new Label("NPR " + String.format("%.0f", v.getDailyRate()) + " / day");
        price.getStyleClass().add("vehicle-price");

        info.getChildren().addAll(title, plate, fuel, ratingLbl, price);

        // Action button
        HBox actions = new HBox(8);
        actions.setStyle("-fx-padding: 8 14 0 14;");
        Button btnBook = new Button("Book Now");
        btnBook.setDisable(!"AVAILABLE".equals(v.getStatus()));
        btnBook.getStyleClass().add("btn-primary");
        btnBook.setDisable(!v.isAvailable());
        btnBook.setOnAction(e -> openBookingDialog(v));

        Button btnReviews = new Button("Reviews");
        btnReviews.getStyleClass().add("btn-secondary");
        btnReviews.setOnAction(e -> openReviewsDialog(v));

        actions.getChildren().addAll(btnBook, btnReviews);

        card.getChildren().addAll(imageBar, info, actions);
        card.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2 && v.isAvailable())
                openBookingDialog(v);
        });
        return card;
    }

    // ── Booking Dialog ─────────────────────────────────────────────
    private void openBookingDialog(Vehicle vehicle) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/BookingDialog.fxml"));
            Parent root = loader.load();
            BookingDialogController ctrl = loader.getController();
            ctrl.setData(vehicle, currentUser, bookingService);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(NavigationManager.getCurrentStage());
            dialog.setTitle("Book Vehicle – " + vehicle.getDisplayName());
            Scene scene = new Scene(root, 600, 550);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
            loadVehicles(); // refresh availability
        } catch (Exception e) {
            showError("Could not open booking dialog: " + e.getMessage());
        }
    }

    // ── Reviews Dialog ─────────────────────────────────────────────
    private void openReviewsDialog(Vehicle vehicle) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ReviewsDialog.fxml"));
            Parent root = loader.load();
            ReviewsDialogController ctrl = loader.getController();
            ctrl.setData(vehicle, currentUser, reviewService, bookingService);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(NavigationManager.getCurrentStage());
            dialog.setTitle("Reviews – " + vehicle.getDisplayName());
            Scene scene = new Scene(root, 600, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Could not open reviews: " + e.getMessage());
        }
    }

    // ── Tables init ─────────────────────────────────────────────────
    private void initTables() {
        // Active bookings
        colAB_Id.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getBookingId())));
        colAB_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colAB_Start.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartDate().format(FMT)));
        colAB_End.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndDate().format(FMT)));
        colAB_Days.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotalDays())));
        colAB_Cost
                .setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getTotalCost())));
        colAB_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colAB_Actions.setCellFactory(col -> new ActiveBookingActionsCell());

        // Past bookings
        colPB_Id.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getBookingId())));
        colPB_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colPB_Start.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartDate().format(FMT)));
        colPB_End.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndDate().format(FMT)));
        colPB_Days.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getTotalDays())));
        colPB_Cost
                .setCellValueFactory(c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getTotalCost())));
        colPB_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colPB_Actions.setCellFactory(col -> new PastBookingActionsCell());

        // Reviews
        colR_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colR_Rating.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStars()));
        colR_Comment.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComment()));
        colR_Date.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null
                        ? c.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))
                        : ""));

        // Penalties
        colP_Booking.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getBookingId())));
        colP_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colP_Days.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getOverdueDays())));
        colP_Amount.setCellValueFactory(
                c -> new SimpleStringProperty(String.format("%.2f", c.getValue().getPenaltyAmount())));
        colP_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colP_Date.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null
                        ? c.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                        : ""));
    }

    @FXML
    public void refreshBookings() {
        try {
            tblActiveBookings.setItems(
                    FXCollections.observableArrayList(bookingService.getMyActiveBookings(currentUser.getUserId())));
            tblPastBookings.setItems(
                    FXCollections.observableArrayList(bookingService.getMyPastBookings(currentUser.getUserId())));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void refreshReviews() {
        try {
            tblReviews.setItems(FXCollections.observableArrayList(reviewService.getMyReviews(currentUser.getUserId())));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void refreshPenalties() {
        try {
            List<Penalty> list = penaltyDAO.getPenaltiesByUserId(currentUser.getUserId());
            tblPenalties.setItems(FXCollections.observableArrayList(list));
            double total = list.stream().filter(Penalty::isUnpaid).mapToDouble(Penalty::getPenaltyAmount).sum();
            lblTotalDue.setText("Total Due: NPR " + String.format("%.2f", total));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private void showError(String msg) {
        Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait());
    }

    // ── Inner cell classes ──────────────────────────────────────────

    /** Action buttons cell for ACTIVE bookings row */
    private class ActiveBookingActionsCell extends TableCell<Booking, String> {
        private final Button btnCancel = new Button("Cancel");
        private final HBox box = new HBox(6, btnCancel);

        ActiveBookingActionsCell() {
            btnCancel.getStyleClass().add("btn-danger");
            btnCancel.setStyle("-fx-padding: 4 10;");
            btnCancel.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                TextInputDialog dlg = new TextInputDialog();
                dlg.setTitle("Cancel Booking");
                dlg.setHeaderText("Reason for cancellation:");
                dlg.setContentText("Reason:");
                dlg.showAndWait().ifPresent(reason -> {
                    try {
                        double refund = bookingService.cancelBooking(bk.getBookingId(), reason);
                        String msg = refund > 0
                                ? String.format("Booking cancelled. Refund: NPR %.2f", refund)
                                : "Booking cancelled. No refund applicable (< 24h notice).";
                        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
                        refreshBookings();
                        loadVehicles();
                    } catch (Exception ex) {
                        showError(ex.getMessage());
                    }
                });
            });
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || getIndex() >= getTableView().getItems().size()) {
                setGraphic(null);
                return;
            }
            Booking bk = getTableView().getItems().get(getIndex());
            btnCancel.setDisable(bk.isActive()); // already picked up
            setGraphic(box);
        }
    }

    /** Action buttons cell for PAST bookings row */
    private class PastBookingActionsCell extends TableCell<Booking, String> {
        private final Button btnReview = new Button("Review");
        private final Button btnInvoice = new Button("Invoice");
        private final Button btnReason = new Button("Reason");
        private final HBox box = new HBox(6, btnInvoice, btnReview, btnReason);

        PastBookingActionsCell() {
            btnReview.getStyleClass().add("btn-warning");
            btnReview.setStyle("-fx-padding: 4 10;");
            btnReview.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                if (!bk.isCompleted()) {
                    showError("Only completed bookings can be reviewed.");
                    return;
                }
                if (!reviewService.canReview(bk.getBookingId())) {
                    showError("You have already submitted a review for this booking.");
                    return;
                }
                openReviewSubmitDialog(bk);
            });
            btnInvoice.getStyleClass().add("btn-info");
            btnInvoice.setStyle("-fx-padding: 4 10;");
            btnInvoice.setOnAction(e -> openInvoiceDialog(getTableView().getItems().get(getIndex())));

            btnReason.getStyleClass().add("btn-secondary");
            btnReason.setStyle("-fx-padding: 4 10;");
            btnReason.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                if (bk.getCancellationReason() != null) {
                    new Alert(Alert.AlertType.INFORMATION, "Cancellation Reason:\n" + bk.getCancellationReason(),
                            ButtonType.OK).showAndWait();
                } else {
                    showError("No reason recorded.");
                }
            });
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || getIndex() >= getTableView().getItems().size()) {
                setGraphic(null);
                return;
            }
            Booking bk = getTableView().getItems().get(getIndex());

            // Logic:
            // Review: Only COMPLETED and not reviewed yet.
            // Invoice: Only COMPLETED.
            // Reason: Only CANCELLED.

            boolean completed = bk.isCompleted();
            boolean cancelled = bk.isCancelled();

            btnReview.setVisible(completed);
            btnReview.setManaged(completed);
            // Also enable/disable check:
            if (completed) {
                btnReview.setDisable(!reviewService.canReview(bk.getBookingId()));
            }

            btnInvoice.setVisible(completed);
            btnInvoice.setManaged(completed);

            btnReason.setVisible(cancelled);
            btnReason.setManaged(cancelled);

            setGraphic(box);
        }
    }

    private void openReviewSubmitDialog(Booking bk) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SubmitReviewDialog.fxml"));
            Parent root = loader.load();
            SubmitReviewDialogController ctrl = loader.getController();
            ctrl.setData(bk, currentUser, reviewService);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(NavigationManager.getCurrentStage());
            dialog.setTitle("Submit Review");
            Scene scene = new Scene(root, 500, 600);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setResizable(true);
            dialog.showAndWait();
            refreshReviews();
            refreshBookings();
        } catch (Exception e) {
            showError("Could not open review dialog: " + e.getMessage());
        }
    }

    private void openInvoiceDialog(Booking bk) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/InvoiceDialog.fxml"));
            Parent root = loader.load();
            InvoiceController ctrl = loader.getController();
            ctrl.setData(bk, currentUser);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(NavigationManager.getCurrentStage());
            dialog.setTitle("Invoice #" + bk.getBookingId());
            Scene scene = new Scene(root, 500, 650);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (Exception e) {
            showError("Could not open invoice: " + e.getMessage());
        }
    }
}
