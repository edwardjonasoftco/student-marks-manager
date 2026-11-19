package main.java.dao;

import main.java.model.Student;
import java.util.List;

// defines student persistence operations.
public interface StudentDAO {
    // registers a new student in the database.
    void saveStudent(Student student);

    // retrieves a student by their unique id.
    Student getStudentById(int studentId);

    // retrieves all registered students.
    List<Student> getAllStudents();
}
