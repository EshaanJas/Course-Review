package edu.virginia.sde.reviews;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class CourseSearchController {
    @FXML
    private TextField subjectField;
    @FXML
    private TextField numberField;
    @FXML
    private TextField titleField;
    @FXML
    private TableView<Course> resultsTable;
    @FXML
    private TableColumn<Course, String> subjectColumn;
    @FXML
    private TableColumn<Course, Integer> numberColumn;
    @FXML
    private TableColumn<Course, String> titleColumn;
    @FXML
    private TableColumn<Course, Double> ratingColumn;
    @FXML
    private Label messageText;
    @FXML
    private TextField addSubjectField;
    @FXML
    private TextField addNumberField;
    @FXML
    private TextField addTitleField;
    @FXML
    private Button addCourseButton;

    private String currentUser;
    private CourseReviewDatabase database;

    static Course selectedCourse;


    @FXML
    public void initialize() {
        database = new CourseReviewDatabase("coursereviews.db");

        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("number"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("averageRating"));

        try {
            database.connect();
            List<Course> courses = database.getAllCourses();
            ObservableList<Course> courseList = FXCollections.observableArrayList(courses);
            resultsTable.setItems(courseList);


            resultsTable.setRowFactory(tv -> {
                TableRow<Course> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (!row.isEmpty() && event.getClickCount() == 2) {
                        selectedCourse = row.getItem();
                        openCourseReviewScreen();
                    }
                });
                return row;
            });

        } catch (SQLException e) {
            messageText.setText("Error connecting to the database.");
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                messageText.setText("Error disconnecting from database");
            }
        }

        addCourseButton.setOnAction(e -> addCourse());
    }

    public void setCurrentUser(String username) {
        this.currentUser = username;
    }


    @FXML
    public void searchCourses() {
        String subject = subjectField.getText().trim();
        Integer number = null;
        String title = titleField.getText().trim();

        subjectField.setStyle("");
        numberField.setStyle("");
        titleField.setStyle("");
        messageText.setText("");

        if (subject.length() > 4 || (!subject.isEmpty() && !subject.matches("[A-Za-z]+"))) {
            messageText.setText("Invalid subject. Use 1-4 alphabetic characters (e.g., CS).");
            subjectField.setStyle("-fx-border-color: red;");
            return;
        }

        if (!numberField.getText().isEmpty()) {
            if (!numberField.getText().matches("\\d{4}")) {
                messageText.setText("Invalid course number. It must be a 4-digit integer.");
                numberField.setStyle("-fx-border-color: red;");
                return;
            } else {
                number = Integer.parseInt(numberField.getText().trim());
            }
        }

        if (title.length() > 50) {
            messageText.setText("Invalid title. Limit to 50 characters.");
            titleField.setStyle("-fx-border-color: red;");
            return;
        }

        try {
            database.connect();
            List<Course> courses;
            if (subject.isEmpty() && number == null && title.isEmpty()) {
                courses = database.getAllCourses();
            } else {
                courses = database.searchCourses(
                        subject.isEmpty() ? null : subject,
                        number,
                        title.isEmpty() ? null : title
                );
            }

            if (courses.isEmpty()) {
                messageText.setText("No courses found.");
                resultsTable.setItems(FXCollections.observableArrayList());
            } else {
                ObservableList<Course> courseList = FXCollections.observableArrayList(courses);
                resultsTable.setItems(courseList);
                messageText.setText("");
            }
        } catch (SQLException e) {
            messageText.setText("Error fetching courses from the database.");
        } finally {
            try {
                database.disconnect();
            } catch (SQLException e) {
                messageText.setText("Error disconnecting from the database.");
            }
        }
    }

    private void openCourseReviewScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("coursereview-screen.fxml"));
            Parent root = loader.load();

            CourseReviewScreenController controller = loader.getController();

            controller.setData(currentUser, selectedCourse);

            Stage stage = (Stage) resultsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            messageText.setText("Error loading course review screen.");
        }
    }

    @FXML
    private void addCourse() {
        String subject = addSubjectField.getText().trim();
        String numberStr = addNumberField.getText().trim();
        String title = addTitleField.getText().trim();

        addSubjectField.setStyle("");
        addNumberField.setStyle("");
        addTitleField.setStyle("");
        messageText.setText("");

        if (subject.length() < 2 || subject.length() > 4 || !subject.matches("[A-Za-z]+")) {
            messageText.setText("Subject must be 2-4 letters and contain no numbers or symbols.");
            addSubjectField.setStyle("-fx-border-color: red;");
            return;
        }

        if (!numberStr.matches("\\d{4}")) {
            messageText.setText("Course number must be a 4-digit integer.");
            addNumberField.setStyle("-fx-border-color: red;");
            return;
        }
        int number = Integer.parseInt(numberStr);

        if (title.isEmpty() || title.length() > 50) {
            messageText.setText("Title must be between 1 and 50 characters.");
            addTitleField.setStyle("-fx-border-color: red;");
            return;
        }

        try {
            database.connect();

            if (database.doesCourseExist(subject.toUpperCase(), number, title)) {
                messageText.setText("Course already exists in the database.");
                return;
            }

            database.addCourse(subject.toUpperCase(), number, title);
            messageText.setText("Course added successfully!");

            addSubjectField.clear();
            addNumberField.clear();
            addTitleField.clear();

            List<Course> courses = database.getAllCourses();
            ObservableList<Course> courseList = FXCollections.observableArrayList(courses);
            resultsTable.setItems(courseList);
        } catch (SQLException e) {
            messageText.setText("Error adding course to the database: " + e.getMessage());
        } finally {
            try {
                database.commit();
                database.disconnect();
            } catch (SQLException e) {
                messageText.setText("Error disconnecting from the database.");
            }
        }
    }



    @FXML
    public void showMyReviews() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("my-reviews.fxml"));
            Parent root = loader.load();

            MyReviewsController controller = loader.getController();
            controller.setCurrentUser(currentUser);

            Stage stage = (Stage) resultsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            messageText.setText("Error loading 'My Reviews' screen.");
        }
    }

    @FXML
    private void logOut() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("login-screen.fxml"));

            Parent root = loader.load();

            Stage stage = (Stage) resultsTable.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (IOException e) {
            messageText.setText("Error while logging out.");
        }
    }


}
