package main.java.service;

import main.java.dao.*;
import main.java.db.mysql.*;

// concrete factory for mysql database backend
// creates the mysql implementations behind the shared dao interfaces.
public class MySQLDAOFactory implements DAOFactory {

    @Override
    public StudentDAO studentDAO() {
        return new StudentDAOMySQL();
    }

    @Override
    public CourseDAO courseDAO() {
        return new CourseDAOMySQL();
    }

    @Override
    public ModuleDAO moduleDAO() {
        return new ModuleDAOMySQL();
    }

    @Override
    public LecturerDAO lecturerDAO() {
        return new LecturerDAOMySQL();
    }

    @Override
    public EnrolmentDAO enrolmentDAO() {
        return new EnrolmentDAOMySQL();
    }

    @Override
    public ModuleRegistrationDAO registrationDAO() {
        return new ModuleRegistrationDAOMySQL();
    }

    @Override
    public ReportDAO reportDAO() {
        return new ReportDAOMySQL();
    }
}
