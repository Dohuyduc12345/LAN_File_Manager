package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.ActivityLog;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ActivityLogRepository {

    // Lấy toàn bộ nhật ký hoạt động còn trong thời hạn lưu trữ tối đa 1 năm (Bước 2 & 3)
    public List<ActivityLog> findRecentLogs() throws SQLException {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.id, u.username, l.action_type, l.target_name, l.timestamp, l.result, l.details "
                   + "FROM ActivityLogs l JOIN Users u ON l.user_id = u.id "
                   + "WHERE DATEDIFF(day, l.timestamp, GETDATE()) <= 365 "
                   + "ORDER BY l.timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                logs.add(mapRowToLog(rs));
            }
        }
        return logs;
    }

    // Tìm kiếm lịch sử hoạt động theo tài khoản thực hiện (Nhánh A1)
    public List<ActivityLog> findLogsByUsername(String usernameKeyword) throws SQLException {
        List<ActivityLog> logs = new ArrayList<>();
        String sql = "SELECT l.id, u.username, l.action_type, l.target_name, l.timestamp, l.result, l.details "
                   + "FROM ActivityLogs l JOIN Users u ON l.user_id = u.id "
                   + "WHERE DATEDIFF(day, l.timestamp, GETDATE()) <= 365 AND u.username LIKE ? "
                   + "ORDER BY l.timestamp DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + usernameKeyword + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(mapRowToLog(rs));
                }
            }
        }
        return logs;
    }

    // Truy xuất thông tin chi tiết của một bản ghi hoạt động (Nhánh A2 & Ngoại lệ E2)
    public ActivityLog findById(int logId) throws SQLException {
        String sql = "SELECT l.id, u.username, l.action_type, l.target_name, l.timestamp, l.result, l.details "
                   + "FROM ActivityLogs l JOIN Users u ON l.user_id = u.id WHERE l.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, logId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToLog(rs);
                }
            }
        }
        return null;
    }

    // Ghi nhận hoạt động mới của người dùng (bao gồm cả thao tác thành công và thất bại)
    public void insertLog(int userId, String actionType, String targetName, String result, String details) throws SQLException {
        String sql = "INSERT INTO ActivityLogs (user_id, action_type, target_name, timestamp, result, details) "
                   + "VALUES (?, ?, ?, GETDATE(), ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, actionType);
            stmt.setString(3, targetName);
            stmt.setString(4, result);
            stmt.setString(5, details);
            stmt.executeUpdate();
        }
    }

    private ActivityLog mapRowToLog(ResultSet rs) throws SQLException {
        ActivityLog log = new ActivityLog(
                rs.getInt("id"),
                rs.getString("action_type"),
                rs.getString("target_name"),
                rs.getTimestamp("timestamp"),
                rs.getString("result")
        );
        log.setActorUsername(rs.getString("username"));
        log.setDetails(rs.getString("details"));
        return log;
    }
}