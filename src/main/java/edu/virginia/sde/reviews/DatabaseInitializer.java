//package edu.virginia.sde.reviews;
//
//import java.sql.SQLException;
//
//public class DatabaseInitializer {
//    private final CourseReviewDatabase database;
//    private static final String DB_NAME = "coursereviews.db";
//
//    public DatabaseInitializer() {
//        this.database = new CourseReviewDatabase(DB_NAME);
//    }
//
//    public void initializeDatabase() {
//        try {
//            database.connect();
//            database.createTables();
//            addTestUsers();  // Add test users
//            addSampleData();
//            database.commit();
//        } catch (SQLException e) {
//            try {
//                database.rollback();
//            } catch (SQLException ignored) {
//                // Ignore rollback errors as this is initialization
//            }
//        } finally {
//            try {
//                database.disconnect();
//            } catch (SQLException ignored) {
//                // Ignore disconnect errors as this is initialization
//            }
//        }
//    }
//
//    private void addTestUsers() throws SQLException {
//        // Add some test users with known credentials
//        database.addUser("testuser1", "password123");
//        database.addUser("admin", "admin12345");
//        database.addUser("student", "student123");
//    }
//
//    private void addSampleData() throws SQLException {
//        // Add sample courses
//        database.addCourse("CS", 3140, "Software Development Essentials");
//        database.addCourse("CS", 2100, "Data Structures and Algorithms");
//        database.addCourse("STS", 2500, "Ethics in Engineering");
//    }
//}

package edu.virginia.sde.reviews;

import java.sql.SQLException;
import java.sql.Timestamp;

public class DatabaseInitializer {
    private final CourseReviewDatabase database;
    private static final String DB_NAME = "coursereviews.db";

    public DatabaseInitializer() {
        this.database = new CourseReviewDatabase(DB_NAME);
    }

    public void initializeDatabase() {
        try {
            database.connect();
            database.createTables();

            // Add test users
            database.addUser("testuser1", "password123");
            database.addUser("admin", "admin12345");
            database.addUser("student", "student123");

            // Add sample courses
            database.addCourse("CS", 3140, "Software Development Essentials");
            database.addCourse("CS", 2100, "Data Structures and Algorithms");
            database.addCourse("STS", 2500, "Ethics in Engineering");
            database.addCourse("ENG", 2500, "English");
            database.addCourse("ENG", 2501, "English2");

            database.addReview("testuser1", 1, 4, "Good");
            database.addReview("admin", 1, 3, "Good");
            database.addReview("student", 2, 1, "Good");




            database.commit();
        } catch (SQLException e) {
            try {
                database.rollback();
            } catch (SQLException ignored) {
                // Ignore rollback errors during initialization
            }
        } finally {
            try {
                database.disconnect();
            } catch (SQLException ignored) {
                // Ignore disconnect errors during initialization
            }
        }
    }

    public static void main(String[] args) {
        DatabaseInitializer initializer = new DatabaseInitializer();
        initializer.initializeDatabase();
    }
}