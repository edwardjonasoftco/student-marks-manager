package main.java.db.mongodb;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import org.bson.Document;

import main.java.dao.ModuleRegistrationDAO;
import main.java.model.ModuleRegistration;

import java.util.ArrayList;
import java.util.List;

public class ModuleRegistrationDAOMongoDB implements ModuleRegistrationDAO {

    private final MongoCollection<Document> moduleRegistrations;

    public ModuleRegistrationDAOMongoDB() {
        moduleRegistrations = MongoConnectionManager.getInstance().getDatabase()
                .getCollection("moduleRegistrations");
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
    public void enterMark(int enrolmentId, String moduleCode, int mark) {
        try {
            moduleRegistrations.updateOne(
                    Filters.and(
                            Filters.eq("enrolmentId", enrolmentId),
                            Filters.eq("moduleCode", moduleCode)
                    ),
                    Updates.set("mark", mark)
            );
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to enter mark for enrolment " + enrolmentId
                    + " and module " + moduleCode, exception);
        }
    }

    @Override
    public List<ModuleRegistration> getRegistrationsByEnrolment(int enrolmentId) {
        try {
            List<ModuleRegistration> result = new ArrayList<>();
            for (Document document : moduleRegistrations.find(Filters.eq("enrolmentId", enrolmentId))
                    .sort(Sorts.orderBy(Sorts.ascending("year"), Sorts.ascending("moduleCode")))) {
                Integer mark = document.getInteger("mark");
                result.add(new ModuleRegistration(
                        document.getInteger("enrolmentId"),
                        document.getString("moduleCode"),
                        document.getInteger("year"),
                        mark == null ? 0 : mark
                ));
            }
            return result;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to retrieve registrations for enrolment " + enrolmentId,
                    exception);
        }
    }
}
