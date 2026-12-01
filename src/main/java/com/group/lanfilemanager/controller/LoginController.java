package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.AuthService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import netscape.javascript.JSObject;


public class LoginController {
    private final WebView webView = new WebView();
    private final AuthService authService = new AuthService();
    private final StorageController storageController = new StorageController();
    private User loggedInUser;

    public LoginController() {
        WebEngine engine = webView.getEngine();
        engine.load(getClass().getResource("/web/login.html").toExternalForm());

        // Gắn các cầu nối Java mỗi khi WebView tải xong một trang HTML mới
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaAuthBridge", this);
                window.setMember("javaStorageBridge", storageController);
            }
        });
        engine.setPromptHandler(param -> {
            TextInputDialog dialog = new TextInputDialog(param.getDefaultValue());
            dialog.setTitle("Tạo thư mục mới");
            dialog.setHeaderText(null);
            dialog.setContentText(param.getMessage());
            return dialog.showAndWait().orElse(null);
        });
        engine.setOnAlert(event -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Thông báo hệ thống");
            alert.setHeaderText(null);
            alert.setContentText(event.getData());
            alert.showAndWait();
        });
    }

    public WebView getView() {
        return webView;
    }

    // UC-01: Xử lý đăng nhập và điều hướng giao diện theo vai trò
    public String submitLogin(String username, String password) {
        try {
            User user = authService.login(username, password);
            this.loggedInUser = user; // Lưu lại phiên người dùng hiện tại
            this.storageController.setCurrentUser(user);

            String target = (user instanceof Admin)
                    ? "/web/admin-storage.html"
                    : "/web/member-storage.html";
            webView.getEngine().load(getClass().getResource(target).toExternalForm());
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // UC-02: Xử lý đăng xuất sau khi người dùng xác nhận "Đồng ý"
    public void logout() {
        authService.logout();
        this.loggedInUser = null;
        webView.getEngine().load(getClass().getResource("/web/login.html").toExternalForm());
    }

    // UC-04: Cầu nối tìm kiếm từ thanh Header của giao diện HTML
    public String searchFromUI(String keyword) {
        return storageController.searchItems(loggedInUser, keyword);
    }

    // UC-05: Cầu nối mở hộp thoại chọn tệp và tải lên từ giao diện HTML
    public String uploadFromUI() {
        return storageController.handleUploadFile(
                webView.getScene().getWindow(), loggedInUser, 1, "SHARED", 0);
    }
    // UC-06: Cầu nối mở hộp thoại lưu tập tin trên máy Client
    public String downloadFromUI(int fileId, String fileName) {
        return storageController.handleDownloadFile(
                webView.getScene().getWindow(), loggedInUser, fileId, fileName, 1);
    }

    // UC-07: Cầu nối tạo thư mục mới từ giao diện HTML
    public String createFolderFromUI(String folderName, String storageType) {
        return storageController.handleCreateFolder(loggedInUser, folderName, 1, storageType, 0);
    }
    // UC-08: Cầu nối Sao chép (Copy) và Dán (Paste) từ giao diện HTML
    public String copyFromUI(String fileName) {
        return storageController.handleCopy(fileName, 1);
    }

    public String pasteFromUI(String targetStorageType) {
        return storageController.handlePaste(loggedInUser, 1, targetStorageType, 0);
    }
    // UC-09: Cầu nối Cut / Di chuyển từ giao diện HTML
    public String cutFromUI(String fileName, String srcStorageType) {
        return storageController.handleCut(fileName, 1, srcStorageType);
    }

    public String movePasteFromUI(int targetStorageId, String targetStorageType) {
        return storageController.handleMovePaste(loggedInUser, targetStorageId, targetStorageType, 0);
    }
    // UC-10: Cầu nối Đổi tên tập tin/thư mục từ giao diện HTML
    public String renameFromUI(String oldName, String newName, boolean isFolder) {
        return storageController.handleRename(loggedInUser, 1, oldName, newName, 0, isFolder);
    }
}