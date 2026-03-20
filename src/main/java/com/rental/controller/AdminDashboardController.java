// AdminDashboardController.java
package com.rental.controller;

import com.rental.dao.PenaltyDAO;
import com.rental.dao.UserDAO;
import com.rental.exception.BusinessException;
import com.rental.model.*;
import com.rental.service.*;
import com.rental.util.Constants;
import com.rental.util.NavigationManager;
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

public class AdminDashboardController {

    // ── sidebar nav ─────────────────────────────────────────────────
    @FXML
    private Button btnNavOverview, btnNavVehicles, btnNavBookings,
            btnNavPayments, btnNavPenalties, btnNavReviews, btnNavCustomers;
    @FXML
    private Label lblAdminName, lblTopUser, lblPageTitle;

    // ── pages ────────────────────────────────────────────────────────
    @FXML
    private ScrollPane pageOverview;
    @FXML
    private VBox pageVehicles, pageBookings, pagePayments,
            pagePenalties, pageReviews, pageCustomers;

    // ── overview stats ────────────────────────────────────────────────
    @FXML
    private Label statTotalBookings, statRevenue, statAvailVehicles,
            statOverdue, statDaily, statMonthly, statYearly, statPending;
    @FXML
    private TableView<Booking> tblRecentBookings;
    @FXML
    private TableColumn<Booking, String> colRB_Id, colRB_Customer, colRB_Vehicle,
            colRB_Dates, colRB_Cost, colRB_Status, colRB_Actions;

    // ── vehicles ─────────────────────────────────────────────────────
    @FXML
    private TextField txtVSearch;
    @FXML
    private ComboBox<String> cmbVStatus;
    @FXML
    private TableView<Vehicle> tblVehicles;
    @FXML
    private TableColumn<Vehicle, String> colV_Id, colV_Name, colV_Plate, colV_Type,
            colV_Fuel, colV_Rate, colV_Penalty, colV_Status, colV_Actions;

    // ── bookings ─────────────────────────────────────────────────────
    @FXML
    private ComboBox<String> cmbBStatus;
    @FXML
    private TableView<Booking> tblBookings;
    @FXML
    private TableColumn<Booking, String> colB_Id, colB_Customer, colB_Vehicle,
            colB_Start, colB_End, colB_Days, colB_Cost, colB_Status, colB_Actions;

    // ── payments ──────────────────────────────────────────────────────
    @FXML
    private TableView<Payment> tblPayments;
    @FXML
    private TableColumn<Payment, String> colPay_Id, colPay_Booking, colPay_Amount,
            colPay_Method, colPay_Status, colPay_Txn, colPay_Date;

    // ── penalties admin ───────────────────────────────────────────────
    @FXML
    private TableView<Penalty> tblAdminPenalties;
    @FXML
    private TableColumn<Penalty, String> colAP_Id, colAP_Customer, colAP_Vehicle,
            colAP_Booking, colAP_Days, colAP_Amount, colAP_Status, colAP_Actions;

    // ── reviews admin ─────────────────────────────────────────────────
    @FXML
    private TableView<Review> tblAdminReviews;
    @FXML
    private TableColumn<Review, String> colAR_Customer, colAR_Vehicle, colAR_Rating,
            colAR_Comment, colAR_Date;

    // ── customers ─────────────────────────────────────────────────────
    @FXML
    private TableView<User> tblCustomers;
    @FXML
    private TableColumn<User, String> colC_Id, colC_Name, colC_Username,
            colC_Email, colC_Phone, colC_Joined;

    // ── services ──────────────────────────────────────────────────────
    private final VehicleService vehicleService = new VehicleService();
    private final BookingService bookingService = new BookingService();
    private final PaymentService paymentService = new PaymentService();
    private final ReviewService reviewService = new ReviewService();
    private final PenaltyDAO penaltyDAO = new PenaltyDAO();
    private final UserDAO userDAO = new UserDAO();

    private User currentUser;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");
    private static final DateTimeFormatter FMTS = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    // ── Init ──────────────────────────────────────────────────────────
    public void setCurrentUser(User user) {
        this.currentUser = user;
        lblAdminName.setText(user.getFullName());
        lblTopUser.setText("🛡 " + user.getFullName());
        initAllTables();
        loadOverview();
    }

    @FXML
    public void initialize() {
    }

    // ── Navigation ────────────────────────────────────────────────────
    @FXML
    private void showOverview() {
        switchPage(pageOverview, "Overview", btnNavOverview);
        loadOverview();
    }

    @FXML
    private void showVehicles() {
        switchPage(pageVehicles, "Vehicle Management", btnNavVehicles);
        loadVehicles();
    }

    @FXML
    private void showBookings() {
        switchPage(pageBookings, "Booking Management", btnNavBookings);
        loadBookings(null);
    }

    @FXML
    private void showPayments() {
        switchPage(pagePayments, "Payment Tracking", btnNavPayments);
        loadPayments();
    }

    @FXML
    private void showPenalties() {
        switchPage(pagePenalties, "Penalty Management", btnNavPenalties);
        loadPenalties();
    }

    @FXML
    private void showReviews() {
        switchPage(pageReviews, "All Reviews", btnNavReviews);
        loadReviews();
    }

    @FXML
    private void showCustomers() {
        switchPage(pageCustomers, "Customer Management", btnNavCustomers);
        loadCustomers();
    }

    @FXML
    private void handleRefresh() {
        // Refresh current visible page
        if (!pageOverview.isVisible())
            return; // overview is default
        loadOverview();
    }

    private void switchPage(javafx.scene.Node show, String title, Button activeBtn) {
        pageOverview.setVisible(false);
        pageVehicles.setVisible(false);
        pageBookings.setVisible(false);
        pagePayments.setVisible(false);
        pagePenalties.setVisible(false);
        pageReviews.setVisible(false);
        pageCustomers.setVisible(false);
        show.setVisible(true);
        lblPageTitle.setText(title);
        for (Button b : new Button[] { btnNavOverview, btnNavVehicles, btnNavBookings,
                btnNavPayments, btnNavPenalties, btnNavReviews, btnNavCustomers }) {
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

    // ── Overview ──────────────────────────────────────────────────────
    private void loadOverview() {
        try {
            statTotalBookings.setText(String.valueOf(bookingService.getAllBookings().size()));
            statRevenue.setText("NPR " + String.format("%.0f", paymentService.getTotalRevenue()));
            statAvailVehicles.setText(String.valueOf(vehicleService.getAllVehicles().stream()
                    .filter(Vehicle::isAvailable).count()));
            statOverdue.setText(String.valueOf(bookingService.getOverdueBookings().size()));
            statDaily.setText("NPR " + String.format("%.0f", paymentService.getDailyRevenue()));
            statMonthly.setText("NPR " + String.format("%.0f", paymentService.getMonthlyRevenue()));
            statYearly.setText("NPR " + String.format("%.0f", paymentService.getYearlyRevenue()));
            statPending.setText(String.valueOf(bookingService.getAllBookings().stream()
                    .filter(Booking::isPending).count()));

            List<Booking> recent = bookingService.getAllBookings();
            tblRecentBookings.setItems(FXCollections.observableArrayList(
                    recent.subList(0, Math.min(20, recent.size()))));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Vehicles ──────────────────────────────────────────────────────
    @FXML
    private void handleVehicleSearch() {
        loadVehicles();
    }

    private void loadVehicles() {
        try {
            String keyword = txtVSearch.getText();
            String status = cmbVStatus.getValue();
            if ("All".equals(status))
                status = null;
            List<Vehicle> list = vehicleService.searchVehicles(keyword, null, null, status);
            tblVehicles.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleAddVehicle() {
        openVehicleDialog(null);
    }

    // ── Bookings ──────────────────────────────────────────────────────
    @FXML
    private void handleBookingFilter() {
        String s = cmbBStatus.getValue();
        loadBookings("All".equals(s) ? null : s);
    }

    private void loadBookings(String statusFilter) {
        try {
            List<Booking> all = bookingService.getAllBookings();
            if (statusFilter != null)
                all = all.stream().filter(b -> b.getStatus().equals(statusFilter)).toList();
            tblBookings.setItems(FXCollections.observableArrayList(all));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Payments ──────────────────────────────────────────────────────
    private void loadPayments() {
        try {
            tblPayments.setItems(FXCollections.observableArrayList(paymentService.getAllPayments()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Penalties ─────────────────────────────────────────────────────
    private void loadPenalties() {
        try {
            tblAdminPenalties.setItems(FXCollections.observableArrayList(penaltyDAO.getAllPenalties()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Reviews ───────────────────────────────────────────────────────
    private void loadReviews() {
        try {
            tblAdminReviews.setItems(FXCollections.observableArrayList(reviewService.getAllReviews()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Customers ─────────────────────────────────────────────────────
    private void loadCustomers() {
        try {
            tblCustomers.setItems(FXCollections.observableArrayList(
                    userDAO.getUsersByRole(Constants.UserRole.CUSTOMER)));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    // ── Vehicle dialog ─────────────────────────────────────────────────
    private void openVehicleDialog(Vehicle v) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/VehicleDialog.fxml"));
            Parent root = loader.load();
            VehicleDialogController ctrl = loader.getController();
            ctrl.setData(v, vehicleService);
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(NavigationManager.getCurrentStage());
            dialog.setTitle(v == null ? "Add Vehicle" : "Edit Vehicle – " + v.getDisplayName());
            Scene scene = new Scene(root, 600, 550);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setResizable(false);
            dialog.showAndWait();
            loadVehicles();
        } catch (Exception e) {
            showError("Could not open vehicle dialog: " + e.getMessage());
        }
    }

    // ── Table init ────────────────────────────────────────────────────
    private void initAllTables() {
        initComboBoxes();

        // ── Overview recent bookings ────────────────────────────────
        colRB_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getBookingId())));
        colRB_Customer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        colRB_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colRB_Dates.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getStartDate().format(FMT) + " → " + c.getValue().getEndDate().format(FMT)));
        colRB_Cost.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getTotalCost())));
        colRB_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colRB_Actions.setCellFactory(col -> new BookingActionCell(true));

        // ── Vehicles ───────────────────────────────────────────────
        colV_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getVehicleId())));
        colV_Name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayName()));
        colV_Plate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLicensePlate()));
        colV_Type.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleType()));
        colV_Fuel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFuelType()));
        colV_Rate.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getDailyRate())));
        colV_Penalty.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getPenaltyPerDay())));
        colV_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colV_Actions.setCellFactory(col -> new VehicleActionCell());

        // ── Bookings ───────────────────────────────────────────────
        colB_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getBookingId())));
        colB_Customer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        colB_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colB_Start.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStartDate().format(FMT)));
        colB_End.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEndDate().format(FMT)));
        colB_Days.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getTotalDays())));
        colB_Cost.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getTotalCost())));
        colB_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colB_Actions.setCellFactory(col -> new BookingActionCell(false));

        // ── Payments ───────────────────────────────────────────────
        colPay_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getPaymentId())));
        colPay_Booking.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getBookingId())));
        colPay_Amount.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getAmount())));
        colPay_Method.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentMethod()));
        colPay_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentStatus()));
        colPay_Txn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTransactionId()));
        colPay_Date.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getPaymentDate() != null ? c.getValue().getPaymentDate().format(FMTS) : ""));

        // ── Admin Penalties ────────────────────────────────────────
        colAP_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getPenaltyId())));
        colAP_Customer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        colAP_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colAP_Booking.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getBookingId())));
        colAP_Days.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getOverdueDays())));
        colAP_Amount.setCellValueFactory(c -> new SimpleStringProperty("NPR " + fmt(c.getValue().getPenaltyAmount())));
        colAP_Status.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));
        colAP_Actions.setCellFactory(col -> new PenaltyActionCell());

        // ── Admin Reviews ──────────────────────────────────────────
        colAR_Customer.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCustomerName()));
        colAR_Vehicle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVehicleDisplayName()));
        colAR_Rating.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStars()));
        colAR_Comment.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getComment()));
        colAR_Date.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FMT) : ""));

        // ── Customers ──────────────────────────────────────────────
        colC_Id.setCellValueFactory(c -> new SimpleStringProperty(str(c.getValue().getUserId())));
        colC_Name.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));
        colC_Username.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getUsername()));
        colC_Email.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colC_Phone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        colC_Joined.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCreatedAt() != null ? c.getValue().getCreatedAt().format(FMT) : ""));
    }

    private void initComboBoxes() {
        cmbVStatus.getItems().setAll("All", "AVAILABLE", "RENTED", "MAINTENANCE");
        cmbVStatus.setValue("All");
        cmbBStatus.getItems().setAll("All", "PENDING", "CONFIRMED", "ACTIVE", "COMPLETED", "CANCELLED");
        cmbBStatus.setValue("All");
    }

    // ── Inner cell classes ─────────────────────────────────────────────

    private class BookingActionCell extends TableCell<Booking, String> {
        private final boolean compact;
        private final Button btnApprove = makeBtn("Approve", "btn-success");
        private final Button btnPickup = makeBtn("Pickup", "btn-info");
        private final Button btnComplete = makeBtn("Complete", "btn-warning");
        private final Button btnReject = makeBtn("Reject", "btn-danger");
        private final Button btnInvoice = makeBtn("Invoice", "btn-secondary");
        private final Button btnReason = makeBtn("Reason", "btn-secondary");
        private final HBox box;

        BookingActionCell(boolean compact) {
            this.compact = compact;
            box = new HBox(6, btnApprove, btnPickup, btnComplete, btnInvoice, btnReject, btnReason);

            btnApprove.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                try {
                    bookingService.confirmBooking(bk.getBookingId());
                    refresh();
                } catch (BusinessException ex) {
                    showError(ex.getMessage());
                }
            });
            btnPickup.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                try {
                    bookingService.markPickup(bk.getBookingId());
                    refresh();
                } catch (BusinessException ex) {
                    showError(ex.getMessage());
                }
            });
            btnComplete.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                try {
                    Penalty p = bookingService.completeBooking(bk.getBookingId());
                    if (p != null)
                        new Alert(Alert.AlertType.WARNING,
                                "Vehicle returned!\n⚠ Penalty issued: NPR " + fmt(p.getPenaltyAmount()) +
                                        " for " + p.getOverdueDays() + " overdue day(s).",
                                ButtonType.OK).showAndWait();
                    else
                        new Alert(Alert.AlertType.INFORMATION, "✅ Booking completed!", ButtonType.OK).showAndWait();
                    refresh();
                } catch (BusinessException ex) {
                    showError(ex.getMessage());
                }
            });
            btnReject.setOnAction(e -> {
                Booking bk = getTableView().getItems().get(getIndex());
                TextInputDialog dlg = new TextInputDialog("Not available");
                dlg.setTitle("Reject Booking");
                dlg.setHeaderText("Reason for rejection:");
                dlg.showAndWait().ifPresent(reason -> {
                    try {
                        bookingService.cancelBooking(bk.getBookingId(), reason);
                        refresh();
                    } catch (BusinessException ex) {
                        showError(ex.getMessage());
                    }
                });
            });
            btnInvoice.setOnAction(e -> openInvoiceDialog(getTableView().getItems().get(getIndex())));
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

        private void refresh() {
            if (compact)
                loadOverview();
            else
                loadBookings(cmbBStatus.getValue().equals("All") ? null : cmbBStatus.getValue());
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || getIndex() >= getTableView().getItems().size()) {
                setGraphic(null);
                return;
            }
            Booking bk = getTableView().getItems().get(getIndex());
            btnApprove.setDisable(!bk.isPending());
            btnPickup.setDisable(!bk.isConfirmed());
            btnComplete.setDisable(!bk.isActive());

            btnReject.setDisable(bk.isCancelled() || bk.isCompleted() || bk.isActive());
            btnInvoice.setDisable(!bk.isCompleted());

            btnReason.setVisible(bk.isCancelled());
            btnReason.setManaged(bk.isCancelled());

            setGraphic(box);
        }
    }

    private class VehicleActionCell extends TableCell<Vehicle, String> {
        private final Button btnEdit = makeBtn("Edit", "btn-info");
        private final Button btnDelete = makeBtn("Delete", "btn-danger");
        private final Button btnMaint = makeBtn("Maint.", "btn-warning");
        private final HBox box = new HBox(6, btnEdit, btnMaint, btnDelete);

        VehicleActionCell() {
            btnEdit.setOnAction(e -> openVehicleDialog(getTableView().getItems().get(getIndex())));
            btnMaint.setOnAction(e -> {
                Vehicle v = getTableView().getItems().get(getIndex());
                String newStatus = v.getStatus().equals(Constants.VehicleStatus.MAINTENANCE)
                        ? Constants.VehicleStatus.AVAILABLE
                        : Constants.VehicleStatus.MAINTENANCE;
                try {
                    vehicleService.updateStatus(v.getVehicleId(), newStatus);
                    loadVehicles();
                } catch (BusinessException ex) {
                    showError(ex.getMessage());
                }
            });
            btnDelete.setOnAction(e -> {
                Vehicle v = getTableView().getItems().get(getIndex());
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "Delete " + v.getDisplayName() + "?", ButtonType.YES, ButtonType.NO);
                confirm.showAndWait().filter(r -> r == ButtonType.YES).ifPresent(r -> {
                    try {
                        vehicleService.deleteVehicle(v.getVehicleId());
                        loadVehicles();
                    } catch (BusinessException ex) {
                        showError(ex.getMessage());
                    }
                });
            });
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : box);
        }
    }

    private class PenaltyActionCell extends TableCell<Penalty, String> {
        private final Button btnPay = makeBtn("Mark Paid", "btn-success");

        PenaltyActionCell() {
            btnPay.setOnAction(e -> {
                Penalty p = getTableView().getItems().get(getIndex());
                try {
                    penaltyDAO.markPaid(p.getPenaltyId());
                    loadPenalties();
                } catch (Exception ex) {
                    showError(ex.getMessage());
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
            Penalty p = getTableView().getItems().get(getIndex());
            btnPay.setDisable(!p.isUnpaid());
            setGraphic(btnPay);
        }
    }

    // ── utilities ─────────────────────────────────────────────────────
    private Button makeBtn(String text, String style) {
        Button b = new Button(text);
        b.getStyleClass().add(style);
        b.setStyle("-fx-padding: 4 10;");
        return b;
    }

    private String str(int n) {
        return String.valueOf(n);
    }

    private String fmt(double d) {
        return String.format("%.2f", d);
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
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
