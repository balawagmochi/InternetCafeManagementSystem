
package com.icms.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/InternetCafeManagementSystem_db";

    private static final String USERNAME = "root";

    private static final String PASSWORD = "";

    // Prevent object creation
    private DBConnection() {
    }

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
            URL,
            USERNAME,
            PASSWORD
        );
    }

    // Test database connection
    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println("================================");
            System.out.println("DATABASE CONNECTION SUCCESSFUL!");
            System.out.println("Internet Cafe Management System");
            System.out.println("================================");

        } catch (SQLException e) {

            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println(e.getMessage());

        }
    }
}
