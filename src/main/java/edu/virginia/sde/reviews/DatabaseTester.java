package edu.virginia.sde.reviews;

import java.sql.*;

public class DatabaseTester {
    public static void main(String[] args) {
        String dbName = "coursereviews.db";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbName)) {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT Username FROM Users");

            System.out.println("\nUsers in database:");
            System.out.println("-----------------");
            while (rs.next()) {
                System.out.println(rs.getString("Username"));
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            System.out.println("Error accessing database: " + e.getMessage());
        }
    }
}