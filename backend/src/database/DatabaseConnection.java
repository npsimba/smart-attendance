package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/attendance_db?useSSL=false";
    private static final String USER = "root";          // your DB username
    private static final String PASSWORD = "NP26@9048"; // your DB password

    // Static block to load driver
    static {
        try {
            // Use correct driver for MySQL 5.1.x
            Class.forName("com.mysql.jdbc.Driver");
            System.out.println("MySQL Driver Loaded Successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver NOT found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
            return conn;
        } catch (SQLException e) {
            System.err.println("Error connecting to database: " + e.getMessage());
            e.printStackTrace();
            return null; // never return silently null in production; here it's ok for debugging
        }
    }
}
