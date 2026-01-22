package edu.virginia.sde.reviews;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class CourseReviewScreenApplication extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("coursereview-screen.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("Course Review Screen");
        stage.setScene(scene);
        stage.show();
    }
}
