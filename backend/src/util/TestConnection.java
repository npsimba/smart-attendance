package util;

import java.sql.Connection;
import database.DatabaseConnection;
public class TestConnection {
    public static void main(String[] args) {
        Connection con = DatabaseConnection.getConnection();
        if (con != null) {
            System.out.println("Database Connected Successfully!");
        } else {
            System.out.println("Connection Failed!");
        }
    }
}
