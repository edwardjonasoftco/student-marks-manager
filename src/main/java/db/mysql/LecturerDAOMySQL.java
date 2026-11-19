package main.java.db.mysql;

import main.java.dao.LecturerDAO;
import main.java.model.Lecturer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LecturerDAOMySQL implements LecturerDAO {

    @Override
    public void saveLecturer(Lecturer lecturer) {
        // persist the lecturer fields using bound parameters.
        String sql = """
                INSERT INTO Lecturer (lecturer_id, first_name, last_name, email)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lecturer.getLecturerId());
            statement.setString(2, lecturer.getLecturerFirstName());
            statement.setString(3, lecturer.getLecturerLastName());
            statement.setString(4, lecturer.getLecturerEmail());
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to save lecturer " + lecturer.getLecturerId(), exception);
        }
    }

    @Override
    public Lecturer getLecturerById(int lecturerId) {
        // use a single-row lookup when validating mark entry.
        String sql = """
                SELECT lecturer_id, first_name, last_name, email
                FROM Lecturer
                WHERE lecturer_id = ?
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, lecturerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                return new Lecturer(
                        resultSet.getInt("lecturer_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email")
                );
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve lecturer " + lecturerId, exception);
        }
    }

    @Override
    public List<Lecturer> getAllLecturers() {
        // keep selector ordering stable across backends.
        String sql = """
                SELECT lecturer_id, first_name, last_name, email
                FROM Lecturer
                ORDER BY lecturer_id
                """;
        List<Lecturer> lecturers = new ArrayList<>();

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                lecturers.add(new Lecturer(
                        resultSet.getInt("lecturer_id"),
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name"),
                        resultSet.getString("email")
                ));
            }
            return lecturers;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve lecturers", exception);
        }
    }
}
