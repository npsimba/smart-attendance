import java.sql.*;

public class TestDB {
    public static void main(String[] args) {
        try {
            // Use the correct driver for MySQL 5.1.x
            Class.forName("com.mysql.jdbc.Driver");

            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/attendance_db?useSSL=false",
                    "root",
                    "NP26@9048"
            );
            System.out.println("Connection SUCCESS!");
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
