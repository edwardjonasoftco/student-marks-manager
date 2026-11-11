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
                           year VARCHAR(255),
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