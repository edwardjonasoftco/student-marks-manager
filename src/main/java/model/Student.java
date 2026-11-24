package main.java.model;

import java.time.LocalDate;

// represents a student held by either database backend.
public class Student {
    private int studentId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dob;

    // default constructor
    public Student() {}

    // parameter constructor
    public Student(int studentId, String firstName, String lastName, String email,  LocalDate dob) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.dob = dob;
    }

    // getters and setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getFirstName() {return firstName;}
    public void setFirstName(String firstName) {this.firstName = firstName;}

    public String getLastName() {return lastName;}
    public void setLastName(String lastName) {this.lastName = lastName;}

    public String getEmail() {return email;}
    public void setEmail(String email) {this.email = email;}

    public LocalDate getDob() {return dob;}
    public void setDob(LocalDate dob) {this.dob = dob;}

    // expose the combined name used by the ui
    public String getFullName() {return firstName + " " + lastName;}
}
