package main.java.db.mysql;

import main.java.dao.CourseDAO;
import main.java.model.Course;

import java.sql.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CourseDAOMySQL implements CourseDAO {

    @Override
    public void saveCourse(Course course) {
        // define the parameterized insert query
        String sql = """
                INSERT INTO Course (course_id, course_name, year)
                VALUES (?, ?, ?)
                """;

        // open the connection and release resources automatically
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // bind the course values to the query parameters
            statement.setInt(1, course.getCourseId());
            statement.setString(2, course.getCourseName());
            statement.setInt(3, course.getCourseYear());
            statement.executeUpdate();
        } catch (SQLException exception) {
            // report course retrieval failures clearly
            throw new IllegalStateException("Unable to save course " + course.getCourseId(), exception);
        }
    }

    @Override
    public List<Course> getAllCourses() {
        // define the query used to retrieve courses in id order
        String sql = """
                SELECT course_id, course_name, year
                FROM Course
                ORDER BY course_id
                """;
        List<Course> courses = new ArrayList<>();

        // collect every returned course
        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                // map each database row to a course object
                courses.add(new Course(
                        resultSet.getInt("course_id"),
                        resultSet.getString("course_name"),
                        resultSet.getInt("year")
                ));
            }
            return courses;
        } catch (SQLException exception) {
            // report database failures clearly
            throw new IllegalStateException("Unable to retrieve courses", exception);
        }
    }

    @Override
    public boolean hasModule(int courseId, String moduleCode) {
        // verify the course-module relationship before registration.
        String sql = """
                SELECT 1
                FROM Course_Module
                WHERE course_id = ? AND module_code = ?
                """;

        try (Connection connection = MySQLConnectionManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, courseId);
            statement.setString(2, moduleCode);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException exception) {
            throw new IllegalStateException("Unable to verify module " + moduleCode
                    + " for course " + courseId, exception);
        }
    }
}