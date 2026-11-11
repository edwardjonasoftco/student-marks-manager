package main.java.dao;

import main.java.model.ModuleRegistration;

import java.util.List;
import java.util.Map;

public interface ReportDAO {
    // Returns course pass count report structured by year: Course Name -> (Year -> Pass Count)
    List<ModuleRegistration> getStudentResults(String studentId);
}