package database;

import models.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // 1. Create a student
    public boolean createStudent(int userId, String className, String rollNumber) {
        String sql = "INSERT INTO students (user_id, class_name, roll_number) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, className);
            stmt.setString(3, rollNumber);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 2. Get student by user ID
    public Student getStudentByUserId(int userId) {
        String sql = "SELECT u.*, s.id as student_id, s.class_name, s.roll_number " +
                "FROM users u JOIN students s ON u.id = s.user_id WHERE u.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("student_id"),
                        rs.getString("class_name"),
                        rs.getString("roll_number")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Get all students
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT u.*, s.id as student_id, s.class_name, s.roll_number " +
                "FROM users u JOIN students s ON u.id = s.user_id ORDER BY s.class_name, s.roll_number";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("student_id"),
                        rs.getString("class_name"),
                        rs.getString("roll_number")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    // 4. Get students by class
    public List<Student> getStudentsByClass(String className) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT u.*, s.id as student_id, s.class_name, s.roll_number " +
                "FROM users u JOIN students s ON u.id = s.user_id " +
                "WHERE s.class_name = ? ORDER BY s.roll_number";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, className);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("student_id"),
                        rs.getString("class_name"),
                        rs.getString("roll_number")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }

    // 5. Get student by student ID
    public Student getStudentById(int studentId) {
        String sql = "SELECT u.*, s.id as student_id, s.class_name, s.roll_number " +
                "FROM users u JOIN students s ON u.id = s.user_id WHERE s.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("name"),
                        rs.getInt("student_id"),
                        rs.getString("class_name"),
                        rs.getString("roll_number")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ADD THIS METHOD
    public boolean addStudent(String name, String rollNumber, String className) throws SQLException {
        // 1. Create a user entry first
        String insertUser = "INSERT INTO users (username, password, name, role) VALUES (?, ?, ?, 'student')";
        String insertStudent = "INSERT INTO students (user_id, class_name, roll_number) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Insert into users
            PreparedStatement userStmt = conn.prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, rollNumber); // username = roll
            userStmt.setString(2, "12345");    // default password
            userStmt.setString(3, name);
            userStmt.executeUpdate();

            ResultSet rs = userStmt.getGeneratedKeys();
            rs.next();
            int userId = rs.getInt(1); // new user ID

            // Insert into students
            PreparedStatement studentStmt = conn.prepareStatement(insertStudent);
            studentStmt.setInt(1, userId);
            studentStmt.setString(2, className);
            studentStmt.setString(3, rollNumber);
            studentStmt.executeUpdate();

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }



    // 6. Get all classes
    public List<String> getAllClasses() {
        List<String> classes = new ArrayList<>();
        String sql = "SELECT DISTINCT class_name FROM students ORDER BY class_name";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                classes.add(rs.getString("class_name"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return classes;
    }

    // 7. Delete student
    public boolean deleteStudent(int studentId) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, studentId);
            return stmt.executeUpdate() > 0;
        }
    }

    public Student getStudentWithUserById(int studentId) throws SQLException {
        String sql = "SELECT u.id as user_id, u.username, s.id as student_id, s.class_name, s.roll_number, u.name " +
                "FROM students s " +
                "JOIN users u ON s.user_id = u.id " +
                "WHERE s.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Student(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        "",
                        rs.getString("name"),
                        rs.getInt("student_id"),
                        rs.getString("class_name"),
                        rs.getString("roll_number")
                );
            }
        }
        return null;
    }
}
