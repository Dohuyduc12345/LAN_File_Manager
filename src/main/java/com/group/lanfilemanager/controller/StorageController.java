package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.FileService;

import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.util.List;
import java.util.Map;

public class StorageController {
    private final FileService fileService = new FileService();

    @SuppressWarnings("unchecked")
    public String loadStorageContent(User currentUser, int storageId, String storageType, int folderId) {
        try {
            Integer targetFolder = (folderId <= 0) ? null : folderId;
            Map<String, Object> data = fileService.browseStorage(currentUser, storageId, storageType, targetFolder);

            List<Folder> folders = (List<Folder>) data.get("folders");
            List<File> files = (List<File>) data.get("files");

            // Trả về chuỗi HTML các dòng dữ liệu để hiển thị lên bảng kho lưu trữ
            StringBuilder rows = new StringBuilder();
            for (Folder f : folders) {
                rows.append("<tr><td><input type='checkbox'></td>")
                    .append("<td><strong>📁 ").append(f.getName()).append("</strong></td>")
                    .append("<td>—</td><td>").append(f.getCreatedAt()).append("</td></tr>");
            }
            for (File file : files) {
                rows.append("<tr><td><input type='checkbox'></td>")
                    .append("<td>📄 ").append(file.getName()).append("</td>")
                    .append("<td>").append(file.getSize() / 1024).append(" KB</td>")
                    .append("<td>").append(file.getUploadedAt()).append("</td></tr>");
            }
            return rows.toString();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    public String searchItems(User currentUser, String keyword) {
        try {
            Map<String, Object> data = fileService.searchData(currentUser, keyword);
            List<Folder> folders = (List<Folder>) data.get("folders");
            List<File> files = (List<File>) data.get("files");

            StringBuilder rows = new StringBuilder();
            for (Folder f : folders) {
                rows.append("<tr><td><input type='checkbox'></td>")
                    .append("<td><strong>📁 ").append(f.getName()).append("</strong></td>")
                    .append("<td>—</td><td>").append(f.getCreatedAt()).append("</td></tr>");
            }
            for (File file : files) {
                rows.append("<tr><td><input type='checkbox'></td>")
                    .append("<td>📄 ").append(file.getName()).append("</td>")
                    .append("<td>").append(file.getSize() / 1024).append(" KB</td>")
                    .append("<td>").append(file.getUploadedAt()).append("</td></tr>");
            }
            return rows.toString();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String handleUploadFile(Window ownerWindow, User currentUser, int storageId, String storageType, int folderId) {
        // Bước 2 & 3: Mở hộp thoại chọn tệp từ máy khách Client
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn tập tin cần tải lên");
        java.io.File selectedFile = fileChooser.showOpenDialog(ownerWindow);

        if (selectedFile == null) {
            return "CANCELLED";
        }

        try {
            Integer targetFolder = (folderId <= 0) ? null : folderId;
            fileService.uploadFile(currentUser, selectedFile, storageId, storageType, targetFolder);
            return "SUCCESS: Tải lên thành công tập tin " + selectedFile.getName();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String handleDownloadFile(Window ownerWindow, User currentUser, int fileId, String fileName, int storageId) {
        // Bước 4: Hiển thị hộp thoại chọn thư mục lưu trên máy tính Client
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn vị trí lưu tập tin");
        fileChooser.setInitialFileName(fileName);
        java.io.File saveLocation = fileChooser.showSaveDialog(ownerWindow);

        // Nhánh A2: Người dùng nhấn Hủy trên hộp thoại lưu file
        if (saveLocation == null) {
            return "CANCELLED";
        }

        try {
            fileService.downloadFile(currentUser, fileId, storageId, saveLocation);
            return "SUCCESS: Đã tải xuống tập tin " + fileName;
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String handleCreateFolder(User currentUser, String folderName, int storageId, String storageType, int parentFolderId) {
        try {
            Integer targetParent = (parentFolderId <= 0) ? null : parentFolderId;
            fileService.createFolder(currentUser, folderName, storageId, storageType, targetParent);
            return "SUCCESS: Đã tạo thư mục " + folderName.trim();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    private String copiedFileName;
    private int copiedFromStorageId;

    // Bước 2: Lưu thông tin mục được chọn khi nhấn nút Copy
    public String handleCopy(String fileName, int srcStorageId) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "ERROR: Vui lòng chọn tập tin hoặc thư mục cần sao chép!";
        }
        this.copiedFileName = fileName.trim();
        this.copiedFromStorageId = srcStorageId;
        return "COPIED: Đã sao chép \"" + this.copiedFileName + "\" vào bộ nhớ tạm.";
    }

    // Bước 4: Thực thi dán bản sao vào thư mục đích khi nhấn nút Paste
    public String handlePaste(User currentUser, int targetStorageId, String targetStorageType, int targetFolderId) {
        if (copiedFileName == null) {
            return "ERROR: Chưa có dữ liệu nào được sao chép!";
        }
        try {
            Integer folderId = (targetFolderId <= 0) ? null : targetFolderId;
            String createdName = fileService.copyFile(
                    currentUser, copiedFromStorageId, copiedFileName, targetStorageId, targetStorageType, folderId);
            return "SUCCESS: Đã dán bản sao \"" + createdName + "\" thành công!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    private String cutFileName;
    private int cutFromStorageId;
    private String cutFromStorageType;

    // Bước 2: Đánh dấu tập tin/thư mục nguồn khi nhấn nút Cut / Di chuyển
    public String handleCut(String fileName, int srcStorageId, String srcStorageType) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "ERROR: Vui lòng chọn tập tin hoặc thư mục cần di chuyển!";
        }
        this.cutFileName = fileName.trim();
        this.cutFromStorageId = srcStorageId;
        this.cutFromStorageType = srcStorageType;
        return "CUT: Đã chọn di chuyển \"" + this.cutFileName + "\". Hãy chọn thư mục đích và nhấn Paste.";
    }

    // Bước 4: Hoàn tất di chuyển tới thư mục đích
    public String handleMovePaste(User currentUser, int targetStorageId, String targetStorageType, int targetFolderId) {
        if (cutFileName == null) {
            return "ERROR: Chưa có tập tin hoặc thư mục nào được chọn để di chuyển!";
        }
        try {
            Integer folderId = (targetFolderId <= 0) ? null : targetFolderId;
            fileService.moveFile(currentUser, cutFromStorageId, cutFromStorageType, cutFileName,
                    targetStorageId, targetStorageType, folderId);
            String movedName = cutFileName;
            this.cutFileName = null; // Xóa trạng thái cắt sau khi di chuyển thành công
            return "SUCCESS: Đã di chuyển \"" + movedName + "\" đến vị trí mới!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String handleRename(User currentUser, int storageId, String oldName, String newName,
                               int parentFolderId, boolean isFolder) {
        try {
            if (newName == null || newName.trim().equals(oldName)) {
                return "CANCELLED";
            }
            Integer folderId = (parentFolderId <= 0) ? null : parentFolderId;
            fileService.renameItem(currentUser, storageId, oldName, newName, folderId, isFolder);
            return "SUCCESS: Đã đổi tên thành \"" + newName.trim() + "\"!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
}