package main.java.db.mysql;

import main.java.dao.StudentDAO;
import main.java.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAOMySQL implements StudentDAO {

    // save a new student in the database
    @Override
    public void saveStudent(Student student) {
        // save the nullable date without converting it to a placeholder value.
        // define the parameterized insert query
        String sql = """
                INSERT INTO Student (student_ID, first_name, last_name, email, date_of_birth)
                VALUES (?, ?, ?, ?, ?)
                """;

        // open the connection and release resources automatically
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // bind the student values to the query parameters
            statement.setInt(1, student.getStudentId());
            statement.setString(2, student.getFirstName());
            statement.setString(3, student.getLastName());
            statement.setString(4, student.getEmail());
            statement.setDate(5, student.getDob() == null ? null : Date.valueOf(student.getDob()));
            statement.executeUpdate();
        } catch (SQLException exception) {
            // report database failures
            throw new IllegalStateException("Unable to save student " + student.getStudentId(), exception);
        }
    }

    @Override
    public Student getStudentById(int studentId) {
        // use the primary key for service-layer existence checks.
        // prepare the student lookup statement
        String sql = """
                SELECT student_ID, first_name, last_name, email, date_of_birth
                FROM Student
                WHERE student_ID = ?
                """;

        // execute the lookup query
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, studentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                // map the matching row or return null when absent
                if (resultSet.next()) {
                    return mapStudent(resultSet);
                }
                return null;
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve student " + studentId, exception);
        }
    }

    @Override
    public List<Student> getAllStudents() {
        // return students in id order for stable ui selectors.
        // prepare the student list statement in id order
        String sql = """
                SELECT student_ID, first_name, last_name, email, date_of_birth
                FROM Student
                ORDER BY student_ID
                """;
        List<Student> students = new ArrayList<>();

        // collect every returned student
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                students.add(mapStudent(resultSet));
            }
            return students;
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to retrieve students", exception);
        }
    }

    // map one database row into a student object
    private Student mapStudent(ResultSet resultSet) throws SQLException {
        // read the nullable date as localdate
        java.sql.Date dateOfBirth = resultSet.getDate("date_of_birth");
        return new Student(
                resultSet.getInt("student_ID"),
                resultSet.getString("first_name"),
                resultSet.getString("last_name"),
                resultSet.getString("email"),
                dateOfBirth == null ? null : dateOfBirth.toLocalDate()
        );
    }

}