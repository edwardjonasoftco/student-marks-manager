db = db.getSiblingDB("student_marks");
db.dropDatabase();

db.students.createIndex({ studentId: 1 }, { unique: true });
db.courses.createIndex({ courseId: 1 }, { unique: true });
db.modules.createIndex({ moduleCode: 1 }, { unique: true });
db.lecturers.createIndex({ lecturerId: 1 }, { unique: true });
db.enrolments.createIndex({ enrolmentId: 1 }, { unique: true });
db.courseModules.createIndex({ courseId: 1, moduleCode: 1 }, { unique: true });
db.moduleDeliveries.createIndex({ lecturerId: 1, moduleCode: 1 }, { unique: true });
db.moduleRegistrations.createIndex({ enrolmentId: 1, moduleCode: 1 }, { unique: true });

db.students.insertMany([
    { studentId: 1001, firstName: "Amelia", lastName: "Hughes", email: "amelia.hughes@example.com", dob: "2003-03-14" },
    { studentId: 1002, firstName: "Oliver", lastName: "Bennett", email: "oliver.bennett@example.com", dob: "2002-11-02" },
    { studentId: 1003, firstName: "Priya", lastName: "Patel", email: "priya.patel@example.com", dob: "2004-01-27" }
]);

db.courses.insertMany([
    { courseId: 1, courseName: "BSc Computer Science", courseYear: 3 },
    { courseId: 2, courseName: "BSc Software Engineering", courseYear: 3 }
]);

db.modules.insertMany([
    { moduleCode: "CT4001", title: "Programming Fundamentals", catPoints: 20 },
    { moduleCode: "CT5002", title: "Database Systems", catPoints: 20 },
    { moduleCode: "CT6049", title: "Distributed Database Management and Data Warehousing", catPoints: 20 }
]);

db.lecturers.insertMany([
    { lecturerId: 501, firstName: "Helen", lastName: "Carter", email: "helen.carter@example.ac.uk" },
    { lecturerId: 502, firstName: "Marcus", lastName: "Webb", email: "marcus.webb@example.ac.uk" }
]);

db.courseModules.insertMany([
    { courseId: 1, moduleCode: "CT4001" },
    { courseId: 1, moduleCode: "CT5002" },
    { courseId: 1, moduleCode: "CT6049" },
    { courseId: 2, moduleCode: "CT4001" },
    { courseId: 2, moduleCode: "CT6049" }
]);

db.moduleDeliveries.insertMany([
    { lecturerId: 501, moduleCode: "CT4001", year: 1 },
    { lecturerId: 502, moduleCode: "CT5002", year: 2 },
    { lecturerId: 502, moduleCode: "CT6049", year: 3 }
]);

db.enrolments.insertMany([
    { enrolmentId: 1, studentId: 1001, courseId: 1, academicYear: "2024/25" },
    { enrolmentId: 2, studentId: 1002, courseId: 1, academicYear: "2024/25" },
    { enrolmentId: 3, studentId: 1003, courseId: 2, academicYear: "2025/26" }
]);

db.moduleRegistrations.insertMany([
    { enrolmentId: 1, moduleCode: "CT4001", year: 1, mark: 72 },
    { enrolmentId: 1, moduleCode: "CT5002", year: 2, mark: 65 },
    { enrolmentId: 2, moduleCode: "CT4001", year: 1, mark: 35 },
    { enrolmentId: 2, moduleCode: "CT5002", year: 2, mark: null },
    { enrolmentId: 3, moduleCode: "CT4001", year: 1, mark: 55 },
    { enrolmentId: 3, moduleCode: "CT6049", year: 3, mark: 48 }
]);