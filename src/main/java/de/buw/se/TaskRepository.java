package de.buw.se;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskRepository {

    public void addTask(Task task) {
        String sql = """
                INSERT INTO tasks(student_id, title, description, subject, deadline, priority, status, is_default)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = Database.connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, task.getStudentId());
            stmt.setString(2, task.getTitle());
            stmt.setString(3, task.getDescription());
            stmt.setString(4, task.getSubject());
            stmt.setString(5, task.getDeadline());
            stmt.setString(6, task.getPriority());
            stmt.setString(7, task.getStatus());
            stmt.setInt(8, task.isDefaultTask() ? 1 : 0);

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Task> getTasksByStudent(int studentId) {
        List<Task> tasks = new ArrayList<>();

        String sql = "SELECT * FROM tasks WHERE student_id = ? ORDER BY deadline ASC";

        try (Connection conn = Database.connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("subject"),
                        rs.getString("deadline"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getInt("is_default") == 1));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return tasks;
    }

    public void deleteTask(int taskId, int studentId) {
        String sql = "DELETE FROM tasks WHERE id = ? AND student_id = ?";

        try (Connection conn = Database.connect();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, taskId);
            stmt.setInt(2, studentId);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void markCompleted(int taskId, int studentId) {
        String sql = "UPDATE tasks SET status = 'Completed' WHERE id = ? AND student_id = ?";
        
        try (Connection conn = Database.connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
                
            stmt.setInt(1, taskId);
            stmt.setInt(2, studentId);
            stmt.executeUpdate();
            
            } catch (Exception e) {
                e.printStackTrace();
                }
    }

    public void addDefaultTasksForStudent(int studentId) {
        List<Task> existingTasks = getTasksByStudent(studentId);

        if (!existingTasks.isEmpty()) {
            return;
        }

        addTask(new Task(
                0,
                studentId,
                "Review lecture notes",
                "Revise the latest lecture materials.",
                "General",
                java.time.LocalDate.now().plusDays(2).toString(),
                "Medium",
                "Pending",
                true));

        addTask(new Task(
                0,
                studentId,
                "Prepare assignment plan",
                "Break down the next assignment into smaller steps.",
                "General",
                java.time.LocalDate.now().plusDays(4).toString(),
                "High",
                "Pending",
                true));

        addTask(new Task(
                0,
                studentId,
                "Weekly self-check",
                "Check completed work and plan the next study session.",
                "General",
                java.time.LocalDate.now().plusDays(7).toString(),
                "Low",
                "Pending",
                true));
    }

    public List<Task> getTasksDueSoon(int studentId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE student_id = ? AND status <> 'Completed' AND deadline <= ? ORDER BY deadline ASC";

        try (Connection conn = Database.connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, LocalDate.now().plusDays(1).toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("subject"),
                        rs.getString("deadline"),
                        rs.getString("priority"),
                        rs.getString("status"),
                        rs.getInt("is_default") == 1));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return tasks;
    }

    public boolean taskExists(int studentId, String title, String subject, String deadline) {
        String sql = "SELECT COUNT(*) FROM tasks WHERE student_id = ? AND LOWER(title) = LOWER(?) AND LOWER(subject) = LOWER(?) AND deadline = ?";
        try (Connection conn = Database.connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            stmt.setString(2, title);
            stmt.setString(3, subject);
            stmt.setString(4, deadline);
            ResultSet rs = stmt.executeQuery();
            return rs.getInt(1) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateTask(Task task) {
        String sql = """
                UPDATE tasks
                SET title = ?,
                    description = ?,
                    subject = ?,
                    deadline = ?,
                    priority = ?
                WHERE id = ? AND student_id = ?
                """;

        try (Connection conn = Database.connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, task.getTitle());
            stmt.setString(2, task.getDescription());
            stmt.setString(3, task.getSubject());
            stmt.setString(4, task.getDeadline());
            stmt.setString(5, task.getPriority());
            stmt.setInt(6, task.getId());
            stmt.setInt(7, task.getStudentId());

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}