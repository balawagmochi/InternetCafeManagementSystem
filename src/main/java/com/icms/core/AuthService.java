
package com.icms.core;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    public static boolean login(String username, String password) {

        String sql = "SELECT password_hash, role FROM users WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");
                    String role = rs.getString("role");

                    boolean passwordCorrect =
                            PasswordUtil.verifyPassword(password, storedHash);

                    boolean validRole =
                            "ADMIN".equals(role) || "STAFF".equals(role);

                    return passwordCorrect && validRole;
                }
            }

        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return false;
    }
}
