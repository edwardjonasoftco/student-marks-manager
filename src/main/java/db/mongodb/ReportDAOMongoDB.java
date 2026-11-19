package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import org.bson.Document;

import main.java.dao.ReportDAO;
import main.java.model.ModuleRegistration;

import java.util.*;

// builds reports by combining related mongodb collections in memory.
public class ReportDAOMongoDB implements ReportDAO {

    private final MongoConnectionManager connectionManager;
    private final MongoCollection<Document> enrolments;
    private final MongoCollection<Document> moduleRegistrations;
    private final MongoCollection<Document> courses;

    public ReportDAOMongoDB() {
        this.connectionManager = MongoConnectionManager.getInstance();
        this.enrolments = connectionManager.getDatabase().getCollection("enrolments");
        this.moduleRegistrations = connectionManager.getDatabase().getCollection("moduleRegistrations");
        this.courses = connectionManager.getDatabase().getCollection("courses");
    }

    @Override
    public List<ModuleRegistration> getStudentResults(int studentId) {
        try {
            // resolve enrolments first because registrations store enrolment ids.
            List<Integer> enrolmentIds = new ArrayList<>();
            for (Document enrolment : enrolments.find(Filters.eq("studentId", studentId))) {
                enrolmentIds.add(enrolment.getInteger("enrolmentId"));
            }

            List<ModuleRegistration> results = new ArrayList<>();
            if (enrolmentIds.isEmpty()) {
                return results;
            }

            for (Document registration : moduleRegistrations.find(
                    Filters.in("enrolmentId", enrolmentIds))
                    .sort(Sorts.orderBy(Sorts.ascending("year"), Sorts.ascending("moduleCode")))) {
                results.add(new ModuleRegistration(
                        registration.getInteger("enrolmentId"),
                        registration.getString("moduleCode"),
                        registration.getInteger("year"),
                        registration.getInteger("mark")
                ));
            }
            return results;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve results for student " + studentId, exception);
        }
    }

    @Override
    public List<Map<String, Object>> getCoursePassReport() {
        try {
            // cache related documents so the report can perform its joins locally.
            Map<Integer, Document> courseDocuments = new HashMap<>();
            for (Document course : courses.find().sort(Sorts.ascending("courseId"))) {
                courseDocuments.put(course.getInteger("courseId"), course);
            }

            Map<Integer, Document> enrolmentDocuments = new HashMap<>();
            for (Document enrolment : enrolments.find()) {
                enrolmentDocuments.put(enrolment.getInteger("enrolmentId"), enrolment);
            }

            Map<ReportKey, Set<Integer>> passedStudents = new HashMap<>();
            for (Document registration : moduleRegistrations.find()) {
                // count each student once per course and academic year.
                Integer mark = registration.getInteger("mark");
                if (mark == null || mark < 40) {
                    continue;
                }

                Document enrolment = enrolmentDocuments.get(registration.getInteger("enrolmentId"));
                if (enrolment == null) {
                    continue;
                }

                ReportKey key = new ReportKey(
                        enrolment.getInteger("courseId"),
                        enrolment.getString("academicYear")
                );
                passedStudents.computeIfAbsent(key, ignored -> new HashSet<>())
                        .add(enrolment.getInteger("studentId"));
            }

            List<ReportKey> keys = new ArrayList<>();
            for (Integer courseId : courseDocuments.keySet()) {
                boolean hasEnrolment = false;
                for (Document enrolment : enrolmentDocuments.values()) {
                    if (courseId.equals(enrolment.getInteger("courseId"))) {
                        hasEnrolment = true;
                        ReportKey key = new ReportKey(courseId, enrolment.getString("academicYear"));
                        passedStudents.computeIfAbsent(key, ignored -> new HashSet<>());
                    }
                }
                if (!hasEnrolment) {
                    passedStudents.computeIfAbsent(new ReportKey(courseId, null), ignored -> new HashSet<>());
                }
            }

            keys.addAll(passedStudents.keySet());
            keys.sort(Comparator.comparingInt(ReportKey::courseId)
                    .thenComparing(ReportKey::academicYear, Comparator.nullsFirst(Comparator.naturalOrder())));

            List<Map<String, Object>> report = new ArrayList<>();
            for (ReportKey key : keys) {
                Document course = courseDocuments.get(key.courseId());
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("course_id", key.courseId());
                row.put("course_name", course.getString("courseName"));
                row.put("academic_year", key.academicYear());
                row.put("students_passed", passedStudents.get(key).size());
                report.add(row);
            }
            return report;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve the course pass report", exception);
        }
    }

    private record ReportKey(int courseId, String academicYear) {
    }

}