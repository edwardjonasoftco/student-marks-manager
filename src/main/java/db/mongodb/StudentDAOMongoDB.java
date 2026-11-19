package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

import main.java.dao.StudentDAO;
import main.java.model.Student;

// stores student documents and maps them to domain objects.
public class StudentDAOMongoDB implements StudentDAO {
    private final MongoConnectionManager connectionManager;
    private final MongoCollection<Document> students;

    public StudentDAOMongoDB() {
        // reuse the shared client while keeping the collection local to this dao.
        this.connectionManager = MongoConnectionManager.getInstance();
        this.students = connectionManager.getDatabase().getCollection("students");
    }

    @Override
    public void saveStudent(Student student) {
        try {
            students.insertOne(new Document("studentId", student.getStudentId())
                    .append("firstName", student.getFirstName())
                    .append("lastName", student.getLastName())
                    .append("email", student.getEmail())
                    .append("dob", student.getDob() == null ? null : student.getDob().toString()));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to save student " + student.getStudentId(), exception);
        }
    }

    @Override
    public Student getStudentById(int studentId) {
        try {
            Document document = students.find(Filters.eq("studentId", studentId)).first();
            return document == null ? null : mapStudent(document);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve student " + studentId, exception);
        }
    }

    @Override
    public List<Student> getAllStudents() {
        try {
            // match the ordered results returned by the mysql implementation.
            List<Student> result = new ArrayList<>();
            for (Document document : students.find().sort(Sorts.ascending("studentId"))) {
                result.add(mapStudent(document));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve students", exception);
        }
    }

    private Student mapStudent(Document document) {
        // convert the stored iso date back into the domain date type.
        String dateOfBirth = document.getString("dob");
        return new Student(
                document.getInteger("studentId"),
                document.getString("firstName"),
                document.getString("lastName"),
                document.getString("email"),
                dateOfBirth == null ? null : LocalDate.parse(dateOfBirth)
        );
    }
}
