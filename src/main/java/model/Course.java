package main.java.model;

// represents a course available for enrolment.
public class Course {
    private int courseId;
    private String courseName;
    private int courseYear;
    // default constructor
    public Course(int courseId, String courseName, int courseYear) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseYear = courseYear;
    }

    public int getCourseId() {return courseId;}
    public void setCourseId(int courseId) {this.courseId = courseId;}

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public int getCourseYear() { return courseYear; }
    public void setCourseYear(int courseYear) { this.courseYear = courseYear; }
}
