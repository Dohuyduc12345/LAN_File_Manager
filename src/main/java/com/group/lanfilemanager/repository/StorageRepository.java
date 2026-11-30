package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StorageRepository {

    // ================= CÁC HÀM CỦA UC-12 =================
    public boolean canDeleteFile(int fileId, User currentUser) throws SQLException {
        if (currentUser instanceof Admin) {
            String sql = "SELECT 1 FROM Files WHERE id = ? AND is_deleted = 0";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, fileId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        } else {
            String sql = "SELECT 1 FROM Files f JOIN Storages s ON f.storage_id = s.id "
                       + "WHERE f.id = ? AND f.is_deleted = 0 AND s.type = 'PERSONAL' AND s.owner_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, fileId);
                stmt.setInt(2, currentUser.getId());
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public boolean softDeleteFile(int fileId) throws SQLException {
        String sql = "UPDATE Files SET is_deleted = 1, deleted_at = GETDATE() WHERE id = ? AND is_deleted = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fileId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean canDeleteFolder(int folderId, User currentUser) throws SQLException {
        if (currentUser instanceof Admin) {
            String sql = "SELECT 1 FROM Folders WHERE id = ? AND is_deleted = 0";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, folderId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        } else {
            String sql = "SELECT 1 FROM Folders fo JOIN Storages s ON fo.storage_id = s.id "
                       + "WHERE fo.id = ? AND fo.is_deleted = 0 AND s.type = 'PERSONAL' AND s.owner_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, folderId);
                stmt.setInt(2, currentUser.getId());
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next();
                }
            }
        }
    }

    public boolean softDeleteFolder(int folderId) throws SQLException {
        String sql = "UPDATE Folders SET is_deleted = 1, deleted_at = GETDATE() WHERE id = ? AND is_deleted = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, folderId);
            return stmt.executeUpdate() > 0;
        }
    }

    // ================= CÁC HÀM CỦA UC-15 =================
    public PersonalStorage findPersonalStorageByOwner(int ownerId) throws SQLException {
        String sql = "SELECT id, quota, used_size FROM Storages WHERE type = 'PERSONAL' AND owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ownerId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new PersonalStorage(
                            rs.getInt("id"),
                            rs.getLong("quota"),
                            rs.getLong("used_size")
                    );
                }
            }
        }
        return null;
    }

    public SharedStorage findSharedStorage() throws SQLException {
        String sql = "SELECT id, quota, used_size FROM Storages WHERE type = 'SHARED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return new SharedStorage(
                        rs.getInt("id"),
                        rs.getLong("quota"),
                        rs.getLong("used_size")
                );
            }
        }
        return null;
    }

    public List<PersonalStorage> findAllPersonalStorages() throws SQLException {
        List<PersonalStorage> list = new ArrayList<>();
        String sql = "SELECT s.id, s.quota, s.used_size, u.id AS user_id, u.username, u.is_locked "
                   + "FROM Storages s JOIN Users u ON s.owner_id = u.id WHERE s.type = 'PERSONAL'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                PersonalStorage ps = new PersonalStorage(
                        rs.getInt("id"),
                        rs.getLong("quota"),
                        rs.getLong("used_size")
                );
                ps.setOwner(new Member(rs.getInt("user_id"), rs.getString("username"), "", rs.getBoolean("is_locked")));
                list.add(ps);
            }
        }
        return list;
    }

    public boolean updateQuota(int storageId, long newQuotaBytes) throws SQLException {
        String sql = "UPDATE Storages SET quota = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, newQuotaBytes);
            stmt.setInt(2, storageId);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean scheduleQuotaReduction(int storageId, long pendingQuotaBytes) throws SQLException {
        String sql = "UPDATE Storages SET pending_quota = ?, pending_apply_date = DATEADD(day, 3, GETDATE()) WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pendingQuotaBytes);
            stmt.setInt(2, storageId);
            return stmt.executeUpdate() > 0;
        }
    }
}