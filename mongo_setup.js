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
    { studentId: 1003, firstName: "Priya", lastName: "Patel", email: "priya.patel@example.com", dob: "2004-01-27" },
    { studentId: 1004, firstName: "Noah", lastName: "Williams", email: "noah.williams@example.com", dob: "2003-07-19" },
    { studentId: 1005, firstName: "Sofia", lastName: "Khan", email: "sofia.khan@example.com", dob: "2002-09-08" },
    { studentId: 1006, firstName: "Ethan", lastName: "Murphy", email: "ethan.murphy@example.com", dob: "2004-05-22" }
]);

db.courses.insertMany([
    { courseId: 1, courseName: "BSc Computer Science", courseYear: 3 },
    { courseId: 2, courseName: "BSc Software Engineering", courseYear: 3 },
    { courseId: 3, courseName: "BSc Data Science", courseYear: 3 },
    { courseId: 4, courseName: "BSc Cyber Security", courseYear: 3 },
    { courseId: 5, courseName: "BSc Artificial Intelligence", courseYear: 3 }
]);

db.modules.insertMany([
    { moduleCode: "CT4001", title: "Programming Fundamentals", catPoints: 20 },
    { moduleCode: "CT5002", title: "Database Systems", catPoints: 20 },
    { moduleCode: "CT6049", title: "Distributed Database Management and Data Warehousing", catPoints: 20 },
    { moduleCode: "CT7001", title: "Machine Learning", catPoints: 20 },
    { moduleCode: "CT8002", title: "Cyber Security Principles", catPoints: 20 },
    { moduleCode: "CT9003", title: "Artificial Intelligence Applications", catPoints: 20 },
    { moduleCode: "CT1004", title: "Software Engineering Principles", catPoints: 20 }
]);

db.lecturers.insertMany([
    { lecturerId: 501, firstName: "Helen", lastName: "Carter", email: "helen.carter@example.ac.uk" },
    { lecturerId: 502, firstName: "Marcus", lastName: "Webb", email: "marcus.webb@example.ac.uk" },
    { lecturerId: 503, firstName: "Sophie", lastName: "Hughes", email: "sophie.hughes@example.ac.uk" },
    { lecturerId: 504, firstName: "David", lastName: "Turner", email: "david.turner@example.ac.uk" },
    { lecturerId: 505, firstName: "Emily", lastName: "Foster", email: "emily.foster@example.ac.uk" }
]);

db.courseModules.insertMany([
    { courseId: 1, moduleCode: "CT4001" },
    { courseId: 1, moduleCode: "CT5002" },
    { courseId: 1, moduleCode: "CT6049" },
    { courseId: 2, moduleCode: "CT6049" },
    { courseId: 2, moduleCode: "CT1004" },
    { courseId: 3, moduleCode: "CT7001" },
    { courseId: 4, moduleCode: "CT8002" },
    { courseId: 5, moduleCode: "CT9003" },
    { courseId: 2, moduleCode: "CT4001" },
    { courseId: 3, moduleCode: "CT1004" }
]);

db.moduleDeliveries.insertMany([
    { lecturerId: 501, moduleCode: "CT4001", year: 1 },
    { lecturerId: 502, moduleCode: "CT5002", year: 2 },
    { lecturerId: 502, moduleCode: "CT6049", year: 3 },
    { lecturerId: 503, moduleCode: "CT7001", year: 3 },
    { lecturerId: 504, moduleCode: "CT8002", year: 3 },
    { lecturerId: 505, moduleCode: "CT9003", year: 3 },
    { lecturerId: 503, moduleCode: "CT1004", year: 2 }
]);

db.enrolments.insertMany([
    { enrolmentId: 5001, studentId: 1001, courseId: 1, academicYear: "2024/25" },
    { enrolmentId: 5002, studentId: 1002, courseId: 1, academicYear: "2024/25" },
    { enrolmentId: 5003, studentId: 1003, courseId: 2, academicYear: "2025/26" },
    { enrolmentId: 5004, studentId: 1001, courseId: 2, academicYear: "2025/26" },
    { enrolmentId: 5005, studentId: 1004, courseId: 3, academicYear: "2025/26" },
    { enrolmentId: 5006, studentId: 1005, courseId: 4, academicYear: "2025/26" },
    { enrolmentId: 5007, studentId: 1006, courseId: 5, academicYear: "2025/26" },
    { enrolmentId: 5008, studentId: 1002, courseId: 3, academicYear: "2025/26" }
]);

db.moduleRegistrations.insertMany([
    { enrolmentId: 5001, moduleCode: "CT4001", year: 1, mark: 72 },
    { enrolmentId: 5001, moduleCode: "CT5002", year: 2, mark: 65 },
    { enrolmentId: 5001, moduleCode: "CT6049", year: 3, mark: 68 },
    { enrolmentId: 5002, moduleCode: "CT4001", year: 1, mark: 35 },
    { enrolmentId: 5002, moduleCode: "CT5002", year: 2, mark: null },
    { enrolmentId: 5002, moduleCode: "CT6049", year: 3, mark: 41 },
    { enrolmentId: 5003, moduleCode: "CT4001", year: 1, mark: 55 },
    { enrolmentId: 5003, moduleCode: "CT6049", year: 3, mark: 48 },
    { enrolmentId: 5003, moduleCode: "CT1004", year: 2, mark: 62 },
    { enrolmentId: 5004, moduleCode: "CT4001", year: 1, mark: 60 },
    { enrolmentId: 5004, moduleCode: "CT6049", year: 3, mark: 52 },
    { enrolmentId: 5004, moduleCode: "CT1004", year: 2, mark: 70 },
    { enrolmentId: 5005, moduleCode: "CT7001", year: 3, mark: 81 },
    { enrolmentId: 5005, moduleCode: "CT1004", year: 2, mark: 76 },
    { enrolmentId: 5006, moduleCode: "CT8002", year: 3, mark: 67 },
    { enrolmentId: 5007, moduleCode: "CT9003", year: 3, mark: null },
    { enrolmentId: 5008, moduleCode: "CT7001", year: 3, mark: 39 },
    { enrolmentId: 5008, moduleCode: "CT1004", year: 2, mark: 45 }
]);