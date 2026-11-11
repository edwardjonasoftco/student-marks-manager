package main.java.dao;

import main.java.model.Student;
import java.util.List;

public interface StudentDAO {
    void saveStudent(Student student);
    Student getStudentById(String studentID);
    List<Student> getAllStudents();
}
