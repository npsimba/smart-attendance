package database;
import models.Timetable;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class TimetableDAO {
    // NEW METHOD: Check if time slot is already taken for same class
    public boolean isTimeSlotTaken(String className, String dayOfWeek, String timeSlot) throws SQLException {
        String sql = "SELECT COUNT(*) FROM timetable WHERE class_name = ? AND day_of_week = ? AND time_slot = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            stmt.setString(2, dayOfWeek);
            stmt.setString(3, timeSlot);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }
    public boolean createTimetableEntry(String className, String dayOfWeek, String subject,
                                        int teacherId, String timeSlot) throws SQLException {

        // VALIDATION: Check if time slot is already taken
        if (isTimeSlotTaken(className, dayOfWeek, timeSlot)) {
            return false; // Time slot already taken
        }

        String sql = "INSERT INTO timetable (class_name, day_of_week, subject, teacher_id, time_slot) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            stmt.setString(2, dayOfWeek);
            stmt.setString(3, subject);
            stmt.setInt(4, teacherId);
            stmt.setString(5, timeSlot);
            return stmt.executeUpdate() > 0;
        }
    }
    public List<Timetable> getTimetableByClass(String className) throws SQLException {
        List<Timetable> timetableList = new ArrayList<>();
        String sql = "SELECT t.*, u.name as teacher_name " +
                "FROM timetable t " +
                "LEFT JOIN teachers te ON t.teacher_id = te.id " +
                "LEFT JOIN users u ON te.user_id = u.id " +
                "WHERE t.class_name = ? " +
                "ORDER BY CASE t.day_of_week " +
                "WHEN 'Monday' THEN 1 WHEN 'Tuesday' THEN 2 WHEN 'Wednesday' THEN 3 " +
                "WHEN 'Thursday' THEN 4 WHEN 'Friday' THEN 5 WHEN 'Saturday' THEN 6 END, t.time_slot";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Timetable tt = new Timetable(
                        rs.getInt("id"),
                        rs.getString("class_name"),
                        rs.getString("day_of_week"),
                        rs.getString("subject"),
                        rs.getInt("teacher_id"),
                        rs.getString("time_slot")
                );
                tt.setTeacherName(rs.getString("teacher_name"));
                timetableList.add(tt);
            }
        }
        return timetableList;
    }
    public List<Timetable> getTimetableByTeacher(int teacherId) throws SQLException {
        List<Timetable> timetableList = new ArrayList<>();
        String sql = "SELECT t.*, u.name as teacher_name " +
                "FROM timetable t " +
                "LEFT JOIN teachers te ON t.teacher_id = te.id " +
                "LEFT JOIN users u ON te.user_id = u.id " +
                "WHERE t.teacher_id = ? ORDER BY t.day_of_week, t.time_slot";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, teacherId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Timetable tt = new Timetable(
                        rs.getInt("id"),
                        rs.getString("class_name"),
                        rs.getString("day_of_week"),
                        rs.getString("subject"),
                        rs.getInt("teacher_id"),
                        rs.getString("time_slot")
                );
                tt.setTeacherName(rs.getString("teacher_name"));
                timetableList.add(tt);
            }
        }
        return timetableList;
    }
    public boolean deleteTimetableEntry(int id) throws SQLException {
        String sql = "DELETE FROM timetable WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        }
    }
    public List<Timetable> getAllTimetable() throws SQLException {
        List<Timetable> timetableList = new ArrayList<>();
        String sql = "SELECT t.*, u.name as teacher_name " +
                "FROM timetable t " +
                "LEFT JOIN teachers te ON t.teacher_id = te.id " +
                "LEFT JOIN users u ON te.user_id = u.id " +
                "ORDER BY t.class_name, t.day_of_week, t.time_slot";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Timetable tt = new Timetable(
                        rs.getInt("id"),
                        rs.getString("class_name"),
                        rs.getString("day_of_week"),
                        rs.getString("subject"),
                        rs.getInt("teacher_id"),
                        rs.getString("time_slot")
                );
                tt.setTeacherName(rs.getString("teacher_name"));
                timetableList.add(tt);
            }
        }
        return timetableList;
    }
}
