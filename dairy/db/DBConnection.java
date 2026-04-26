package com.dairy.db;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Change "" to "admin123" if your MySQL has a password
            String url = "jdbc:mysql://localhost:3306/dairy_farm";
            con = DriverManager.getConnection(url, "root", ""); 
            
            if (con != null) System.out.println(">>> Database Connected!");
        } catch (Exception e) {
            System.out.println(">>> Connection Failed: " + e.getMessage());
        }
        return con;
    }
}