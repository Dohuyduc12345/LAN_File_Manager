package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.FileService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import netscape.javascript.JSObject;

import java.util.List;
import java.util.Map;

public class StorageController {
    private final FileService fileService = new FileService();
    
    // ==================== UC-03: DUYỆT NỘI DUNG KHO LƯU TRỮ ====================
    @SuppressWarnings("unchecked")
    public String loadStorageContent(User user, int storageId, String storageType, int folderId) {
        try {
            Integer targetFolder = (folderId <= 0) ? null : folderId;
            Map<String, Object> data = fileService.browseStorage(user, storageId, storageType, targetFolder);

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

    // ==================== UC-04: TÌM KIẾM TẬP TIN VÀ THƯ MỤC ====================
    @SuppressWarnings("unchecked")
    public String searchItems(User user, String keyword) {
        try {
            Map<String, Object> data = fileService.searchData(user, keyword);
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

    // ==================== UC-05: TẢI TẬP TIN LÊN ====================
    public String handleUploadFile(Window ownerWindow, User user, int storageId, String storageType, int folderId) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn tập tin cần tải lên");
        java.io.File selectedFile = fileChooser.showOpenDialog(ownerWindow);

        if (selectedFile == null) {
            return "CANCELLED";
        }
        try {
            Integer targetFolder = (folderId <= 0) ? null : folderId;
            fileService.uploadFile(user, selectedFile, storageId, storageType, targetFolder);
            return "SUCCESS: Tải lên thành công tập tin " + selectedFile.getName();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // ==================== UC-06: TẢI TẬP TIN XUỐNG ====================
    public String handleDownloadFile(Window ownerWindow, User user, int fileId, String fileName, int storageId) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn vị trí lưu tập tin");
        fileChooser.setInitialFileName(fileName);
        java.io.File saveLocation = fileChooser.showSaveDialog(ownerWindow);

        if (saveLocation == null) {
            return "CANCELLED";
        }
        try {
            fileService.downloadFile(user, fileId, storageId, saveLocation);
            return "SUCCESS: Đã tải xuống tập tin " + fileName;
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // ==================== UC-07: TẠO THƯ MỤC ====================
    public String handleCreateFolder(User user, String folderName, int storageId, String storageType, int parentFolderId) {
        try {
            Integer targetParent = (parentFolderId <= 0) ? null : parentFolderId;
            fileService.createFolder(user, folderName, storageId, storageType, targetParent);
            return "SUCCESS: Đã tạo thư mục " + folderName.trim();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // ==================== UC-08: SAO CHÉP TẬP TIN VÀ THƯ MỤC ====================
    public String handleCopy(String fileName, int srcStorageId) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "ERROR: Vui lòng chọn tập tin hoặc thư mục cần sao chép!";
        }
        this.copiedFileName = fileName.trim();
        this.copiedFromStorageId = srcStorageId;
        return "COPIED: Đã sao chép \"" + this.copiedFileName + "\" vào bộ nhớ tạm.";
    }

    public String handlePaste(User user, int targetStorageId, String targetStorageType, int targetFolderId) {
        if (copiedFileName == null) {
            return "ERROR: Chưa có dữ liệu nào được sao chép!";
        }
        try {
            Integer folderId = (targetFolderId <= 0) ? null : targetFolderId;
            String createdName = fileService.copyFile(
                    user, copiedFromStorageId, copiedFileName, targetStorageId, targetStorageType, folderId);
            return "SUCCESS: Đã dán bản sao \"" + createdName + "\" thành công!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // ==================== UC-09: DI CHUYỂN TẬP TIN VÀ THƯ MỤC ====================
    public String handleCut(String fileName, int srcStorageId, String srcStorageType) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "ERROR: Vui lòng chọn tập tin hoặc thư mục cần di chuyển!";
        }
        this.cutFileName = fileName.trim();
        this.cutFromStorageId = srcStorageId;
        this.cutFromStorageType = srcStorageType;
        return "CUT: Đã chọn di chuyển \"" + this.cutFileName + "\". Hãy chọn thư mục đích và nhấn Paste.";
    }

    public String handleMovePaste(User user, int targetStorageId, String targetStorageType, int targetFolderId) {
        if (cutFileName == null) {
            return "ERROR: Chưa có tập tin hoặc thư mục nào được chọn để di chuyển!";
        }
        try {
            Integer folderId = (targetFolderId <= 0) ? null : targetFolderId;
            fileService.moveFile(user, cutFromStorageId, cutFromStorageType, cutFileName,
                    targetStorageId, targetStorageType, folderId);
            String movedName = cutFileName;
            this.cutFileName = null;
            return "SUCCESS: Đã di chuyển \"" + movedName + "\" đến vị trí mới!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // ==================== UC-10: ĐỔI TÊN TẬP TIN VÀ THƯ MỤC ====================
    public String handleRename(User user, int storageId, String oldName, String newName,
                               int parentFolderId, boolean isFolder) {
        try {
            if (newName == null || newName.trim().equals(oldName)) {
                return "CANCELLED";
            }
            Integer folderId = (parentFolderId <= 0) ? null : parentFolderId;
            fileService.renameItem(user, storageId, oldName, newName, folderId, isFolder);
            return "SUCCESS: Đã đổi tên thành \"" + newName.trim() + "\"!";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    private WebView webView;
    private User currentUser;

    // Trạng thái bộ nhớ tạm (Clipboard) cho UC-08 (Copy) và UC-09 (Cut)
    private String copiedFileName;
    private int copiedFromStorageId;
    private String cutFileName;
    private int cutFromStorageId;
    private String cutFromStorageType;

    // Hàm tạo mặc định tương thích với LoginController hiện tại
    public StorageController() {
    }

    // Hàm tạo hỗ trợ khởi tạo kèm WebView và User từ nhánh uc1116
    public StorageController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    private void bindBridge() {
        if (webView == null) return;
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaStorageBridge", this);
            }
        });
    }
    // ==================== UC-12: XÓA TẠM VÀO THÙNG RÁC ====================
    public String deleteSelectedItem(int itemId, String itemType) {
        try {
            fileService.deleteItem(itemId, itemType, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

}