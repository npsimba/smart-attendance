package database;

import models.Teacher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    public boolean createTeacher(int userId, String subject, String assignedClass) throws SQLException {
        String sql = "INSERT INTO teachers (user_id, subject, assigned_class) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, subject);
            stmt.setString(3, assignedClass);
            return stmt.executeUpdate() > 0;
        }
    }

    public Teacher getTeacherByUserId(int userId) throws SQLException {
        String sql = "SELECT u.*, t.id as teacher_id, t.subject, t.assigned_class " +
                "FROM users u JOIN teachers t ON u.id = t.user_id WHERE u.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Teacher(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("teacher_id"),
                        rs.getString("subject"),
                        rs.getString("assigned_class")
                );
            }
        }
        return null;
    }

    public List<Teacher> getAllTeachers() throws SQLException {
        List<Teacher> teachers = new ArrayList<>();
        String sql = "SELECT u.*, t.id as teacher_id, t.subject, t.assigned_class " +
                "FROM users u JOIN teachers t ON u.id = t.user_id ORDER BY u.name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                teachers.add(new Teacher(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("teacher_id"),
                        rs.getString("subject"),
                        rs.getString("assigned_class")
                ));
            }
        }
        return teachers;
    }

    public Teacher getTeacherById(int teacherId) throws SQLException {
        String sql = "SELECT u.*, t.id as teacher_id, t.subject, t.assigned_class " +
                "FROM users u JOIN teachers t ON u.id = t.user_id WHERE t.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Teacher(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("teacher_id"),
                        rs.getString("subject"),
                        rs.getString("assigned_class")
                );
            }
        }
        return null;
    }

    public boolean updateAssignedClass(int teacherId, String className) throws SQLException {
        String sql = "UPDATE teachers SET assigned_class = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            stmt.setInt(2, teacherId);
            return stmt.executeUpdate() > 0;
        }
    }

    // NEW METHOD: Delete teacher
    public boolean deleteTeacher(int teacherId) throws SQLException {
        String sql = "DELETE FROM teachers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            return stmt.executeUpdate() > 0;
        }
    }

    // NEW METHOD: Get teacher by ID with user info for deletion
    public Teacher getTeacherWithUserById(int teacherId) throws SQLException {
        String sql = "SELECT u.id as user_id, u.username, t.id as teacher_id, t.subject, t.assigned_class, u.name " +
                "FROM teachers t " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE t.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Teacher(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        "",
                        rs.getString("name"),
                        rs.getInt("teacher_id"),
                        rs.getString("subject"),
                        rs.getString("assigned_class")
                );
            }
        }
        return null;
    }
}