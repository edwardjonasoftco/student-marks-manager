CREATE DATABASE IF NOT EXISTS student_marks_db;
USE student_marks_db;

CREATE TABLE Student (
    student_ID INT PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255),
    date_of_birth DATE
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(255),
    year INT
);

CREATE TABLE Module (
    module_code VARCHAR(255) PRIMARY KEY,
    title VARCHAR(255),
    cat_points INT
);

CREATE TABLE Lecturer (
    lecturer_id INT PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    email VARCHAR(255)
);

CREATE TABLE Enrolment (
    enrolment_id INT PRIMARY KEY,
    student_id INT,
    course_id INT,
    academicYear VARCHAR(255),
    FOREIGN KEY (student_id) REFERENCES Student(student_ID),
    FOREIGN KEY (course_id) REFERENCES Course(course_id)
);

CREATE TABLE Course_Module (
    course_id INT,
    module_code VARCHAR(255),
    PRIMARY KEY (course_id, module_code),
    FOREIGN KEY (course_id) REFERENCES Course(course_id),
    FOREIGN KEY (module_code) REFERENCES Module(module_code)
);

CREATE TABLE Module_Delivery (
    lecturer_id INT,
    module_code VARCHAR(255),
    year INT,
    PRIMARY KEY (lecturer_id, module_code),
    FOREIGN KEY (lecturer_id) REFERENCES Lecturer(lecturer_id),
    FOREIGN KEY (module_code) REFERENCES Module(module_code)
);

CREATE TABLE Module_Registration (
    enrolment_id INT,
    module_code VARCHAR(255),
    year INT,
    mark INT,
    PRIMARY KEY (enrolment_id, module_code),
    FOREIGN KEY (enrolment_id) REFERENCES Enrolment(enrolment_id),
    FOREIGN KEY (module_code) REFERENCES Module(module_code)
);

INSERT INTO Student VALUES
(1001, 'Amelia', 'Hughes', 'amelia.hughes@example.com', '2003-03-14'),
(1002, 'Oliver', 'Bennett', 'oliver.bennett@example.com', '2002-11-02'),
(1003, 'Priya', 'Patel', 'priya.patel@example.com', '2004-01-27');

INSERT INTO Course VALUES
(1, 'BSc Computer Science', 3),
(2, 'BSc Software Engineering', 3);

INSERT INTO Module VALUES
('CT4001', 'Programming Fundamentals', 20),
('CT5002', 'Database Systems', 20),
('CT6049', 'Distributed Database Management and Data Warehousing', 20);

INSERT INTO Lecturer VALUES
(501, 'Helen', 'Carter', 'helen.carter@example.ac.uk'),
(502, 'Marcus', 'Webb', 'marcus.webb@example.ac.uk');

INSERT INTO Course_Module VALUES
(1, 'CT4001'), (1, 'CT5002'), (1, 'CT6049'),
(2, 'CT4001'), (2, 'CT6049');

INSERT INTO Module_Delivery VALUES
(501, 'CT4001', 1),
(502, 'CT5002', 2),
(502, 'CT6049', 3);

INSERT INTO Enrolment VALUES
(1, 1001, 1, '2024/25'),
(2, 1002, 1, '2024/25'),
(3, 1003, 2, '2025/26');

INSERT INTO Module_Registration VALUES
(1, 'CT4001', 1, 72),
(1, 'CT5002', 2, 65),
(2, 'CT4001', 1, 35),
(2, 'CT5002', 2, NULL),
(3, 'CT4001', 1, 55),
(3, 'CT6049', 3, 48);
