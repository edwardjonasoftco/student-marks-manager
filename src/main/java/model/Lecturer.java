package main.java.model;

public class Lecturer {
    private int lecturerId;
    private String lecturerFirstName;
    private String lecturerLastName;
    private String lecturerEmail;

    //default con
    public Lecturer() {}

    public Lecturer(int lecturerId, String lecturerFirstName, String lecturerLastName, String lecturerEmail) {
        this.lecturerId = lecturerId;
        this.lecturerFirstName = lecturerFirstName;
        this.lecturerLastName = lecturerLastName;
        this.lecturerEmail = lecturerEmail;
    }

    // setters and connectors
    public int getLecturerId() { return lecturerId; }
    public void setLecturerId(int lecturerId) { this.lecturerId = lecturerId; }

    public String getLecturerFirstName() { return lecturerFirstName; }
    public void setLecturerFirstName(String lecturerFirstName) {this.lecturerFirstName = lecturerFirstName;}

    public String getLecturerLastName() { return lecturerLastName; }
    public void setLecturerLastName(String lecturerLastName) {this.lecturerLastName = lecturerLastName;}

    public String getLecturerEmail() { return lecturerEmail; }
    public void setLecturerEmail(String lecturerEmail) {this.lecturerEmail = lecturerEmail;}

}
