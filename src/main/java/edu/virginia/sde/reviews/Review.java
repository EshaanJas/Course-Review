package edu.virginia.sde.reviews;

import java.sql.Timestamp;

public class Review {
    private int reviewId;
    private String username;
    private int courseId;
    private int rating;
    private String comment;
    private Timestamp timestamp;

    // Transient fields (calculated dynamically)
    private String subject; // Retrieved from the database
    private int number;     // Retrieved from the database

    // Constructor for existing reviews
    public Review(int reviewId, String username, int courseId, int rating, String comment, Timestamp timestamp) {
        this.reviewId = reviewId;
        this.username = username;
        this.courseId = courseId;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = timestamp;
    }
    public Review(String username, int courseId, int rating, String comment) {
        this(-1, username, courseId, rating, comment, new Timestamp(System.currentTimeMillis()));
    }

    // Getters and setters for transient fields
    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }

    // Getters
    public int getReviewId() {
        return reviewId;
    }

    public String getUsername() {
        return username;
    }

    public int getCourseId() {
        return courseId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    public void setUsername(String username) { this.username = username; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public void setRating(int rating) { this.rating = rating; }
    public void setComment(String comment) { this.comment = comment; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }

    // String representation for display
    @Override
    public String toString() {
        return String.format("Rating: %d/5\nBy: Anonymous\nTime: %s\nComment: %s",
                rating,
                timestamp,
                comment != null ? comment : "No comment provided");
    }
}