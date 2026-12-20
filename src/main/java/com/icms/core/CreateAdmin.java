
package com.icms.core;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class CreateAdmin {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("      ICMS ADMIN ACCOUNT SETUP");
        System.out.println("================================");

        System.out.print("Enter full name: ");
        String fullName = scanner.nextLine().trim();

        System.out.print("Enter username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            System.out.println("All fields are required.");
            scanner.close();
            return;
        }

        String checkSql =
                "SELECT user_id FROM users WHERE username = ?";

        // IMPORTANT: Use password_hash, not password.
        String insertSql =
                "INSERT INTO users (full_name, username, password_hash, role) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {

            // Check whether username already exists
            try (PreparedStatement check =
                    conn.prepareStatement(checkSql)) {

                check.setString(1, username);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {
                        System.out.println("Username already exists.");
                        return;
                    }
                }
            }

            // Hash the password before saving it
            String hashedPassword =
                    PasswordUtil.hashPassword(password);

            // Create administrator account
            try (PreparedStatement insert =
                    conn.prepareStatement(insertSql)) {

                insert.setString(1, fullName);
                insert.setString(2, username);
                insert.setString(3, hashedPassword);
                insert.setString(4, "ADMIN");

                int rows = insert.executeUpdate();

                if (rows > 0) {
                    System.out.println();
                    System.out.println("Administrator created successfully!");
                    System.out.println("Username: " + username);
                    System.out.println("Role: ADMIN");
                }
            }

        } catch (Exception e) {
            System.out.println("Error creating administrator:");
            e.printStackTrace();

        } finally {
            scanner.close();
        }
    }
}
