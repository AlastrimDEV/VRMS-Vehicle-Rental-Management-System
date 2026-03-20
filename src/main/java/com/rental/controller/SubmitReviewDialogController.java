// SubmitReviewDialogController.java
package com.rental.controller;

import com.rental.exception.BusinessException;
import com.rental.model.*;
import com.rental.service.ReviewService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class SubmitReviewDialogController {
    @FXML
    private Label lblError, lblBookingInfo, lblRatingDesc;
    @FXML
    private Button btn1, btn2, btn3, btn4, btn5;
    @FXML
    private TextArea txtComment;

    private int selectedRating = 0;
    private Booking booking;
    private User currentUser;
    private ReviewService reviewService;

    private static final String[] DESCS = { "", "Poor", "Fair", "Good", "Very Good", "Excellent" };

    public void setData(Booking booking, User user, ReviewService reviewService) {
        this.booking = booking;
        this.currentUser = user;
        this.reviewService = reviewService;
        lblBookingInfo.setText("Booking #" + booking.getBookingId() + " — " + booking.getVehicleDisplayName());
    }

    @FXML
    private void setRating1() {
        setRating(1);
    }

    @FXML
    private void setRating2() {
        setRating(2);
    }

    @FXML
    private void setRating3() {
        setRating(3);
    }

    @FXML
    private void setRating4() {
        setRating(4);
    }

    @FXML
    private void setRating5() {
        setRating(5);
    }

    private void setRating(int r) {
        selectedRating = r;
        lblRatingDesc.setText(DESCS[r]);
        Button[] btns = { btn1, btn2, btn3, btn4, btn5 };
        for (int i = 0; i < 5; i++) {
            if (i < r) {
                btns[i].setStyle(
                        "-fx-font-size:22px; -fx-padding:6 12; -fx-text-fill:#F0A500; -fx-background-color:#F0A50022; -fx-background-radius:6;");
            } else {
                btns[i].setStyle("-fx-font-size:22px; -fx-padding:6 12;");
            }
        }
    }

    @FXML
    private void handleSubmit() {
        lblError.setVisible(false);
        if (selectedRating == 0) {
            showError("Please select a rating.");
            return;
        }
        try {
            reviewService.submitReview(booking.getBookingId(), currentUser.getUserId(),
                    booking.getVehicleId(), selectedRating, txtComment.getText().trim());
            new Alert(Alert.AlertType.INFORMATION, "✅ Review submitted! Thank you.", ButtonType.OK).showAndWait();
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
        ((Stage) txtComment.getScene().getWindow()).close();
    }
}
