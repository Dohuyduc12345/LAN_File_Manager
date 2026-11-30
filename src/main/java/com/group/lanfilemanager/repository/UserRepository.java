package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;

public class UserRepository {
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, is_locked, role FROM Users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String dbUser = rs.getString("username");
                    String dbPass = rs.getString("password");
                    boolean isLocked = rs.getBoolean("is_locked");
                    String role = rs.getString("role");
                    return "ADMIN".equalsIgnoreCase(role)
                            ? new Admin(id, dbUser, dbPass, isLocked)
                            : new Member(id, dbUser, dbPass, isLocked);
                }
            }
        }
        return null;
    }
}