package main.java.dao;

import main.java.model.ModuleRegistration;
import java.util.List;
import java.util.Map;

public interface ReportDAO {
    // first report displays an individual student's results across all their registered modules.
    List<ModuleRegistration> getStudentResults(int studentId);

    // the second report display courses and the number of students who passed each course in each year.
    List<Map<String, Object>> getCoursePassReport();
}