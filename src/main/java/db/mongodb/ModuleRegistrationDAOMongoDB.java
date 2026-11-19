package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;

import main.java.dao.ModuleRegistrationDAO;
import main.java.model.ModuleRegistration;

import java.util.ArrayList;
import java.util.List;

// stores registrations and applies marks to matching module attempts.
public class ModuleRegistrationDAOMongoDB implements ModuleRegistrationDAO {

    private final MongoCollection<Document> moduleRegistrations;
    private final MongoCollection<Document> enrolments;
    private final MongoCollection<Document> moduleDeliveries;

    public ModuleRegistrationDAOMongoDB() {
        // keep related collections available for the mark update lookup.
        moduleRegistrations = MongoConnectionManager.getInstance().getDatabase()
                .getCollection("moduleRegistrations");
        enrolments = MongoConnectionManager.getInstance().getDatabase().getCollection("enrolments");
        moduleDeliveries = MongoConnectionManager.getInstance().getDatabase().getCollection("moduleDeliveries");
    }

    @Override
    public void registerStudentToModule(int enrolmentId, String moduleCode, int year) {
        try {
            moduleRegistrations.insertOne(new Document("enrolmentId", enrolmentId)
                    .append("moduleCode", moduleCode)
                    .append("year", year)
                    .append("mark", null));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to register enrolment " + enrolmentId
                    + " for module " + moduleCode, exception);
        }
    }

    @Override
    public void enterMark(int lecturerId, int studentId, String moduleCode, int mark) {
        try {
            // resolve the student's enrolments before updating their registration.
            List<Integer> enrolmentIds = new ArrayList<>();
            for (Document enrolment : enrolments.find(Filters.eq("studentId", studentId))) {
                enrolmentIds.add(enrolment.getInteger("enrolmentId"));
            }
            if (enrolmentIds.isEmpty()) {
                throw new IllegalStateException("No enrolment found for student " + studentId);
            }
            List<Integer> deliveryYears = new ArrayList<>();
            for (Document delivery : moduleDeliveries.find(Filters.and(
                    Filters.eq("lecturerId", lecturerId),
                    Filters.eq("moduleCode", moduleCode)
            ))) {
                deliveryYears.add(delivery.getInteger("year"));
            }
            if (deliveryYears.isEmpty()) {
                throw new IllegalStateException("Lecturer " + lecturerId + " does not deliver module "
                        + moduleCode + " for student " + studentId);
            }
            UpdateResult result = moduleRegistrations.updateMany(
                    // match the student's registration to the lecturer's delivery year.
                    Filters.and(
                            Filters.in("enrolmentId", enrolmentIds),
                            Filters.eq("moduleCode", moduleCode),
                            Filters.in("year", deliveryYears)
                    ),
                    Updates.set("mark", mark)
            );
            if (result.getMatchedCount() == 0) {
                throw new IllegalStateException("No registration found for student " + studentId
                        + " and module " + moduleCode);
            }
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to enter mark for lecturer " + lecturerId
                    + ", student " + studentId
                    + " and module " + moduleCode, exception);
        }
    }

    @Override
    public List<ModuleRegistration> getRegistrationsByEnrolment(int enrolmentId) {
        try {
            // return registrations in academic order for consistent reports.
            List<ModuleRegistration> result = new ArrayList<>();
            for (Document document : moduleRegistrations.find(Filters.eq("enrolmentId", enrolmentId))
                    .sort(Sorts.orderBy(Sorts.ascending("year"), Sorts.ascending("moduleCode")))) {
                Integer mark = document.getInteger("mark");
                result.add(new ModuleRegistration(
                        document.getInteger("enrolmentId"),
                        document.getString("moduleCode"),
                        document.getInteger("year"),
                    mark
                ));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve registrations for enrolment " + enrolmentId,
                    exception);
        }
    }
}
