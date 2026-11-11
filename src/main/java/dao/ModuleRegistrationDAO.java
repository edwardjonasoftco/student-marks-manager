package main.java.dao;

import main.java.model.ModuleRegistration;
import java.util.List;

public interface ModuleRegistrationDAO {
    void registerStudentToModule(String studentId, String moduleCode);
    void enterMark(String studentId, String moduleCode, double mark);
    List<ModuleRegistration> getStudentResults(String studentId);
}