package edu.virginia.sde.reviews;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class MyReviewsController {

    @FXML
    private TableView<Review> reviewsTable;

    @FXML
    private TableColumn<Review, String> subjectColumn;

    @FXML
    private TableColumn<Review, Integer> numberColumn;

    @FXML
    private TableColumn<Review, Integer> ratingColumn;

    @FXML
    private TableColumn<Review, String> commentColumn;

    private String currentUser;
    private CourseReviewDatabase database;

    @FXML
    public void initialize() {
        database = new CourseReviewDatabase("coursereviews.db");

        // Bind columns to Review properties
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject")); // Dynamically set
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));   // Dynamically set
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));
        commentColumn.setCellValueFactory(new PropertyValueFactory<>("comment"));

        // Set up click listener for rows
        reviewsTable.setRowFactory(tv -> {
            TableRow<Review> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (!row.isEmpty() && event.getClickCount() == 2) { // Double-click detected
                    Review selectedReview = row.getItem();
                    openCourseReviewScreen(selectedReview);
                }
            });
            return row;
        });
    }


    public void setCurrentUser(String username) {
        this.currentUser = username;
        loadUserReviews();
    }

    private void loadUserReviews() {
        try {
            database.connect();
            List<Review> reviews = database.getReviewsByUser(currentUser);
            ObservableList<Review> reviewList = FXCollections.observableArrayList(reviews);
            reviewsTable.setItems(reviewList);
        } catch (SQLException e) {
            showError("Error loading user reviews: " + e.getMessage());
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                showError("Error disconnecting from database.");
            }
        }
    }

    private void openCourseReviewScreen(Review review) {
        try {
            database.connect();
            Course course = database.getCourseById(review.getCourseId());

            if (course == null) {
                showError("Course not found for the selected review.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("coursereview-screen.fxml"));
            Parent root = loader.load();

            CourseReviewScreenController controller = loader.getController();
            controller.setData(currentUser, course);

            Stage stage = (Stage) reviewsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            showError("Error loading course review screen.");
        } catch (SQLException e) {
            showError("Error retrieving course data: " + e.getMessage());
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                showError("Error disconnecting from database.");
            }
        }
    }


    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("course-search.fxml"));
            Parent root = loader.load();

            CourseSearchController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = (Stage) reviewsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            showError("Error loading course search screen.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

