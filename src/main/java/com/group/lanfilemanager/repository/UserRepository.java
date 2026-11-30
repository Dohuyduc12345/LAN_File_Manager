package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserRepository {
    private static final long DEFAULT_PERSONAL_QUOTA = 5L * 1024 * 1024 * 1024; // 5 GB mặc định

    // Giữ nguyên hàm của UC-01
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

    // [UC-14] Lấy danh sách tài khoản Member
    public List<Member> findAllMembers() throws SQLException {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT id, username, password, is_locked FROM Users WHERE role = 'MEMBER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                members.add(new Member(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getBoolean("is_locked")
                ));
            }
        }
        return members;
    }

    // [UC-14] Kiểm tra trùng tên đăng nhập
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM Users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // [UC-14] Tạo mới Member và tự động cấp 5 GB Personal Storage
    public void createMemberWithDefaultStorage(String username, String password) throws SQLException {
        String insertUserSql = "INSERT INTO Users (username, password, is_locked, role) VALUES (?, ?, 0, 'MEMBER')";
        String insertStorageSql = "INSERT INTO Storages (type, quota, used_size, owner_id) VALUES ('PERSONAL', ?, 0, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int newUserId;
                try (PreparedStatement userStmt = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                    userStmt.setString(1, username);
                    userStmt.setString(2, password);
                    userStmt.executeUpdate();
                    try (ResultSet keys = userStmt.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Không lấy được ID tài khoản vừa tạo!");
                        }
                        newUserId = keys.getInt(1);
                    }
                }

                try (PreparedStatement storageStmt = conn.prepareStatement(insertStorageSql)) {
                    storageStmt.setLong(1, DEFAULT_PERSONAL_QUOTA);
                    storageStmt.setInt(2, newUserId);
                    storageStmt.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // [UC-14] Cập nhật mật khẩu Member
    public boolean updateMemberInfo(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE Users SET password = ? WHERE id = ? AND role = 'MEMBER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPassword);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    // [UC-14] Khóa hoặc mở khóa tài khoản Member
    public boolean updateLockStatus(int userId, boolean isLocked) throws SQLException {
        String sql = "UPDATE Users SET is_locked = ? WHERE id = ? AND role = 'MEMBER'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, isLocked);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }
}