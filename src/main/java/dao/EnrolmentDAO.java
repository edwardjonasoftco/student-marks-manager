package main.java.dao;

import main.java.model.Enrolment;

import java.util.List;

// defines enrolment persistence operations.
public interface EnrolmentDAO {
    void saveEnrolment(Enrolment enrolment);

    Enrolment getEnrolmentById(int enrolmentId);

    List<Enrolment> getAllEnrolments();
}
