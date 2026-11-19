package main.java.ui;

import main.java.model.Course;
import main.java.model.Enrolment;
import main.java.model.Lecturer;
import main.java.model.Module;
import main.java.model.ModuleRegistration;
import main.java.model.Student;
import main.java.service.StudentMarksService;

import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class StudentMarksFrame extends JFrame {

    // keep presentation styling consistent across the workflow tabs.
    // application-wide colour palette
    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color PRIMARY = new Color(35, 83, 145);
    private static final Color PRIMARY_DARK = new Color(27, 62, 108);
    private static final Color BORDER = new Color(214, 220, 229);
    private static final Color TEXT = new Color(38, 45, 56);

    private StudentMarksService service;

    // ui components that need updating when the backend changes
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

    // create the main application window
    public StudentMarksFrame() {
        super("Student Marks Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setLocationByPlatform(true);
        getContentPane().setBackground(BACKGROUND);

        initialiseBackend();
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        selectorsReady = true;
        refreshSelectors();
    }

    // build the header with the backend selector and application title
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel backendPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        backendPanel.setOpaque(false);
        JLabel databaseLabel = new JLabel("Database");
        databaseLabel.setForeground(Color.WHITE);
        databaseLabel.setFont(databaseLabel.getFont().deriveFont(Font.BOLD));
        backendPanel.add(databaseLabel);
        styleSelector(backendSelector);
        backendPanel.add(backendSelector);
        backendSelector.addActionListener(event -> switchBackend());

        JLabel title = new JLabel("Student Marks Manager");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        header.add(backendPanel, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        statusLabel.setForeground(new Color(225, 235, 248));
        header.add(statusLabel, BorderLayout.EAST);
        return header;
    }

    // build the main tabbed interface for the application
    private JTabbedPane buildTabs() {
        // group the application workflows into tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(Font.BOLD, 13f));
        tabs.setBackground(BACKGROUND);
        tabs.setForeground(TEXT);
        tabs.addTab("student enrolment", buildEnrolmentTab());
        tabs.addTab("module registration", buildRegistrationTab());
        tabs.addTab("mark entry", buildMarkTab());
        tabs.addTab("reports", buildReportsTab());
        return tabs;
    }

    // build the student and enrolment entry forms
    private JPanel buildEnrolmentTab() {
        // create student and enrolment entry forms
        JPanel panel = new JPanel(new GridLayout(1, 2, 12, 0));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // create the student entry form with placeholder text for each field for guidance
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
            service.registerStudent(
                    parseInt(studentId, "student id"),
                    firstName.getText().trim(),
                    lastName.getText().trim(),
                    email.getText().trim(),
                    dob.getText()
            );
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
        saveEnrolment.addActionListener(event -> runAction(() -> service.createEnrolment(
                parseInt(enrolmentId, "enrolment id"),
                selectedInt(enrolmentStudentSelector, "student id"),
                selectedInt(courseSelector, "course id"),
                academicYear.getText().trim()
        ), () -> refreshSelectors(), "enrolment saved"));
        addButton(enrolmentForm, saveEnrolment);

        panel.add(studentForm);
        panel.add(enrolmentForm);
        return panel;
    }

    // build the module registration form
    private JPanel buildRegistrationTab() {
        // create the module registration form
        JPanel form = createForm("register student on module");
        JTextField year = hintField("2026");
        addField(form, "enrolment id", registrationEnrolmentSelector);
        addField(form, "module code", registrationModuleSelector);
        addField(form, "year", year);

        JButton register = new JButton("register module");
        register.addActionListener(event -> runAction(() -> service.registerStudentToModule(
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
            service.enterMark(
                    selectedInt(markLecturerSelector, "lecturer id"),
                    selectedInt(markStudentSelector, "student id"),
                    selectedString(markModuleSelector, "module code"),
                    parseInt(mark, "mark")
            );
        }, "mark saved"));
        addButton(form, saveMark);
        return wrap(form);
    }

    private JPanel buildReportsTab() {
        // create controls for both reports
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel controls = new JPanel(new GridLayout(1, 5, 8, 0));
        controls.setBackground(BACKGROUND);
        controls.add(new JLabel("student id:"));
        styleSelector(reportStudentSelector);
        controls.add(reportStudentSelector);
        JButton studentReport = new JButton("student results");
        studentReport.addActionListener(event -> runAction(this::showStudentReport, "student report loaded"));
        controls.add(studentReport);
        JButton courseReport = new JButton("course pass report");
        courseReport.addActionListener(event -> runAction(this::showCourseReport, "course report loaded"));
        controls.add(courseReport);
        panel.add(controls, BorderLayout.NORTH);

        reportOutput.setEditable(false);
        reportOutput.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        reportOutput.setForeground(TEXT);
        reportOutput.setBackground(Color.WHITE);
        reportOutput.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        reportOutput.setLineWrap(true);
        reportOutput.setWrapStyleWord(true);
        panel.add(new JScrollPane(reportOutput), BorderLayout.CENTER);
        return panel;
    }

    private void showStudentReport() {
        // display results for the selected student
        List<ModuleRegistration> results = service.getStudentResults(
                selectedInt(reportStudentSelector, "student id")
        );
        StringBuilder output = new StringBuilder();
        // display the report header and column labels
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
        List<Map<String, Object>> report = service.getCoursePassReport();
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
        // rebuild the service so every operation uses the selected backend.
        // create the application service for one database backend
        try {
            service = StudentMarksService.forBackend(backend.toLowerCase());
            statusLabel.setText("connected to " + backend.toLowerCase());
            if (selectorsReady) {
                refreshSelectors();
            }
        } catch (RuntimeException exception) {
            statusLabel.setText("connection failed");
            showError(exception);
        }
    }

    // build a titled form panel
    private JPanel createForm(String title) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BACKGROUND);
        form.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                title,
                javax.swing.border.TitledBorder.LEFT,
                javax.swing.border.TitledBorder.TOP,
                form.getFont().deriveFont(Font.BOLD, 13f),
                PRIMARY
        ));
        return form;
    }

    private static JTextField hintField(String hint) {
        // create a field with non-submitted example text
        return new HintTextField(hint);
    }

    // create a text field that displays example text when empty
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
        if (field instanceof JComboBox<?>) {
            styleSelector((JComboBox<?>) field);
        }
        int row = form.getComponentCount() / 2;
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.gridx = 0;
        constraints.gridy = row;
        JLabel fieldLabel = new JLabel(label + ":");
        fieldLabel.setForeground(TEXT);
        form.add(fieldLabel, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
    }

    // refresh the values in all selectors from the database
    private void refreshSelectors() {
        // reload choices after writes or backend changes.
        try {
            replaceItems(enrolmentStudentSelector, service.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(reportStudentSelector, service.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(courseSelector, service.getAllCourses().stream()
                    .map(Course::getCourseId).toList());
            List<Integer> enrolmentIds = service.getAllEnrolments().stream()
                    .map(Enrolment::getEnrolmentId).toList();
            replaceItems(registrationEnrolmentSelector, enrolmentIds);
            List<String> moduleCodes = service.getAllModules().stream()
                    .map(Module::getModuleCode).toList();
            replaceItems(markStudentSelector, service.getAllStudents().stream()
                    .map(Student::getStudentId).toList());
            replaceItems(markLecturerSelector, service.getAllLecturers().stream()
                    .map(Lecturer::getLecturerId).toList());
            replaceItems(registrationModuleSelector, moduleCodes);
            replaceItems(markModuleSelector, moduleCodes);
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    // replace the items in a selector with new values
    private <T> void replaceItems(JComboBox<T> selector, List<T> values) {
        selector.removeAllItems();
        for (T value : values) {
            selector.addItem(value);
        }
    }

    // get the selected value from a selector and throw an error if nothing is selected
    private int selectedInt(JComboBox<Integer> selector, String name) {
        Integer value = (Integer) selector.getSelectedItem();
        if (value == null) {
            throw new IllegalArgumentException("no " + name + " is available");
        }
        return value;
    }

    // get the selected value from a selector and throw an error if nothing is selected
    private String selectedString(JComboBox<String> selector, String name) {
        String value = (String) selector.getSelectedItem();
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("no " + name + " is available");
        }
        return value;
    }

    // add a button to a form with styling and spacing
    private void addButton(JPanel form, JButton button) {
        styleButton(button);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 5, 5, 5);
        constraints.gridx = 1;
        constraints.gridy = form.getComponentCount() / 2;
        constraints.anchor = GridBagConstraints.WEST;
        form.add(button, constraints);
    }

    // wrap a form in a panel with padding and a background colour
    private JPanel wrap(JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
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

    // show a user-friendly error message for a failed action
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

    // style a button with the colour palette
    private void styleButton(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        button.setFont(button.getFont().deriveFont(Font.BOLD));
    }

    private void styleSelector(JComboBox<?> selector) {
        selector.setFont(selector.getFont().deriveFont(Font.PLAIN, 13f));
        selector.setBackground(Color.WHITE);
        selector.setForeground(TEXT);
    }
}
