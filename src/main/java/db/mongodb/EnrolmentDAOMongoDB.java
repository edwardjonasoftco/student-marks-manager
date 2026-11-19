package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.EnrolmentDAO;
import main.java.model.Enrolment;

import java.util.ArrayList;
import java.util.List;

// stores enrolments linking students to courses.
public class EnrolmentDAOMongoDB implements EnrolmentDAO {

    private final MongoCollection<Document> enrolments;

    public EnrolmentDAOMongoDB() {
        enrolments = MongoConnectionManager.getInstance().getDatabase().getCollection("enrolments");
    }

    @Override
    public void saveEnrolment(Enrolment enrolment) {
        try {
            enrolments.insertOne(new Document("enrolmentId", enrolment.getEnrolmentId())
                    .append("studentId", enrolment.getStudentId())
                    .append("courseId", enrolment.getCourseId())
                    .append("academicYear", enrolment.getAcademicYear()));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to save enrolment " + enrolment.getEnrolmentId(), exception);
        }
    }

    @Override
    public Enrolment getEnrolmentById(int enrolmentId) {
        try {
            Document document = enrolments.find(Filters.eq("enrolmentId", enrolmentId)).first();
            return document == null ? null : mapEnrolment(document);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve enrolment " + enrolmentId, exception);
        }
    }

    @Override
    public List<Enrolment> getAllEnrolments() {
        try {
            // return identifiers in the same order as the mysql dao.
            List<Enrolment> result = new ArrayList<>();
            for (Document document : enrolments.find().sort(Sorts.ascending("enrolmentId"))) {
                result.add(mapEnrolment(document));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve enrolments", exception);
        }
    }

    private Enrolment mapEnrolment(Document document) {
        // keep document-to-model conversion in one place.
        return new Enrolment(
                document.getInteger("enrolmentId"),
                document.getInteger("studentId"),
                document.getInteger("courseId"),
                document.getString("academicYear")
        );
    }
}
