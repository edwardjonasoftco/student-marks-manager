package main.java.db.mysql;

import main.java.dao.ReportDAO;
import main.java.model.ModuleRegistration;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReportDAOMySQL implements ReportDAO {

    @Override
    public List<ModuleRegistration> getStudentResults(int studentId) {
        // join through enrolment because registrations do not store student ids.
        // define the query used to retrieve a student's module results
        String sql = """
                SELECT mr.enrolment_id, mr.module_code, mr.year, mr.mark
                FROM Module_Registration mr
                JOIN Enrolment e ON e.enrolment_id = mr.enrolment_id
                WHERE e.student_id = ?
                ORDER BY mr.year, mr.module_code
                """;
        List<ModuleRegistration> results = new ArrayList<>();

        // execute the student results query
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    // map each database row to a module registration object
                    results.add(new ModuleRegistration(
                            resultSet.getInt("enrolment_id"),
                            resultSet.getString("module_code"),
                            resultSet.getInt("year"),
                                resultSet.getObject("mark", Integer.class)
                    ));
                }
            }
            return results;
        } catch (SQLException exception) {
            // report result lookup fails
            throw new IllegalStateException("Unable to retrieve results for student " + studentId, exception);
        }
    }

    @Override
    public List<Map<String, Object>> getCoursePassReport() {
        // count distinct students who have at least one passing module mark.
        // define the query used to count passed students by course and year
        String sql = """
                SELECT c.course_id, c.course_name, e.academicYear AS academic_year,
                       COUNT(DISTINCT CASE WHEN mr.mark >= 40 THEN e.student_id END) AS students_passed
                FROM Course c
                LEFT JOIN Enrolment e ON e.course_id = c.course_id
                LEFT JOIN Module_Registration mr ON mr.enrolment_id = e.enrolment_id
                GROUP BY c.course_id, c.course_name, e.academicYear
                ORDER BY c.course_id, e.academicYear
                """;
        List<Map<String, Object>> report = new ArrayList<>();

        // collect every report row
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                // preserve the selected columns and values
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("course_id", resultSet.getInt("course_id"));
                row.put("course_name", resultSet.getString("course_name"));
                row.put("academic_year", resultSet.getString("academic_year"));
                row.put("students_passed", resultSet.getInt("students_passed"));
                report.add(row);
            }
            return report;
        } catch (SQLException exception) {
            // report generation failure
            throw new IllegalStateException("Unable to retrieve the course pass report", exception);
        }
    }
}