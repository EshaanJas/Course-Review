package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class LoginScreenController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label messageLabel;

    private CourseReviewDatabase database;

    @FXML
    public void initialize() {
        database = new CourseReviewDatabase("coursereviews.db");
        // Set initial message to verify controller is loaded
        messageLabel.setText("Please log in or create an account");
    }

    @FXML
    private void handleLogin() {
        // Set message to verify button click is working
        messageLabel.setText("Processing login...");

        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter both username and password");
            return;
        }

        try {
            database.connect();
            // Add debug message
            messageLabel.setText("Checking credentials for: " + username);

            if (database.validateUser(username, password)) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("course-search.fxml"));
                    Parent root = loader.load();

                    CourseSearchController searchController = loader.getController();
                    searchController.setCurrentUser(username);

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    Scene scene = new Scene(root);
                    stage.setScene(scene);
                    stage.show();
                } catch (IOException e) {
                    messageLabel.setText("Error loading course search screen: " + e.getMessage());
                }
            } else {
                messageLabel.setText("Invalid username or password");
            }
        } catch (SQLException e) {
            messageLabel.setText("Database error: " + e.getMessage());
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                messageLabel.setText("Error disconnecting from database");
            }
        }
    }

    @FXML
    private void handleCreateAccount() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty()) {
            messageLabel.setText("Please enter a username");
            return;
        }

        if (password.length() < 8) {
            messageLabel.setText("Password must be at least 8 characters long");
            return;
        }

        try {
            database.connect();

            if (database.doesUserExist(username)) {
                messageLabel.setText("Username already exists");
                return;
            }

            database.addUser(username, password);
            database.commit();

            messageLabel.setText("Account created successfully! Please log in.");
            passwordField.clear();

        } catch (SQLException e) {
            messageLabel.setText("Error creating account. Please try again.");
            try {
                database.rollback();
            } catch (SQLException ex) {
                messageLabel.setText("Critical database error. Please restart the application.");
            }
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                messageLabel.setText("Error closing database connection. Please restart the application.");
            }
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }
}