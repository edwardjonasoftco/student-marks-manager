# Student Marks Manager

A Java Swing application for managing students, courses, modules, enrolments, module registrations, and marks. The application supports both MySQL and MongoDB backends through a shared service and DAO-based architecture.

## Features

- Register students and create course enrolments.
- Register enrolled students on course modules.
- Enter or update marks for module registrations.
- View an individual student's module results.
- View course pass counts by academic year.
- Switch between MySQL and MongoDB backends.
- Validate identifiers, dates, marks, references, and course-module relationships.

## Project structure

```text
src/main/java/
├── dao/          Database-independent DAO interfaces
├── db/mysql/     MySQL DAO implementations and connection manager
├── db/mongodb/   MongoDB DAO implementations and connection manager
├── model/        Student, course, module, lecturer, and enrolment models
├── service/      Business validation and backend factories
└── ui/           Swing application and user interface
```

Database seed scripts:

- `mysql_build.sql` creates and seeds the MySQL database.
- `mongo_setup.js` recreates and seeds the MongoDB database.

## Requirements

- Java 17 or newer.
- MySQL 8 or compatible MySQL server.
- MongoDB server, if the MongoDB backend is required.
- PowerShell on Windows.

The required JDBC and MongoDB driver JAR files are included in `lib/`.

## Database setup

### MySQL

Run [mysql_build.sql](mysql_build.sql) in MySQL:

```sql
SOURCE C:/path/to/student-marks-manager/mysql_build.sql;
```

The script creates the `student_marks_db` database, tables, relationships, and sample data.

### MongoDB

Run [mongo_setup.js](mongo_setup.js) using `mongosh`:

```powershell
mongosh .\mongo_setup.js
```

The script uses the `student_marks` database and recreates its collections and seed data. It starts by dropping that database, so do not run it against a database containing data you need to keep.

## MySQL configuration

MySQL connection settings are currently defined in `src/main/java/db/mysql/MySQLConnectionManager.java`.

Before submitting or deploying the project, move the username and password out of source code and configure them through environment variables or another secure configuration mechanism. Never commit real database credentials.

## Compile and run on Windows

From the repository root, create a build directory and compile the Java source files:

```powershell
$out = "out\production"
$jars = (Get-ChildItem lib\*.jar | ForEach-Object { $_.FullName }) -join ";"
$sources = Get-ChildItem src\main\java -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName }

javac -cp $jars -d $out $sources
java -cp "$out;$jars" main.java.ui.Application
```

The application uses MySQL by default. To use MongoDB, set the backend environment variable before launching:

```powershell
$env:STUDENT_MARKS_DB_BACKEND = "mongodb"
java -cp "$out;$jars" main.java.ui.Application
```

Use `mysql` or `mongodb` as the backend values.

## Usage workflow

1. Select the database backend.
2. Register a student.
3. Create an enrolment for an existing student and course.
4. Register the enrolment on a module that belongs to the selected course.
5. Enter a mark using a lecturer who delivers that module.
6. Use the Reports tab to view student results or course pass counts.

The seed scripts provide sample records for testing the workflow immediately after database setup.

## Architecture

The application uses:

- **Model classes** for domain data.
- **DAO interfaces** to define database operations.
- **MySQL and MongoDB DAO implementations** for persistence.
- **DAO factories** to select the active backend.
- **StudentMarksService** for business validation.
- **Swing UI** for user interaction.

This keeps business rules separate from database-specific code and allows the two supported backends to expose the same application operations.

## Known limitations

- The project currently uses manually supplied JAR files rather than Maven or Gradle.
- Database servers must be running locally.
- Connection configuration should be externalised before production use.
- The seed scripts are intended for development and demonstration data, not production deployment.
