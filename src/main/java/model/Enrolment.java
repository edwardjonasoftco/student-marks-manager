package main.java.model;

// links a student to a course and academic year.
public class Enrolment {
    private int enrolmentId;
    private int studentId;
    private int courseId;
    private String academicYear;

    public Enrolment() {}

    public Enrolment(int enrolmentId, int studentId, int courseId, String academicYear) {
        this.enrolmentId = enrolmentId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.academicYear = academicYear;
    }

    public int getEnrolmentId() { return enrolmentId; }
    public void setEnrolmentId(int enrolmentId) { this.enrolmentId = enrolmentId; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
}
