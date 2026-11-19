package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.CourseDAO;
import main.java.model.Course;

import java.util.ArrayList;
import java.util.List;

// stores courses and checks their module relationships in mongodb.
public class CourseDAOMongoDB implements CourseDAO {

    private final MongoCollection<Document> courses;
    private final MongoCollection<Document> courseModules;

    public CourseDAOMongoDB() {
        // keep each collection reference ready for the dao operations.
        courses = MongoConnectionManager.getInstance().getDatabase().getCollection("courses");
        courseModules = MongoConnectionManager.getInstance().getDatabase().getCollection("courseModules");
    }

    @Override
    public void saveCourse(Course course) {
        try {
            courses.insertOne(new Document("courseId", course.getCourseId())
                    .append("courseName", course.getCourseName())
                    .append("courseYear", course.getCourseYear()));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to save course " + course.getCourseId(), exception);
        }
    }

    @Override
    public List<Course> getAllCourses() {
        try {
            // sort by identifier so both backends return a stable order.
            List<Course> result = new ArrayList<>();
            for (Document document : courses.find().sort(Sorts.ascending("courseId"))) {
                result.add(new Course(
                        document.getInteger("courseId"),
                        document.getString("courseName"),
                        document.getInteger("courseYear")
                ));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve courses", exception);
        }
    }

    @Override
    public boolean hasModule(int courseId, String moduleCode) {
        try {
            // a matching relationship document proves the module belongs to the course.
            return courseModules.find(Filters.and(
                    Filters.eq("courseId", courseId),
                    Filters.eq("moduleCode", moduleCode)
            )).first() != null;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to verify module " + moduleCode
                    + " for course " + courseId, exception);
        }
    }
}
