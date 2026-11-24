package main.java.db.mysql;

import main.java.dao.ModuleRegistrationDAO;
import main.java.model.ModuleRegistration;

import java.sql.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ModuleRegistrationDAOMySQL implements ModuleRegistrationDAO {

    @Override
    public void registerStudentToModule(int enrolmentId, String moduleCode, int year) {
        // create an unmarked attempt; marks are entered separately by a lecturer.
        // define the parameterized registration query
        String sql = """
                INSERT INTO Module_Registration (enrolment_id, module_code, year, mark)
                VALUES (?, ?, ?, NULL)
                """;

        // open the connection and release resources automatically
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // bind the registration values to the query parameters
            statement.setInt(1, enrolmentId);
            statement.setString(2, moduleCode);
            statement.setInt(3, year);
            statement.executeUpdate();
        } catch (SQLException exception) {
            // report registration failures
            throw new IllegalStateException("Unable to register enrolment " + enrolmentId
                    + " for module " + moduleCode, exception);
        }
    }

    @Override
    public void enterMark(int lecturerId, int studentId, String moduleCode, int mark) {
        // update the mark for a specific student's registration in a specific module.
        String sql = """
                UPDATE Module_Registration
                SET mark = ?
                WHERE module_code = ?
                AND EXISTS (
                    SELECT 1 FROM Enrolment
                    WHERE Enrolment.enrolment_id = Module_Registration.enrolment_id
                    AND Enrolment.student_id = ?
                )
                AND EXISTS (
                    SELECT 1 FROM Module_Delivery
                    WHERE Module_Delivery.module_code = Module_Registration.module_code
                    AND Module_Delivery.year = Module_Registration.year
                    AND Module_Delivery.lecturer_id = ?
                )
                """;

        // reuse the connection pattern for the mark update
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // bind the mark and registration identifiers to the query
            statement.setInt(1, mark);
            statement.setString(2, moduleCode);
            statement.setInt(3, studentId);
            statement.setInt(4, lecturerId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Lecturer " + lecturerId + " does not deliver module "
                        + moduleCode + " for student " + studentId);
            }
        } catch (SQLException exception) {
            // report mark update failures clearly
            throw new IllegalStateException("Unable to enter mark for lecturer " + lecturerId
                    + " and student " + studentId
                    + " and module " + moduleCode, exception);
        }
    }

    @Override
    public List<ModuleRegistration> getRegistrationsByEnrolment(int enrolmentId) {
        // order results by academic year and module for readable reports.
        // define the query used to retrieve an enrolment's registrations
        String sql = """
                SELECT enrolment_id, module_code, year, mark
                FROM Module_Registration
                WHERE enrolment_id = ?
                ORDER BY year, module_code
                """;
        List<ModuleRegistration> registrations = new ArrayList<>();

        // collect every returned registration
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, enrolmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    // map each database row to a module registration object
                    Integer mark = resultSet.getObject("mark", Integer.class);
                    registrations.add(new ModuleRegistration(
                            resultSet.getInt("enrolment_id"),
                            resultSet.getString("module_code"),
                            resultSet.getInt("year"),
                            mark
                    ));
                }
            }
            return registrations;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve registrations for enrolment " + enrolmentId,
                    exception);
        }
    }
}