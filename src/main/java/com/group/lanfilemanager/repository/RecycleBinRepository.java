package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecycleBinRepository {

    // Lấy danh sách tập tin trong Recycle Bin (Admin xem tất cả - A1; Member chỉ xem của mình - A2)
    public List<File> findDeletedFiles(User currentUser) throws SQLException {
        List<File> deletedFiles = new ArrayList<>();
        boolean isAdmin = (currentUser instanceof Admin);
        String sql = isAdmin
                ? "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status FROM Files WHERE is_deleted = 1 AND DATEDIFF(day, deleted_at, GETDATE()) <= 30"
                : "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status FROM Files WHERE is_deleted = 1 AND uploader_id = ? AND DATEDIFF(day, deleted_at, GETDATE()) <= 30";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (!isAdmin) {
                stmt.setInt(1, currentUser.getId());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    deletedFiles.add(new File(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getLong("size"),
                            rs.getTimestamp("uploaded_at"),
                            rs.getBoolean("is_deleted"),
                            rs.getTimestamp("deleted_at"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return deletedFiles;
    }

    // Khôi phục tập tin từ Recycle Bin về vị trí lưu trữ ban đầu
    public boolean restoreFile(int fileId, User currentUser) throws SQLException {
        boolean isAdmin = (currentUser instanceof Admin);
        String sql = isAdmin
                ? "UPDATE Files SET is_deleted = 0, deleted_at = NULL WHERE id = ? AND is_deleted = 1"
                : "UPDATE Files SET is_deleted = 0, deleted_at = NULL WHERE id = ? AND uploader_id = ? AND is_deleted = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fileId);
            if (!isAdmin) {
                stmt.setInt(2, currentUser.getId());
            }
            return stmt.executeUpdate() > 0;
        }
    }

    // Khôi phục thư mục từ Recycle Bin
    public boolean restoreFolder(int folderId, User currentUser) throws SQLException {
        boolean isAdmin = (currentUser instanceof Admin);
        String sql = isAdmin
                ? "UPDATE Folders SET is_deleted = 0, deleted_at = NULL WHERE id = ? AND is_deleted = 1"
                : "UPDATE Folders SET is_deleted = 0, deleted_at = NULL WHERE id = ? AND creator_id = ? AND is_deleted = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, folderId);
            if (!isAdmin) {
                stmt.setInt(2, currentUser.getId());
            }
            return stmt.executeUpdate() > 0;
        }
    }
    // [UC-13] Xóa vĩnh viễn tập tin trong Recycle Bin và giải phóng dung lượng
    public boolean permanentDeleteFile(int fileId) throws SQLException {
        String selectSql = "SELECT storage_id, size FROM Files WHERE id = ? AND is_deleted = 1";
        String deleteSql = "DELETE FROM Files WHERE id = ? AND is_deleted = 1";
        String releaseQuotaSql = "UPDATE Storages SET used_size = CASE WHEN used_size >= ? THEN used_size - ? ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int storageId;
                long fileSize;

                try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                    selectStmt.setInt(1, fileId);
                    try (ResultSet rs = selectStmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        storageId = rs.getInt("storage_id");
                        fileSize = rs.getLong("size");
                    }
                }

                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                    deleteStmt.setInt(1, fileId);
                    deleteStmt.executeUpdate();
                }

                try (PreparedStatement quotaStmt = conn.prepareStatement(releaseQuotaSql)) {
                    quotaStmt.setLong(1, fileSize);
                    quotaStmt.setLong(2, fileSize);
                    quotaStmt.setInt(3, storageId);
                    quotaStmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // [UC-13] Xóa vĩnh viễn thư mục và toàn bộ tập tin con bên trong
    public boolean permanentDeleteFolder(int folderId) throws SQLException {
        String checkSql = "SELECT storage_id FROM Folders WHERE id = ? AND is_deleted = 1";
        String sumSizeSql = "SELECT COALESCE(SUM(size), 0) AS total_size FROM Files WHERE folder_id = ?";
        String deleteChildFilesSql = "DELETE FROM Files WHERE folder_id = ?";
        String deleteFolderSql = "DELETE FROM Folders WHERE id = ? AND is_deleted = 1";
        String releaseQuotaSql = "UPDATE Storages SET used_size = CASE WHEN used_size >= ? THEN used_size - ? ELSE 0 END WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int storageId;
                try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                    checkStmt.setInt(1, folderId);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        storageId = rs.getInt("storage_id");
                    }
                }

                long totalSize = 0;
                try (PreparedStatement sumStmt = conn.prepareStatement(sumSizeSql)) {
                    sumStmt.setInt(1, folderId);
                    try (ResultSet rs = sumStmt.executeQuery()) {
                        if (rs.next()) {
                            totalSize = rs.getLong("total_size");
                        }
                    }
                }

                try (PreparedStatement delFilesStmt = conn.prepareStatement(deleteChildFilesSql)) {
                    delFilesStmt.setInt(1, folderId);
                    delFilesStmt.executeUpdate();
                }

                try (PreparedStatement delFolderStmt = conn.prepareStatement(deleteFolderSql)) {
                    delFolderStmt.setInt(1, folderId);
                    delFolderStmt.executeUpdate();
                }

                try (PreparedStatement quotaStmt = conn.prepareStatement(releaseQuotaSql)) {
                    quotaStmt.setLong(1, totalSize);
                    quotaStmt.setLong(2, totalSize);
                    quotaStmt.setInt(3, storageId);
                    quotaStmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}