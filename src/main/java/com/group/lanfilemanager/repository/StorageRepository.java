package com.group.lanfilemanager.repository;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StorageRepository {

    // Kiểm tra quyền truy cập kho lưu trữ của người dùng (Bước 3 & 4)
    public boolean hasAccess(int userId, int storageId, String storageType) throws SQLException {
        if ("SHARED".equalsIgnoreCase(storageType)) {
            return true; // Mọi tài khoản hợp lệ đều được truy cập Shared Storage
        }
        String sql = "SELECT 1 FROM Storages WHERE id = ? AND owner_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            stmt.setInt(2, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lấy danh sách thư mục con theo kho lưu trữ và thư mục cha (null nếu ở thư mục gốc)
    public List<Folder> findFolders(int storageId, Integer parentFolderId) throws SQLException {
        List<Folder> folders = new ArrayList<>();
        String sql = (parentFolderId == null)
                ? "SELECT id, name, created_at, is_deleted, deleted_at, status FROM Folders WHERE storage_id = ? AND parent_id IS NULL AND is_deleted = 0"
                : "SELECT id, name, created_at, is_deleted, deleted_at, status FROM Folders WHERE storage_id = ? AND parent_id = ? AND is_deleted = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            if (parentFolderId != null) {
                stmt.setInt(2, parentFolderId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    folders.add(new Folder(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getTimestamp("created_at"),
                            rs.getBoolean("is_deleted"),
                            rs.getTimestamp("deleted_at"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return folders;
    }

    // Lấy danh sách tập tin trong kho hoặc bên trong một thư mục cụ thể
    public List<File> findFiles(int storageId, Integer folderId) throws SQLException {
        List<File> files = new ArrayList<>();
        String sql = (folderId == null)
                ? "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status FROM Files WHERE storage_id = ? AND folder_id IS NULL AND is_deleted = 0"
                : "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status FROM Files WHERE storage_id = ? AND folder_id = ? AND is_deleted = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            if (folderId != null) {
                stmt.setInt(2, folderId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    files.add(new File(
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
        return files;
    }

    // Tìm kiếm thư mục theo từ khóa trong phạm vi quyền của người dùng
    public List<Folder> searchFolders(User user, String keyword) throws SQLException {
        List<Folder> results = new ArrayList<>();
        boolean isAdmin = (user instanceof Admin);
        String sql = isAdmin
                ? "SELECT id, name, created_at, is_deleted, deleted_at, status FROM Folders WHERE is_deleted = 0 AND name LIKE ?"
                : "SELECT f.id, f.name, f.created_at, f.is_deleted, f.deleted_at, f.status " +
                  "FROM Folders f JOIN Storages s ON f.storage_id = s.id " +
                  "WHERE f.is_deleted = 0 AND f.name LIKE ? AND (s.type = 'SHARED' OR s.owner_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            if (!isAdmin) {
                stmt.setInt(2, user.getId());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new Folder(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getTimestamp("created_at"),
                            rs.getBoolean("is_deleted"),
                            rs.getTimestamp("deleted_at"),
                            rs.getString("status")
                    ));
                }
            }
        }
        return results;
    }

    // Tìm kiếm tập tin theo từ khóa trong phạm vi quyền của người dùng
    public List<File> searchFiles(User user, String keyword) throws SQLException {
        List<File> results = new ArrayList<>();
        boolean isAdmin = (user instanceof Admin);
        String sql = isAdmin
                ? "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status FROM Files WHERE is_deleted = 0 AND name LIKE ?"
                : "SELECT fi.id, fi.name, fi.size, fi.uploaded_at, fi.is_deleted, fi.deleted_at, fi.status " +
                  "FROM Files fi JOIN Storages s ON fi.storage_id = s.id " +
                  "WHERE fi.is_deleted = 0 AND fi.name LIKE ? AND (s.type = 'SHARED' OR s.owner_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            if (!isAdmin) {
                stmt.setInt(2, user.getId());
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new File(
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
        return results;
    }
// Kiểm tra quyền ghi và dung lượng khả dụng của kho lưu trữ 
    public boolean canWriteAndHasSpace(int userId, int storageId, String storageType, long fileSize) throws SQLException {
        String sql = "SHARED".equalsIgnoreCase(storageType)
                ? "SELECT quota, used_size FROM Storages WHERE id = ? AND (quota - used_size) >= ?"
                : "SELECT quota, used_size FROM Storages WHERE id = ? AND owner_id = ? AND (quota - used_size) >= ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            if ("SHARED".equalsIgnoreCase(storageType)) {
                stmt.setLong(2, fileSize);
            } else {
                stmt.setInt(2, userId);
                stmt.setLong(3, fileSize);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lưu metadata tập tin vào bảng Files và cập nhật dung lượng đã dùng (Bước 10 & 11)
    public void saveUploadedFile(String fileName, long size, int uploaderId, int storageId, Integer folderId) throws SQLException {
        String insertSql = "INSERT INTO Files (name, size, uploaded_at, is_deleted, status, uploader_id, storage_id, folder_id) " +
                           "VALUES (?, ?, GETDATE(), 0, 'ACTIVE', ?, ?, ?)";
        String updateQuotaSql = "UPDATE Storages SET used_size = used_size + ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuotaSql)) {

                insertStmt.setString(1, fileName);
                insertStmt.setLong(2, size);
                insertStmt.setInt(3, uploaderId);
                insertStmt.setInt(4, storageId);
                if (folderId != null) {
                    insertStmt.setInt(5, folderId);
                } else {
                    insertStmt.setNull(5, Types.INTEGER);
                }
                insertStmt.executeUpdate();

                updateStmt.setLong(1, size);
                updateStmt.setInt(2, storageId);
                updateStmt.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Kiểm tra tập tin có tồn tại và chưa bị xóa vào thùng rác (Bước 3)
    public File findActiveFileById(int fileId) throws SQLException {
        String sql = "SELECT id, name, size, uploaded_at, is_deleted, deleted_at, status " +
                     "FROM Files WHERE id = ? AND is_deleted = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fileId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new File(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getLong("size"),
                            rs.getTimestamp("uploaded_at"),
                            rs.getBoolean("is_deleted"),
                            rs.getTimestamp("deleted_at"),
                            rs.getString("status")
                    );
                }
            }
        }
        return null;
    }

    // Ghi nhận nhật ký hoạt động tải xuống (Bước 6)
    public void logActivity(int userId, String action, String detail) throws SQLException {
        String sql = "INSERT INTO ActivityLogs (user_id, action, detail, created_at) VALUES (?, ?, ?, GETDATE())";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, action);
            stmt.setString(3, detail);
            stmt.executeUpdate();
        }
    }

    // Kiểm tra trùng tên thư mục trong cùng thư mục cha (Nhánh A3)
    public boolean folderExists(int storageId, Integer parentFolderId, String folderName) throws SQLException {
        String sql = (parentFolderId == null)
                ? "SELECT 1 FROM Folders WHERE storage_id = ? AND parent_id IS NULL AND name = ? AND is_deleted = 0"
                : "SELECT 1 FROM Folders WHERE storage_id = ? AND parent_id = ? AND name = ? AND is_deleted = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            if (parentFolderId == null) {
                stmt.setString(2, folderName);
            } else {
                stmt.setInt(2, parentFolderId);
                stmt.setString(3, folderName);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lưu thông tin thư mục mới vào bảng Folders (Bước 6)
    public void insertFolder(String folderName, int storageId, Integer parentFolderId) throws SQLException {
        String sql = "INSERT INTO Folders (name, created_at, is_deleted, status, storage_id, parent_id) " +
                     "VALUES (?, GETDATE(), 0, 'ACTIVE', ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, folderName);
            stmt.setInt(2, storageId);
            if (parentFolderId != null) {
                stmt.setInt(3, parentFolderId);
            } else {
                stmt.setNull(3, Types.INTEGER);
            }
            stmt.executeUpdate();
        }
    }

    // Kiểm tra trùng tên tập tin trong thư mục đích (Nhánh A3)
    public boolean fileExists(int storageId, Integer folderId, String fileName) throws SQLException {
        String sql = (folderId == null)
                ? "SELECT 1 FROM Files WHERE storage_id = ? AND folder_id IS NULL AND name = ? AND is_deleted = 0"
                : "SELECT 1 FROM Files WHERE storage_id = ? AND folder_id = ? AND name = ? AND is_deleted = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            if (folderId == null) {
                stmt.setString(2, fileName);
            } else {
                stmt.setInt(2, folderId);
                stmt.setString(3, fileName);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Lưu bản sao tập tin và cộng thêm dung lượng vào quota kho đích (Bước 7)
    public void copyFileRecord(String newName, long size, int userId, int targetStorageId, Integer targetFolderId) throws SQLException {
        String insertSql = "INSERT INTO Files (name, size, uploaded_at, is_deleted, status, uploader_id, storage_id, folder_id) " +
                           "VALUES (?, ?, GETDATE(), 0, 'ACTIVE', ?, ?, ?)";
        String updateQuotaSql = "UPDATE Storages SET used_size = used_size + ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateQuotaSql)) {

                insertStmt.setString(1, newName);
                insertStmt.setLong(2, size);
                insertStmt.setInt(3, userId);
                insertStmt.setInt(4, targetStorageId);
                if (targetFolderId != null) {
                    insertStmt.setInt(5, targetFolderId);
                } else {
                    insertStmt.setNull(5, Types.INTEGER);
                }
                insertStmt.executeUpdate();

                updateStmt.setLong(1, size);
                updateStmt.setInt(2, targetStorageId);
                updateStmt.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Cập nhật vị trí mới cho tập tin và điều chỉnh used_size nếu di chuyển khác kho (Bước 7)
    public void moveFileRecord(String fileName, long size, int srcStorageId, int targetStorageId, Integer targetFolderId) throws SQLException {
        String moveSql = (targetFolderId != null)
                ? "UPDATE Files SET storage_id = ?, folder_id = ? WHERE storage_id = ? AND name = ? AND is_deleted = 0"
                : "UPDATE Files SET storage_id = ?, folder_id = NULL WHERE storage_id = ? AND name = ? AND is_deleted = 0";
        String subQuotaSql = "UPDATE Storages SET used_size = CASE WHEN used_size >= ? THEN used_size - ? ELSE 0 END WHERE id = ?";
        String addQuotaSql = "UPDATE Storages SET used_size = used_size + ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement moveStmt = conn.prepareStatement(moveSql)) {
                moveStmt.setInt(1, targetStorageId);
                if (targetFolderId != null) {
                    moveStmt.setInt(2, targetFolderId);
                    moveStmt.setInt(3, srcStorageId);
                    moveStmt.setString(4, fileName);
                } else {
                    moveStmt.setInt(2, srcStorageId);
                    moveStmt.setString(3, fileName);
                }
                moveStmt.executeUpdate();

                // Nếu di chuyển sang kho lưu trữ khác -> hoàn trả dung lượng nguồn và cộng vào đích
                if (srcStorageId != targetStorageId) {
                    try (PreparedStatement subStmt = conn.prepareStatement(subQuotaSql);
                         PreparedStatement addStmt = conn.prepareStatement(addQuotaSql)) {
                        subStmt.setLong(1, size);
                        subStmt.setLong(2, size);
                        subStmt.setInt(3, srcStorageId);
                        subStmt.executeUpdate();

                        addStmt.setLong(1, size);
                        addStmt.setInt(2, targetStorageId);
                        addStmt.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Kiểm tra quyền chỉnh sửa đối tượng của Member (Nhánh A1 & Ngoại lệ E1)
    public boolean canModifyItem(int userId, int storageId, String itemName, boolean isFolder) throws SQLException {
        String sql = isFolder
                ? "SELECT 1 FROM Folders f JOIN Storages s ON f.storage_id = s.id " +
                  "WHERE f.storage_id = ? AND f.name = ? AND f.is_deleted = 0 AND s.owner_id = ?"
                : "SELECT 1 FROM Files fi JOIN Storages s ON fi.storage_id = s.id " +
                  "WHERE fi.storage_id = ? AND fi.name = ? AND fi.is_deleted = 0 AND (s.owner_id = ? OR fi.uploader_id = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, storageId);
            stmt.setString(2, itemName);
            stmt.setInt(3, userId);
            if (!isFolder) {
                stmt.setInt(4, userId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Cập nhật tên mới cho tập tin hoặc thư mục trong Database (Bước 7)
    public void updateItemName(int storageId, String oldName, String newName, boolean isFolder) throws SQLException {
        String sql = isFolder
                ? "UPDATE Folders SET name = ? WHERE storage_id = ? AND name = ? AND is_deleted = 0"
                : "UPDATE Files SET name = ? WHERE storage_id = ? AND name = ? AND is_deleted = 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newName);
            stmt.setInt(2, storageId);
            stmt.setString(3, oldName);
            stmt.executeUpdate();
        }
    }

// Kiểm tra quyền xóa đối với tập tin (Member chỉ được xóa trong Personal Storage của mình - A1, E1)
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
 // Chuyển tập tin vào Recycle Bin (is_deleted = 1, giữ nguyên dung lượng tính vào quota)
    public boolean softDeleteFile(int fileId) throws SQLException {
        String sql = "UPDATE Files SET is_deleted = 1, deleted_at = GETDATE() WHERE id = ? AND is_deleted = 0";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, fileId);
            return stmt.executeUpdate() > 0;
        }
    }
// Kiểm tra quyền xóa đối với thư mục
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
// Chuyển thư mục vào Recycle Bin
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