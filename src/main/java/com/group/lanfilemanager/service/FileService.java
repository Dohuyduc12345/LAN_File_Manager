package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.repository.StorageRepository;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class FileService {
    private final StorageRepository storageRepository = new StorageRepository();

    public Map<String, Object> browseStorage(User currentUser, int storageId, String storageType, Integer folderId) throws Exception {
        try {
            // Nhánh A1: Kiểm tra quyền truy cập kho lưu trữ của người dùng
            if (currentUser == null || !storageRepository.hasAccess(currentUser.getId(), storageId, storageType)) {
                throw new SecurityException("Bạn không có quyền truy cập kho lưu trữ hoặc thư mục này!");
            }

            // Truy vấn danh sách thư mục và tập tin tương ứng
            Map<String, Object> result = new HashMap<>();
            result.put("folders", storageRepository.findFolders(storageId, folderId));
            result.put("files", storageRepository.findFiles(storageId, folderId));
            return result;

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy xuất dữ liệu kho lưu trữ từ máy chủ!", e);
        }
    }

    public Map<String, Object> searchData(User currentUser, String keyword) throws Exception {
        // Nhánh A1: Từ khóa rỗng -> yêu cầu nhập từ khóa và không gửi truy vấn
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("Cần nhập từ khóa để thực hiện tìm kiếm!");
        }

        try {
            String cleanKeyword = keyword.trim();
            List<Folder> folders = storageRepository.searchFolders(currentUser, cleanKeyword);
            List<File> files = storageRepository.searchFiles(currentUser, cleanKeyword);

            // Nhánh A2: Không có kết quả phù hợp
            if (folders.isEmpty() && files.isEmpty()) {
                throw new NoSuchElementException("Không tìm thấy kết quả phù hợp với từ khóa \"" + cleanKeyword + "\"!");
            }

            Map<String, Object> result = new HashMap<>();
            result.put("folders", folders);
            result.put("files", files);
            return result;

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn dữ liệu tìm kiếm từ máy chủ!", e);
        }
    }

    private static final String STORAGE_ROOT = "server_storage";
    public void uploadFile(User currentUser, java.io.File localFile, int storageId, String storageType, Integer folderId) throws Exception {
        // Nhánh A1: Kiểm tra tập tin được chọn hợp lệ
        if (localFile == null || !localFile.exists() || !localFile.isFile() || localFile.length() == 0) {
            throw new IllegalArgumentException("Tập tin không hợp lệ hoặc rỗng!");
        }

        try {
            // Nhánh A2: Kiểm tra quyền ghi và dung lượng còn trống trong Database
            if (currentUser == null || !storageRepository.canWriteAndHasSpace(
                    currentUser.getId(), storageId, storageType, localFile.length())) {
                throw new SecurityException("Bạn không có quyền tải lên khu vực này hoặc dung lượng kho đã đầy!");
            }

            // Lưu tập tin vật lý vào thư mục lưu trữ của Server (Bước 8 & 9)
            Path targetDir = Paths.get(STORAGE_ROOT, "storage_" + storageId);
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(localFile.getName());
            Files.copy(localFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // Ghi thông tin tập tin vào Database (Bước 10 & 11)
            storageRepository.saveUploadedFile(
                    localFile.getName(), localFile.length(), currentUser.getId(), storageId, folderId);

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu thông tin tập tin lên máy chủ dữ liệu!", e);
        }
    }

    public void downloadFile(User currentUser, int fileId, int storageId, java.io.File destinationFile) throws Exception {
        try {
            // Ngoại lệ E1: Kiểm tra tập tin còn tồn tại trên hệ thống và CSDL
            com.group.lanfilemanager.model.File fileMeta = storageRepository.findActiveFileById(fileId);
            if (fileMeta == null) {
                throw new FileNotFoundException("Tập tin không tồn tại hoặc đã bị xóa!");
            }

            Path sourcePath = Paths.get(STORAGE_ROOT, "storage_" + storageId, fileMeta.getName());
            if (!Files.exists(sourcePath)) {
                throw new FileNotFoundException("Không tìm thấy dữ liệu tập tin trên máy chủ!");
            }

            // Ngoại lệ E2: Kiểm tra dung lượng trống trên ổ đĩa máy tính Client
            long fileSize = Files.size(sourcePath);
            java.io.File parentDir = destinationFile.getParentFile();
            if (parentDir != null && parentDir.getUsableSpace() < fileSize) {
                throw new IOException("Máy tính Client không đủ dung lượng lưu trữ cục bộ!");
            }

            // Bước 5 & 6: Truyền dữ liệu tập tin về máy Client và ghi nhật ký hoạt động
            Files.copy(sourcePath, destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            if (currentUser != null) {
                storageRepository.logActivity(currentUser.getId(), "DOWNLOAD", "Tải xuống tập tin: " + fileMeta.getName());
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy xuất thông tin tập tin từ máy chủ dữ liệu!", e);
        }
    }

    public void createFolder(User currentUser, String folderName, int storageId, String storageType, Integer parentFolderId) throws Exception {
        // Ngoại lệ E2: Kiểm tra tên thư mục không được để trống hoặc chứa ký tự cấm của hệ điều hành
        if (folderName == null || folderName.trim().isEmpty()
                || folderName.trim().matches(".*[\\\\/:*?\"<>|].*")) {
            throw new IllegalArgumentException("Tên thư mục không được để trống hoặc chứa ký tự đặc biệt (\\ / : * ? \" < > |)!");
        }

        // Nhánh A1 & Ngoại lệ E1: Member không được tạo thư mục mới trong Shared Storage
        if (currentUser instanceof Member && "SHARED".equalsIgnoreCase(storageType)) {
            throw new SecurityException("Thành viên (Member) không có quyền tạo thư mục mới trong Shared Storage!");
        }

        String cleanName = folderName.trim();
        try {
            // Nhánh A3: Kiểm tra trùng tên thư mục trong cùng thư mục cha
            if (storageRepository.folderExists(storageId, parentFolderId, cleanName)) {
                throw new IllegalArgumentException("Thư mục \"" + cleanName + "\" đã tồn tại trong thư mục hiện tại!");
            }

            // Bước 6: Khởi tạo thư mục vật lý trên Server và ghi vào Database
            Path folderPath = Paths.get(STORAGE_ROOT, "storage_" + storageId, cleanName);
            Files.createDirectories(folderPath);
            storageRepository.insertFolder(cleanName, storageId, parentFolderId);

            // Bước 7: Ghi nhận lịch sử hoạt động
            if (currentUser != null) {
                storageRepository.logActivity(currentUser.getId(), "CREATE_FOLDER", "Tạo thư mục mới: " + cleanName);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lưu thông tin thư mục lên máy chủ dữ liệu!", e);
        }
    }
}