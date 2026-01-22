package edu.virginia.sde.reviews;

public class Course {
    private final int courseId;
    private final String subject;
    private final int number;
    private final String title;
    private double averageRating;

    public Course(int courseId, String subject, int number, String title) {
        this.courseId = courseId;
        this.subject = subject;
        this.number = number;
        this.title = title;
        this.averageRating = 0.0;
    }

    public int getCourseId() { return courseId; }
    public String getSubject() { return subject; }
    public int getNumber() { return number; }
    public String getTitle() { return title; }
    public double getAverageRating() { return averageRating; }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    @Override
    public String toString() {
        return String.format("%s %d: %s", subject, number, title);
    }
}