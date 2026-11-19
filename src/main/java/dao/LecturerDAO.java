package main.java.dao;

import main.java.model.Lecturer;

import java.util.List;

// defines lecturer persistence operations.
public interface LecturerDAO {
    void saveLecturer(Lecturer lecturer);

    Lecturer getLecturerById(int lecturerId);

    List<Lecturer> getAllLecturers();
}
