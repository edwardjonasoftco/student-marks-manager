package main.java.dao;

import main.java.model.ModuleRegistration;
import java.util.List;

// defines registration and mark persistence operations.
public interface ModuleRegistrationDAO {
    // registers an enrolled student to a specific module.
    void registerStudentToModule(int enrolmentId, String moduleCode, int year);

    // allows a lecturer to enter or update a mark for a student's module.
    void enterMark(int lecturerId, int studentId, String moduleCode, int mark);

    // retrieves all module registrations for a given enrolment.
    List<ModuleRegistration> getRegistrationsByEnrolment(int enrolmentId);
}