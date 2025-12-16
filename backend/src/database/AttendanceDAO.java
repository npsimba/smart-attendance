package database;

import models.Attendance;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    // 1. Mark or update attendance
    public boolean markAttendance(int studentId, LocalDate date, String status, int markedBy) {
        String checkSql = "SELECT id FROM attendance WHERE student_id = ? AND attendance_date = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, studentId);
            checkStmt.setDate(2, Date.valueOf(date));
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String updateSql = "UPDATE attendance SET status = ?, marked_by = ? " +
                        "WHERE student_id = ? AND attendance_date = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setString(1, status);
                    updateStmt.setInt(2, markedBy);
                    updateStmt.setInt(3, studentId);
                    updateStmt.setDate(4, Date.valueOf(date));
                    return updateStmt.executeUpdate() > 0;
                }
            } else {
                String insertSql = "INSERT INTO attendance (student_id, attendance_date, status, marked_by) " +
                        "VALUES (?, ?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, studentId);
                    insertStmt.setDate(2, Date.valueOf(date));
                    insertStmt.setString(3, status);
                    insertStmt.setInt(4, markedBy);
                    return insertStmt.executeUpdate() > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 2. Get attendance for a student
    public List<Attendance> getAttendanceByStudent(int studentId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.*, u.name as student_name, s.roll_number " +
                "FROM attendance a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN users u ON s.user_id = u.id " +
                "WHERE a.student_id = ? ORDER BY a.attendance_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Attendance att = new Attendance(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getDate("attendance_date").toLocalDate(),
                        rs.getString("status"),
                        rs.getInt("marked_by")
                );
                att.setStudentName(rs.getString("student_name"));
                att.setRollNumber(rs.getString("roll_number"));
                attendanceList.add(att);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendanceList;
    }

    // 3. Get attendance for a class on a specific date
    public List<Attendance> getAttendanceByClassAndDate(String className, LocalDate date) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.*, u.name as student_name, s.roll_number " +
                "FROM students s " +
                "JOIN users u ON s.user_id = u.id " +
                "LEFT JOIN attendance a ON s.id = a.student_id AND a.attendance_date = ? " +
                "WHERE s.class_name = ? ORDER BY s.roll_number";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(date));
            stmt.setString(2, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Attendance att = new Attendance();
                att.setId(rs.getInt("id"));
                att.setStudentId(rs.getInt("student_id") == 0 ? -1 : rs.getInt("student_id"));
                att.setAttendanceDate(date);
                att.setStatus(rs.getString("status"));
                att.setStudentName(rs.getString("student_name"));
                att.setRollNumber(rs.getString("roll_number"));
                attendanceList.add(att);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendanceList;
    }

    // 4. Calculate attendance percentage for a student
    public double getAttendancePercentage(int studentId) {
        String sql = "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status = 'present' THEN 1 ELSE 0 END) as present " +
                "FROM attendance WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int total = rs.getInt("total");
                int present = rs.getInt("present");
                if (total > 0) {
                    return (present * 100.0) / total;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    // 5. Get monthly attendance report for a class
    public List<Attendance> getMonthlyReport(String className, int month, int year) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT a.*, u.name as student_name, s.roll_number " +
                "FROM attendance a " +
                "JOIN students s ON a.student_id = s.id " +
                "JOIN users u ON s.user_id = u.id " +
                "WHERE s.class_name = ? " +
                "AND EXTRACT(MONTH FROM a.attendance_date) = ? " +
                "AND EXTRACT(YEAR FROM a.attendance_date) = ? " +
                "ORDER BY a.attendance_date, s.roll_number";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, className);
            stmt.setInt(2, month);
            stmt.setInt(3, year);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Attendance att = new Attendance(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getDate("attendance_date").toLocalDate(),
                        rs.getString("status"),
                        rs.getInt("marked_by")
                );
                att.setStudentName(rs.getString("student_name"));
                att.setRollNumber(rs.getString("roll_number"));
                attendanceList.add(att);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return attendanceList;
    }
}
