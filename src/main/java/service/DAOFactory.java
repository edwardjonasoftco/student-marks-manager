package main.java.service;

import main.java.dao.*;

// provides database-independent access to all dao objects
public interface DAOFactory {
    // choose the concrete database family without exposing it to the service.
    // selects a factory for the requested backend
    static DAOFactory forBackend(String backend) {
        if (backend == null || backend.isBlank()) {
            throw new IllegalArgumentException("Database backend must be configured.");
        }

        return switch (backend.trim().toLowerCase()) {
            case "mysql" -> new MySQLDAOFactory();
            case "mongodb", "mongo" -> new MongoDAOFactory();
            default -> throw new IllegalArgumentException(
                    "Unsupported database backend: " + backend + ". Use mysql or mongodb."
            );
        };
    }

    // selects a factory using the configured environment variable
    static DAOFactory fromEnvironment() {
        return forBackend(System.getenv().getOrDefault("STUDENT_MARKS_DB_BACKEND", "mysql"));
    }

    StudentDAO studentDAO();
    CourseDAO courseDAO();
    ModuleDAO moduleDAO();
    LecturerDAO lecturerDAO();
    EnrolmentDAO enrolmentDAO();
    ModuleRegistrationDAO registrationDAO();
    ReportDAO reportDAO();
}
