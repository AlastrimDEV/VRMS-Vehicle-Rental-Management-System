// ReviewsDialogController.java
package com.rental.controller;

import com.rental.model.*;
import com.rental.service.BookingService;
import com.rental.service.ReviewService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReviewsDialogController {
    @FXML
    private Label lblVehicleName, lblAvgRating;
    @FXML
    private VBox reviewList;

    public void setData(Vehicle vehicle, User user, ReviewService reviewService, BookingService bookingService) {
        lblVehicleName.setText("Reviews — " + vehicle.getDisplayName());

        List<Review> reviews = reviewService.getVehicleReviews(vehicle.getVehicleId());
        double avg = reviewService.getAverageRating(vehicle.getVehicleId());
        lblAvgRating.setText(avg > 0
                ? String.format("★ %.1f / 5.0  (%d reviews)", avg, reviews.size())
                : "No reviews yet");

        reviewList.getChildren().clear();
        if (reviews.isEmpty()) {
            Label empty = new Label("No reviews yet. Be the first to review this vehicle!");
            empty.setStyle("-fx-text-fill:#8B949E; -fx-font-size:13px;");
            reviewList.getChildren().add(empty);
            return;
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        for (Review r : reviews) {
            VBox card = new VBox(6);
            card.setStyle("-fx-background-color:#161B22; -fx-border-color:#30363D; -fx-border-radius:8; " +
                    "-fx-background-radius:8; -fx-border-width:1; -fx-padding:14;");

            HBox header = new HBox(10);
            Label name = new Label(r.getCustomerName() != null ? r.getCustomerName() : "Anonymous");
            name.setStyle("-fx-text-fill:#E6EDF3; -fx-font-weight:bold; -fx-font-size:13px;");
            Label stars = new Label(r.getStars());
            stars.setStyle("-fx-text-fill:#F0A500; -fx-font-size:14px;");
            Label date = new Label(r.getCreatedAt() != null ? r.getCreatedAt().format(fmt) : "");
            date.setStyle("-fx-text-fill:#484F58; -fx-font-size:11px;");
            HBox spacer = new HBox();
            HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);
            header.getChildren().addAll(name, stars, spacer, date);

            Label comment = new Label(r.getComment() != null && !r.getComment().isBlank()
                    ? r.getComment()
                    : "(No written comment)");
            comment.setStyle("-fx-text-fill:#8B949E; -fx-font-size:12px;");
            comment.setWrapText(true);

            card.getChildren().addAll(header, comment);
            reviewList.getChildren().add(card);
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) reviewList.getScene().getWindow()).close();
    }
}
