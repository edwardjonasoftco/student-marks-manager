package main.java.db.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnectionManager {
    private static final String URL = System.getenv().getOrDefault(
            "STUDENT_MARKS_DB_URL",
            "jdbc:mysql://localhost:3306/student_marks_db?useSSL=false&serverTimezone=UTC"
    );
    private static final String USER = System.getenv("STUDENT_MARKS_DB_USER");
    private static final String PASSWORD = System.getenv("STUDENT_MARKS_DB_PASSWORD");

    public static Connection getConnection() throws SQLException {
        if (USER == null || USER.isBlank() || PASSWORD == null || PASSWORD.isBlank()) {
            throw new IllegalStateException(
                    "Database credentials are not configured. Set STUDENT_MARKS_DB_USER and "
                            + "STUDENT_MARKS_DB_PASSWORD."
            );
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}