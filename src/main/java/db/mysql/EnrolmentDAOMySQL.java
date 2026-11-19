package main.java.db.mysql;

import main.java.dao.EnrolmentDAO;
import main.java.model.Enrolment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnrolmentDAOMySQL implements EnrolmentDAO {

    @Override
    public void saveEnrolment(Enrolment enrolment) {
        // let the database foreign keys enforce referenced records.
        String sql = """
                INSERT INTO Enrolment (enrolment_id, student_id, course_id, academicYear)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolment.getEnrolmentId());
            statement.setInt(2, enrolment.getStudentId());
            statement.setInt(3, enrolment.getCourseId());
            statement.setString(4, enrolment.getAcademicYear());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save enrolment " + enrolment.getEnrolmentId(), exception);
        }
    }

    @Override
    public Enrolment getEnrolmentById(int enrolmentId) {
        // use a single-row lookup for service-layer relationship checks.
        String sql = """
                SELECT enrolment_id, student_id, course_id, academicYear
                FROM Enrolment
                WHERE enrolment_id = ?
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new Enrolment(
                        resultSet.getInt("enrolment_id"),
                        resultSet.getInt("student_id"),
                        resultSet.getInt("course_id"),
                        resultSet.getString("academicYear")
                );
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve enrolment " + enrolmentId, exception);
        }
    }

    @Override
    public List<Enrolment> getAllEnrolments() {
        // order ids so the ui selectors are predictable.
        String sql = """
                SELECT enrolment_id, student_id, course_id, academicYear
                FROM Enrolment
                ORDER BY enrolment_id
                """;
        List<Enrolment> enrolments = new ArrayList<>();

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                enrolments.add(new Enrolment(
                        resultSet.getInt("enrolment_id"),
                        resultSet.getInt("student_id"),
                        resultSet.getInt("course_id"),
                        resultSet.getString("academicYear")
                ));
            }
            return enrolments;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve enrolments", exception);
        }
    }
}
