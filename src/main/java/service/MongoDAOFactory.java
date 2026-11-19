package main.java.service;

import main.java.dao.*;
import main.java.db.mongodb.*;

// concrete factory for mongodb database backend
// creates the mongodb implementations behind the shared dao interfaces.
public class MongoDAOFactory implements DAOFactory {

    @Override
    public StudentDAO studentDAO() {
        return new StudentDAOMongoDB();
    }

    @Override
    public CourseDAO courseDAO() {
        return new CourseDAOMongoDB();
    }

    @Override
    public ModuleDAO moduleDAO() {
        return new ModuleDAOMongoDB();
    }

    @Override
    public LecturerDAO lecturerDAO() {
        return new LecturerDAOMongoDB();
    }

    @Override
    public EnrolmentDAO enrolmentDAO() {
        return new EnrolmentDAOMongoDB();
    }

    @Override
    public ModuleRegistrationDAO registrationDAO() {
        return new ModuleRegistrationDAOMongoDB();
    }

    @Override
    public ReportDAO reportDAO() {
        return new ReportDAOMongoDB();
    }
}
