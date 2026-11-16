package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.CourseDAO;
import main.java.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseDAOMongoDB implements CourseDAO {

    private final MongoCollection<Document> courses;

    public CourseDAOMongoDB() {
        courses = MongoConnectionManager.getInstance().getDatabase().getCollection("courses");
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
}
