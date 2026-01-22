package edu.virginia.sde.reviews;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseReviewDatabase {
    private final String databaseFilename;
    private Connection connection;

    public CourseReviewDatabase(String databaseFilename) {
        this.databaseFilename = databaseFilename;
    }

    /**
     * Establishes a connection to the SQLite database.
     */
    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            throw new IllegalStateException("Database connection already open");
        }
        connection = DriverManager.getConnection("jdbc:sqlite:" + databaseFilename);
        connection.createStatement().execute("PRAGMA foreign_keys = ON");
        connection.setAutoCommit(false);
    }

    /**
     * Commits the current transaction.
     */
    public void commit() throws SQLException {
        connection.commit();
    }

    public void rollback() throws SQLException {
        connection.rollback();
    }

    public void disconnect() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    public void createTables() throws SQLException {
        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS Users (
                Username TEXT PRIMARY KEY NOT NULL,
                Password TEXT NOT NULL CHECK (length(Password) >= 8)
            );
        """;

        String createCoursesTable = """
            CREATE TABLE IF NOT EXISTS Courses (
                CourseID INTEGER PRIMARY KEY AUTOINCREMENT,
                Subject TEXT NOT NULL CHECK (length(Subject) BETWEEN 2 AND 4),
                Number INTEGER NOT NULL CHECK (Number BETWEEN 1000 AND 9999),
                Title TEXT NOT NULL CHECK (length(Title) <= 50),
                UNIQUE(Subject, Number, Title)
            );
        """;

        String createReviewsTable = """
            CREATE TABLE IF NOT EXISTS Reviews (
                ReviewID INTEGER PRIMARY KEY AUTOINCREMENT,
                Username TEXT NOT NULL,
                CourseID INTEGER NOT NULL,
                Rating INTEGER NOT NULL CHECK (Rating BETWEEN 1 AND 5),
                Comment TEXT,
                Timestamp DATETIME NOT NULL,
                FOREIGN KEY (Username) REFERENCES Users(Username) ON DELETE CASCADE,
                FOREIGN KEY (CourseID) REFERENCES Courses(CourseID) ON DELETE CASCADE,
                UNIQUE(Username, CourseID)
            );
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsersTable);
            stmt.execute(createCoursesTable);
            stmt.execute(createReviewsTable);
        }
    }

    public void addUser(String username, String password) throws SQLException {
        String sql = "INSERT INTO Users (Username, Password) VALUES (?, ?);";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.executeUpdate();
        }
    }

    public boolean validateUser(String username, String password) throws SQLException {
        String sql = "SELECT Password FROM Users WHERE Username = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next() && rs.getString("Password").equals(password);
        }
    }

    public boolean doesUserExist(String username) throws SQLException {
        String sql = "SELECT Username FROM Users WHERE Username = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        }
    }

    public boolean doesCourseExist(String subject, int number, String title) throws SQLException {
        String query = "SELECT COUNT(*) FROM Courses WHERE subject = ? AND number = ? AND title = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, subject);
            stmt.setInt(2, number);
            stmt.setString(3, title);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }


    public void addCourse(String subject, int number, String title) throws SQLException {
        subject = subject.toUpperCase().trim();
        String sql = "INSERT INTO Courses (Subject, Number, Title) VALUES (?, ?, ?);";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, subject);
            stmt.setInt(2, number);
            stmt.setString(3, title);
            stmt.executeUpdate();
        }
    }

    public List<Course> searchCourses(String subject, Integer number, String title) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT *, (SELECT AVG(Rating) FROM Reviews WHERE Reviews.CourseID = Courses.CourseID) as AvgRating FROM Courses WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (subject != null && !subject.isEmpty()) {
            sql.append(" AND UPPER(Subject) = UPPER(?)");
            params.add(subject);
        }
        if (number != null) {
            sql.append(" AND Number = ?");
            params.add(number);
        }
        if (title != null && !title.isEmpty()) {
            sql.append(" AND UPPER(Title) LIKE UPPER(?)");
            params.add("%" + title + "%");
        }

        List<Course> courses = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Course course = new Course(
                        rs.getInt("CourseID"),
                        rs.getString("Subject"),
                        rs.getInt("Number"),
                        rs.getString("Title")
                );
                Double avgRating = rs.getDouble("AvgRating");
                if (!rs.wasNull()) {
                    course.setAverageRating(Math.round(avgRating * 100.0) / 100.0);
                }
                courses.add(course);
            }
        }
        return courses;
    }

    public void addReview(String username, int courseId, int rating, String comment) throws SQLException {
        String sql = "INSERT INTO Reviews (Username, CourseID, Rating, Comment, Timestamp) VALUES (?, ?, ?, ?, ?);";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, courseId);
            stmt.setInt(3, rating);
            stmt.setString(4, comment);
            stmt.setTimestamp(5, new Timestamp(System.currentTimeMillis()));
            stmt.executeUpdate();
        }
    }
    public List<Review> getReviewsByUser(String username) throws SQLException {
        String sql = """
        SELECT r.ReviewID, r.Username, r.CourseID, r.Rating, r.Comment, r.Timestamp,
               c.Subject, c.Number
        FROM Reviews r
        JOIN Courses c ON r.CourseID = c.CourseID
        WHERE r.Username = ?;
    """;

        List<Review> reviews = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Review review = new Review(
                        rs.getInt("ReviewID"),
                        username,
                        rs.getInt("CourseID"),
                        rs.getInt("Rating"),
                        rs.getString("Comment"),
                        rs.getTimestamp("Timestamp")
                );

                review.setSubject(rs.getString("Subject"));
                review.setNumber(rs.getInt("Number"));

                reviews.add(review);
            }
        }
        return reviews;
    }


    public Review getUserReviewForCourse(String username, int courseId) throws SQLException {
        String sql = "SELECT * FROM Reviews WHERE Username = ? AND CourseID = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, courseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Review(
                        rs.getInt("ReviewID"),
                        username,
                        courseId,
                        rs.getInt("Rating"),
                        rs.getString("Comment"),
                        rs.getTimestamp("Timestamp")
                );
            }
        }
        return null;
    }

    public List<Review> getReviewsForCourse(int courseId) throws SQLException {
        String sql = "SELECT * FROM Reviews WHERE CourseID = ? ORDER BY Timestamp DESC;";
        List<Review> reviews = new ArrayList<>();
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                reviews.add(new Review(
                        rs.getInt("ReviewID"),
                        rs.getString("Username"),
                        courseId,
                        rs.getInt("Rating"),
                        rs.getString("Comment"),
                        rs.getTimestamp("Timestamp")
                ));
            }
        }
        return reviews;
    }

    public void updateReview(String username, int courseId, int rating, String comment) throws SQLException {
        String sql = "UPDATE Reviews SET Rating = ?, Comment = ?, Timestamp = ? WHERE Username = ? AND CourseID = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, rating);
            stmt.setString(2, comment);
            stmt.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            stmt.setString(4, username);
            stmt.setInt(5, courseId);
            stmt.executeUpdate();
        }
    }

    public void deleteReview(String username, int courseId) throws SQLException {
        String sql = "DELETE FROM Reviews WHERE Username = ? AND CourseID = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, courseId);
            stmt.executeUpdate();
        }
    }
    public Course getCourseById(int courseId) throws SQLException {
        String sql = "SELECT *, (SELECT AVG(Rating) FROM Reviews WHERE Reviews.CourseID = Courses.CourseID) AS AvgRating FROM Courses WHERE CourseID = ?;";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Course course = new Course(
                        rs.getInt("CourseID"),
                        rs.getString("Subject"),
                        rs.getInt("Number"),
                        rs.getString("Title")
                );
                Double avgRating = rs.getDouble("AvgRating");
                if (!rs.wasNull()) {
                    course.setAverageRating(Math.round(avgRating * 100.0) / 100.0);
                }
                return course;
            }
        }
        return null;
    }

    public List<Course> getAllCourses() throws SQLException {
        String query = """
        SELECT CourseID, Subject, Number, Title,
               (SELECT AVG(Rating) FROM Reviews WHERE Reviews.CourseID = Courses.CourseID) AS AvgRating
        FROM Courses;
        """;

        List<Course> courses = new ArrayList<>();
        try (Statement stmt = connection.createStatement(); ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                int courseId = rs.getInt("CourseID");
                String subject = rs.getString("Subject");
                int number = rs.getInt("Number");
                String title = rs.getString("Title");
                double avgRating = rs.getDouble("AvgRating");

                Course course = new Course(courseId, subject, number, title);
                if (!rs.wasNull()) {
                    course.setAverageRating(Math.round(avgRating * 100.0) / 100.0);
                }
                courses.add(course);
            }
        }
        return courses;
    }
}
