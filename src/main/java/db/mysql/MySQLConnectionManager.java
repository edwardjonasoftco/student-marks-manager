package main.java.db.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLConnectionManager {
    // keep connection creation in one place for all mysql daos.
    //obviously this should be in a config file, but for the sake of this assignment, I will hardcode it here
    private static final String URL = "jdbc:mysql://localhost:3306/student_marks_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "*Sp1derman*";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}