package db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {


    private static final String URL      = "jdbc:mysql://localhost:3306/hotel_booking_db";
    private static final String USER     = "root";
    private static final String PASSWORD = "password";

    public static Connection getConnection() {
        try {
            Connection con = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
            return con;
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
            return null;
        }
    }
}