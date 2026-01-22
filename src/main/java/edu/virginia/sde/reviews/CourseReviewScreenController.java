package edu.virginia.sde.reviews;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class CourseReviewScreenController {

    @FXML private Label courseLabel;
    @FXML private Label averageRatingLabel;
    @FXML private ListView<String> reviewsListView;
    @FXML private TextField reviewCommentField;
    @FXML private ComboBox<Integer> ratingComboBox;
    @FXML private Label messageLabel;

    private CourseReviewDatabase database;
    private Course currentCourse;
    private String loggedInUser;


    public void setData(String username, Course course) {
        this.loggedInUser = username;
        this.currentCourse = course;
        initializeCourseData();
    }

    public void initialize() {
        ObservableList<Integer> ratings = FXCollections.observableArrayList(1, 2, 3, 4, 5);
        ratingComboBox.setItems(ratings);
    }

    private void initializeCourseData() {
        if (currentCourse != null) {
            courseLabel.setText(currentCourse.getSubject() + " " + currentCourse.getNumber() + ": " + currentCourse.getTitle());
        }
        displayReviews();
        updateAverageRating();
    }

    private void displayReviews() {
        try {
            database = new CourseReviewDatabase("coursereviews.db");
            database.connect();

            List<Review> reviews = database.getReviewsForCourse(currentCourse.getCourseId());
            ObservableList<String> reviewList = FXCollections.observableArrayList();
            for (Review review : reviews) {
                reviewList.add(formatReview(review));
            }
            reviewsListView.setItems(reviewList);

        } catch (SQLException e) {
            messageLabel.setText("Error loading reviews: " + e.getMessage());
        } finally {
            closeDatabaseConnection();
        }
    }

    private void updateAverageRating() {
        try {
            database.connect();
            List<Review> reviews = database.getReviewsForCourse(currentCourse.getCourseId());
            double average = reviews.stream()
                    .mapToDouble(Review::getRating)
                    .average()
                    .orElse(0.0);
            averageRatingLabel.setText(String.format("Average Rating: %.2f", average));
        } catch (SQLException e) {
            messageLabel.setText("Error calculating average rating: " + e.getMessage());
        } finally {
            closeDatabaseConnection();
        }
    }

    private String formatReview(Review review) {
        return "Rating: " + review.getRating() + " | " + review.getTimestamp() +
                (review.getComment().isEmpty() ? "" : " | Comment: " + review.getComment());
    }

    public void handleSubmitReview() {
        Integer rating = ratingComboBox.getValue();
        String comment = reviewCommentField.getText();

        if (rating == null) {
            messageLabel.setText("Please select a rating.");
            return;
        }

        try {
            database.connect();

            Review existingReview = database.getUserReviewForCourse(loggedInUser, currentCourse.getCourseId());
            if (existingReview == null) {
                database.addReview(loggedInUser, currentCourse.getCourseId(), rating, comment);
                messageLabel.setText("Review added successfully.");
            } else {
                if (comment == null || comment.trim().isEmpty()) {
                    comment = existingReview.getComment();
                }
                database.updateReview(loggedInUser, currentCourse.getCourseId(), rating, comment);
                messageLabel.setText("Review updated successfully.");
            }

            database.commit();
        } catch (SQLException e) {
            messageLabel.setText("Error saving review: " + e.getMessage());
        } finally {
            closeDatabaseConnection();
        }

        reviewCommentField.clear();
        ratingComboBox.setValue(null);
        displayReviews();
        updateAverageRating();
    }


    public void deleteReview() {
        try {
            database.connect();
            database.deleteReview(loggedInUser, currentCourse.getCourseId());
            database.commit();
            messageLabel.setText("Review deleted successfully.");
        } catch (SQLException e) {
            messageLabel.setText("Error deleting review: " + e.getMessage());
        } finally {
            closeDatabaseConnection();
        }
        reviewCommentField.clear();
        ratingComboBox.setValue(null);
        displayReviews();
        updateAverageRating();
    }

    public void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("course-search.fxml"));
            Parent root = loader.load();

            CourseSearchController controller = loader.getController();
            controller.setCurrentUser(loggedInUser);

            Stage stage = (Stage) courseLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            messageLabel.setText("Error navigating back: " + e.getMessage());
        }
    }

    private void closeDatabaseConnection() {
        if (database != null) {
            try {
                database.disconnect();
            } catch (SQLException e) {
                messageLabel.setText("Error closing database: " + e.getMessage());
            }
        }
    }
}