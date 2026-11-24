package main.java.service;

import main.java.dao.*;
import main.java.model.*;
import main.java.model.Module;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class StudentMarksService {
    // centralise business rules so both database backends behave alike.
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;
    private final ModuleDAO moduleDAO;
    private final LecturerDAO lecturerDAO;
    private final EnrolmentDAO enrolmentDAO;
    private final ModuleRegistrationDAO registrationDAO;
    private final ReportDAO reportDAO;

    // wire the databases daos behind the application service
    public StudentMarksService(DAOFactory daoFactory) {
        studentDAO = daoFactory.studentDAO();
        courseDAO = daoFactory.courseDAO();
        moduleDAO = daoFactory.moduleDAO();
        lecturerDAO = daoFactory.lecturerDAO();
        enrolmentDAO = daoFactory.enrolmentDAO();
        registrationDAO = daoFactory.registrationDAO();
        reportDAO = daoFactory.reportDAO();
    }

    // create a service for the selected database backend
    public static StudentMarksService forBackend(String backend) {
        return new StudentMarksService(DAOFactory.forBackend(backend));
    }

    // validate and save a new student
    public void registerStudent(int studentId, String firstName, String lastName,
                                String email, String dateOfBirth) {
        requirePositive(studentId, "student id");
        LocalDate parsedDate = parseDate(dateOfBirth);
        studentDAO.saveStudent(new Student(
                studentId,
                requireText(firstName, "first name"),
                requireText(lastName, "last name"),
                requireText(email, "email"),
                parsedDate
        ));
    }

    // verify referenced records before creating an enrolment
    public void createEnrolment(int enrolmentId, int studentId, int courseId, String academicYear) {
        requirePositive(enrolmentId, "enrolment id");
        requirePositive(studentId, "student id");
        requirePositive(courseId, "course id");
        String year = requireText(academicYear, "academic year");
        if (studentDAO.getStudentById(studentId) == null) {
            throw new IllegalArgumentException("student " + studentId + " does not exist");
        }
        if (courseDAO.getAllCourses().stream().noneMatch(course -> course.getCourseId() == courseId)) {
            throw new IllegalArgumentException("course " + courseId + " does not exist");
        }
        enrolmentDAO.saveEnrolment(new Enrolment(enrolmentId, studentId, courseId, year));
    }

    // verify the enrolment and module before registering the student
    public void registerStudentToModule(int enrolmentId, String moduleCode, int year) {
        // validate the course relationship before creating the registration.
        requirePositive(enrolmentId, "enrolment id");
        requirePositive(year, "year");
        String code = requireText(moduleCode, "module code");
        if (enrolmentDAO.getEnrolmentById(enrolmentId) == null) {
            throw new IllegalArgumentException("enrolment " + enrolmentId + " does not exist");
        }
        if (moduleDAO.getModuleByCode(code) == null) {
            throw new IllegalArgumentException("module " + code + " does not exist");
        }
        // verify that the module is part of the course associated with the enrolment.
        Enrolment enrolment = enrolmentDAO.getEnrolmentById(enrolmentId);
        if (!courseDAO.hasModule(enrolment.getCourseId(), code)) {
            throw new IllegalArgumentException("module " + code
                    + " is not part of course " + enrolment.getCourseId());
        }
        registrationDAO.registerStudentToModule(enrolmentId, code, year);
    }

    // validate the mark and referenced records before updating it
    public void enterMark(int lecturerId, int studentId, String moduleCode, int mark) {
        // validate identity and range before delegating the update to the dao.
        requirePositive(lecturerId, "lecturer id");
        requirePositive(studentId, "student id");
        String code = requireText(moduleCode, "module code");
        if (mark < 0 || mark > 100) {
            throw new IllegalArgumentException("mark must be between 0 and 100");
        }
        if (lecturerDAO.getLecturerById(lecturerId) == null) {
            throw new IllegalArgumentException("lecturer " + lecturerId + " does not exist");
        }
        if (studentDAO.getStudentById(studentId) == null) {
            throw new IllegalArgumentException("student " + studentId + " does not exist");
        }
        if (moduleDAO.getModuleByCode(code) == null) {
            throw new IllegalArgumentException("module " + code + " does not exist");
        }
        registrationDAO.enterMark(lecturerId, studentId, code, mark);
    }

    // retrieve all records of a given type from the database
    public List<Student> getAllStudents() {
        return studentDAO.getAllStudents();
    }

    public List<Course> getAllCourses() {
        return courseDAO.getAllCourses();
    }

    public List<Module> getAllModules() {
        return moduleDAO.getAllModules();
    }

    public List<Lecturer> getAllLecturers() {
        return lecturerDAO.getAllLecturers();
    }

    public List<Enrolment> getAllEnrolments() {
        return enrolmentDAO.getAllEnrolments();
    }

    public List<ModuleRegistration> getStudentResults(int studentId) {
        requirePositive(studentId, "student id");
        return reportDAO.getStudentResults(studentId);
    }

    public List<Map<String, Object>> getCoursePassReport() {
        return reportDAO.getCoursePassReport();
    }

    // reject missing or whitespace-only form values
    private static String requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
        return value.trim();
    }

    // reject identifiers and years that cannot refer to database records
    private static void requirePositive(int value, String name) {
        if (value <= 0) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }

    // keep date parsing and its user-facing error in the service layer
    private static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("date of birth must use YYYY-MM-DD", exception);
        }
    }
}
