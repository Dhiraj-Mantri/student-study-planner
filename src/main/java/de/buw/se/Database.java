package de.buw.se;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:study_planner.db";

    public static Connection connect() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() {
        String studentsTable = """
        CREATE TABLE IF NOT EXISTS students (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            full_name TEXT NOT NULL
        );
        """;

        String tasksTable = """
                CREATE TABLE IF NOT EXISTS tasks (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    student_id INTEGER NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT,
                    subject TEXT,
                    deadline TEXT,
                    priority TEXT,
                    status TEXT,
                    is_default INTEGER,
                    FOREIGN KEY(student_id) REFERENCES students(id)
                );
                """;

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(studentsTable);
            stmt.execute(tasksTable);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}