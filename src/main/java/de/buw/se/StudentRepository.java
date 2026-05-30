package de.buw.se;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

    public int createStudent(Student student) {
        String sql = """
                INSERT INTO students(full_name)
                VALUES (?)
                """;

        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, student.getFullName());

            stmt.executeUpdate();

            ResultSet keys = stmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT id, full_name FROM students";

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("full_name")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return students;
    }

    public void deleteStudent(int studentId) {
        try (Connection conn = Database.connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement deleteTasks =
                         conn.prepareStatement("DELETE FROM tasks WHERE student_id = ?");
                 PreparedStatement deleteStudent =
                         conn.prepareStatement("DELETE FROM students WHERE id = ?")) {

                deleteTasks.setInt(1, studentId);
                deleteTasks.executeUpdate();

                deleteStudent.setInt(1, studentId);
                deleteStudent.executeUpdate();

                conn.commit();

            } catch (Exception e) {
                conn.rollback();
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}