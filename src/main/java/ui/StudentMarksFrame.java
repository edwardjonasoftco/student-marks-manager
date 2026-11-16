package main.java.ui;

import main.java.dao.CourseDAO;
import main.java.dao.EnrolmentDAO;
import main.java.dao.LecturerDAO;
import main.java.dao.ModuleDAO;
import main.java.dao.ModuleRegistrationDAO;
import main.java.dao.ReportDAO;
import main.java.dao.StudentDAO;
import main.java.model.Course;
import main.java.model.Enrolment;
import main.java.model.Lecturer;
import main.java.model.Module;
import main.java.model.ModuleRegistration;
import main.java.model.Student;
import main.java.service.DAOFactory;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class StudentMarksFrame extends JFrame {

    private DAOFactory daoFactory;
    private StudentDAO studentDAO;
    private CourseDAO courseDAO;
    private ModuleDAO moduleDAO;
    private LecturerDAO lecturerDAO;
    private EnrolmentDAO enrolmentDAO;
    private ModuleRegistrationDAO registrationDAO;
    private ReportDAO reportDAO;

    private final JLabel statusLabel = new JLabel();
    private final JComboBox<String> backendSelector = new JComboBox<>(new String[]{"MySQL", "MongoDB"});
    private final JComboBox<Integer> enrolmentStudentSelector = new JComboBox<>();
    private final JComboBox<Integer> courseSelector = new JComboBox<>();
    private final JComboBox<Integer> registrationEnrolmentSelector = new JComboBox<>();
    private final JComboBox<String> registrationModuleSelector = new JComboBox<>();
    private final JComboBox<Integer> markStudentSelector = new JComboBox<>();
    private final JComboBox<Integer> markLecturerSelector = new JComboBox<>();
    private final JComboBox<String> markModuleSelector = new JComboBox<>();
    private final JTextArea reportOutput = new JTextArea();
    private final JComboBox<Integer> reportStudentSelector = new JComboBox<>();
    private boolean selectorsReady;

    public StudentMarksFrame() {
        // configure the main application window
        super("student marks manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLocationByPlatform(true);

        initialiseBackend();
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        selectorsReady = true;
        refreshSelectors();
    }

    private JPanel buildHeader() {
        // provide backend selection and connection status
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel backendPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        backendPanel.add(new JLabel("database:"));
        backendPanel.add(backendSelector);
        backendSelector.addActionListener(event -> switchBackend());

        header.add(backendPanel, BorderLayout.WEST);
        header.add(statusLabel, BorderLayout.CENTER);
        return header;
    }

    private JTabbedPane buildTabs() {
        // group the application workflows into tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("student enrolment", buildEnrolmentTab());
        tabs.addTab("module registration", buildRegistrationTab());
        tabs.addTab("mark entry", buildMarkTab());
        tabs.addTab("reports", buildReportsTab());
        return tabs;
    }

    private JPanel buildEnrolmentTab() {
        // create student and enrolment entry forms
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JTextField studentId = hintField("1001");
        JTextField firstName = hintField("Ada");
        JTextField lastName = hintField("Lovelace");
        JTextField email = hintField("ada@example.com");
        JTextField dob = hintField("2000-01-15");
        JPanel studentForm = createForm("register student");
        addField(studentForm, "student id", studentId);
        addField(studentForm, "first name", firstName);
        addField(studentForm, "last name", lastName);
        addField(studentForm, "email", email);
        addField(studentForm, "date of birth", dob);
        JButton saveStudent = new JButton("save student");
        saveStudent.addActionListener(event -> runAction(() -> {
            LocalDate date = dob.getText().isBlank() ? null : LocalDate.parse(dob.getText().trim());
            studentDAO.saveStudent(new Student(
                    parseInt(studentId, "student id"),
                    firstName.getText().trim(),
                    lastName.getText().trim(),
                    email.getText().trim(),
                    date
            ));
        }, this::refreshSelectors, "student saved"));
        addButton(studentForm, saveStudent);

        JTextField enrolmentId = hintField("5001");
        JTextField academicYear = hintField("2026/27");
        JPanel enrolmentForm = createForm("create enrolment");
        addField(enrolmentForm, "enrolment id", enrolmentId);
        addField(enrolmentForm, "student id", enrolmentStudentSelector);
        addField(enrolmentForm, "course id", courseSelector);
        addField(enrolmentForm, "academic year", academicYear);
        JButton saveEnrolment = new JButton("save enrolment");
        saveEnrolment.addActionListener(event -> runAction(() -> enrolmentDAO.saveEnrolment(new Enrolment(
                parseInt(enrolmentId, "enrolment id"),
                selectedInt(enrolmentStudentSelector, "student id"),
                selectedInt(courseSelector, "course id"),
                academicYear.getText().trim()
        )), () -> refreshSelectors(), "enrolment saved"));
        addButton(enrolmentForm, saveEnrolment);

        panel.add(studentForm);
        panel.add(enrolmentForm);
        return panel;
    }

    private JPanel buildRegistrationTab() {
        // create the module registration form
        JPanel form = createForm("register student on module");
        JTextField year = hintField("2026");
        addField(form, "enrolment id", registrationEnrolmentSelector);
        addField(form, "module code", registrationModuleSelector);
        addField(form, "year", year);

        JButton register = new JButton("register module");
        register.addActionListener(event -> runAction(() -> registrationDAO.registerStudentToModule(
                selectedInt(registrationEnrolmentSelector, "enrolment id"),
                selectedString(registrationModuleSelector, "module code"),
                parseInt(year, "year")
        ), "module registration saved"));
        addButton(form, register);
        return wrap(form);
    }

    private JPanel buildMarkTab() {
        // create the mark entry form
        JPanel form = createForm("enter module mark");
        JTextField mark = hintField("75");
        addField(form, "student id", markStudentSelector);
        addField(form, "lecturer id", markLecturerSelector);
        addField(form, "module code", markModuleSelector);
        addField(form, "mark", mark);

        JButton saveMark = new JButton("save mark");
        saveMark.addActionListener(event -> runAction(() -> {
            int value = parseInt(mark, "mark");
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException("mark must be between 0 and 100");
            }
            registrationDAO.enterMark(
                    selectedInt(markLecturerSelector, "lecturer id"),
                    selectedInt(markStudentSelector, "student id"),
                    selectedString(markModuleSelector, "module code"),
                    value
            );
        }, "mark saved"));
        addButton(form, saveMark);
        return wrap(form);
    }

    private JPanel buildReportsTab() {
        // create controls for both reports
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel controls = new JPanel(new GridLayout(1, 5, 8, 0));
        controls.add(new JLabel("student id:"));
        controls.add(reportStudentSelector);
        JButton studentReport = new JButton("student results");
        studentReport.addActionListener(event -> runAction(this::showStudentReport, "student report loaded"));
        controls.add(studentReport);
        JButton courseReport = new JButton("course pass report");
        courseReport.addActionListener(event -> runAction(this::showCourseReport, "course report loaded"));
        controls.add(courseReport);
        panel.add(controls, BorderLayout.NORTH);

        reportOutput.setEditable(false);
        reportOutput.setLineWrap(true);
        reportOutput.setWrapStyleWord(true);
        panel.add(new JScrollPane(reportOutput), BorderLayout.CENTER);
        return panel;
    }

    private void showStudentReport() {
        // display results for the selected student
        List<ModuleRegistration> results = reportDAO.getStudentResults(
                selectedInt(reportStudentSelector, "student id")
        );
        StringBuilder output = new StringBuilder();
        output.append(String.format("%-12s %-12s %-8s %-10s%n", "enrolment", "module", "year", "mark"));
        output.append("-".repeat(48)).append('\n');
        for (ModuleRegistration result : results) {
            output.append(String.format("%-12d %-12s %-8d %-10s%n",
                    result.getEnrollmentId(),
                    result.getModuleCode(),
                    result.getYear(),
                    result.getMark() == null ? "unmarked" : result.getMark()));
        }
        reportOutput.setText(output.toString());
    }

    private void showCourseReport() {
        // display the course pass summary
        List<Map<String, Object>> report = reportDAO.getCoursePassReport();
        StringBuilder output = new StringBuilder();
        output.append(String.format("%-10s %-35s %-18s %-15s%n",
                "course id", "course name", "academic year", "students passed"));
        output.append("-".repeat(82)).append('\n');
        for (Map<String, Object> row : report) {
            output.append(String.format("%-10s %-35s %-18s %-15s%n",
                    row.get("course_id"),
                    row.get("course_name"),
                    row.get("academic_year"),
                    row.get("students_passed")));
        }
        reportOutput.setText(output.toString());
    }

    private void initialiseBackend() {
        // use the configured backend when the application starts
        String backend = System.getenv().getOrDefault("STUDENT_MARKS_DB_BACKEND", "mysql");
        backendSelector.setSelectedItem(backend.equalsIgnoreCase("mongodb") ? "MongoDB" : "MySQL");
        setBackend(backendSelector.getSelectedItem().toString());
    }

    private void switchBackend() {
        // rebuild dao references for the selected backend
        setBackend(backendSelector.getSelectedItem().toString());
    }

    private void setBackend(String backend) {
        // create the dao set for one database backend
        try {
            daoFactory = DAOFactory.forBackend(backend.toLowerCase());
            studentDAO = daoFactory.studentDAO();
            courseDAO = daoFactory.courseDAO();
            moduleDAO = daoFactory.moduleDAO();
            lecturerDAO = daoFactory.lecturerDAO();
            enrolmentDAO = daoFactory.enrolmentDAO();
            registrationDAO = daoFactory.registrationDAO();
            reportDAO = daoFactory.reportDAO();
            statusLabel.setText("connected to " + backend.toLowerCase());
            if (selectorsReady) {
                refreshSelectors();
            }
        } catch (RuntimeException exception) {
            statusLabel.setText("connection failed");
            showError(exception);
        }
    }

    private JPanel createForm(String title) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder(title));
        return form;
    }

    private static JTextField hintField(String hint) {
        // create a field with non-submitted example text
        return new HintTextField(hint);
    }

    private static class HintTextField extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String hint;

        private HintTextField(String hint) {
            this.hint = hint;
            setToolTipText("example: " + hint);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getText().isEmpty()) {
                Insets insets = getInsets();
                graphics.setColor(new Color(190, 190, 190));
                graphics.drawString(hint, insets.left, getBaseline(getHeight(), getHeight()));
            }
        }
    }

    private void addField(JPanel form, String label, JTextField field) {
        addField(form, label, (JComponent) field);
    }

    private void addField(JPanel form, String label, JComponent field) {
        int row = form.getComponentCount() / 2;
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        constraints.gridy = row;
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
    }

    private void refreshSelectors() {
        try {
            replaceItems(enrolmentStudentSelector, studentDAO.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(reportStudentSelector, studentDAO.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(courseSelector, courseDAO.getAllCourses().stream()
                    .map(Course::getCourseId).toList());
            List<Integer> enrolmentIds = enrolmentDAO.getAllEnrolments().stream()
                    .map(Enrolment::getEnrolmentId).toList();
            replaceItems(registrationEnrolmentSelector, enrolmentIds);
            List<String> moduleCodes = moduleDAO.getAllModules().stream()
                    .map(Module::getModuleCode).toList();
            replaceItems(markStudentSelector, studentDAO.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(markLecturerSelector, lecturerDAO.getAllLecturers().stream()
                    .map(Lecturer::getLecturerId).toList());
            replaceItems(registrationModuleSelector, moduleCodes);
            replaceItems(markModuleSelector, moduleCodes);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private <T> void replaceItems(JComboBox<T> selector, List<T> values) {
        selector.removeAllItems();
        for (T value : values) {
            selector.addItem(value);
        }
    }

    private int selectedInt(JComboBox<Integer> selector, String name) {
        Integer value = (Integer) selector.getSelectedItem();
        if (value == null) {
            throw new IllegalArgumentException("no " + name + " is available");
        }
        return value;
    }

    private String selectedString(JComboBox<String> selector, String name) {
        String value = (String) selector.getSelectedItem();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("no " + name + " is available");
        }
        return value;
    }

    private void addButton(JPanel form, JButton button) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 5, 5, 5);
        constraints.gridx = 1;
        constraints.gridy = form.getComponentCount() / 2;
        constraints.anchor = GridBagConstraints.WEST;
        form.add(button, constraints);
    }

    private JPanel wrap(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        wrapper.add(content, BorderLayout.NORTH);
        return wrapper;
    }

    private int parseInt(JTextField field, String name) {
        // validate numeric form input
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(name + " must be a whole number", exception);
        }
    }

    private void runAction(Runnable action, String successMessage) {
        runAction(action, null, successMessage);
    }

    private void runAction(Runnable action, Runnable afterAction, String successMessage) {
        // run a ui action and show failures consistently
        try {
            action.run();
            if (afterAction != null) {
                afterAction.run();
            }
            statusLabel.setText(successMessage);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void showError(RuntimeException exception) {
        Throwable cause = exception.getCause();
        String message = exception.getMessage() == null
                ? exception.getClass().getSimpleName()
                : exception.getMessage();
        if (cause != null && cause.getMessage() != null) {
            message += "\n\nreason: " + cause.getMessage();
        }
        JOptionPane.showMessageDialog(this, message, "operation failed", JOptionPane.ERROR_MESSAGE);
    }
}
