package main.java.dao;

import main.java.model.Course;
import java.util.List;

// defines course persistence operations.
public interface CourseDAO {
    // saves a new course in the database.
    void saveCourse(Course course);

    // retrieves all registered courses.
    List<Course> getAllCourses();

    // checks whether a module belongs to a course.
    boolean hasModule(int courseId, String moduleCode);
}