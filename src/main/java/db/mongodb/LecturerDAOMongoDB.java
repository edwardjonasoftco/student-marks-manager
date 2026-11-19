package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.LecturerDAO;
import main.java.model.Lecturer;

import java.util.ArrayList;
import java.util.List;

// stores lecturer records used to authorise mark entry.
public class LecturerDAOMongoDB implements LecturerDAO {

    private final MongoCollection<Document> lecturers;

    public LecturerDAOMongoDB() {
        lecturers = MongoConnectionManager.getInstance().getDatabase().getCollection("lecturers");
    }

    @Override
    public void saveLecturer(Lecturer lecturer) {
        try {
            lecturers.insertOne(new Document("lecturerId", lecturer.getLecturerId())
                    .append("firstName", lecturer.getLecturerFirstName())
                    .append("lastName", lecturer.getLecturerLastName())
                    .append("email", lecturer.getLecturerEmail()));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to save lecturer " + lecturer.getLecturerId(), exception);
        }
    }

    @Override
    public Lecturer getLecturerById(int lecturerId) {
        try {
            Document document = lecturers.find(Filters.eq("lecturerId", lecturerId)).first();
            return document == null ? null : mapLecturer(document);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve lecturer " + lecturerId, exception);
        }
    }

    @Override
    public List<Lecturer> getAllLecturers() {
        try {
            // keep lecturer selectors stable across database backends.
            List<Lecturer> result = new ArrayList<>();
            for (Document document : lecturers.find().sort(Sorts.ascending("lecturerId"))) {
                result.add(mapLecturer(document));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve lecturers", exception);
        }
    }

    private Lecturer mapLecturer(Document document) {
        // isolate field mapping from the query methods.
        return new Lecturer(
                document.getInteger("lecturerId"),
                document.getString("firstName"),
                document.getString("lastName"),
                document.getString("email")
        );
    }
}
