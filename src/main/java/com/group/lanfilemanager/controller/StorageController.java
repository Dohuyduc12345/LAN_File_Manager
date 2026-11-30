package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.User;
import com.group.lanfilemanager.service.FileService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

public class StorageController {
    private final WebView webView;
    private final FileService fileService = new FileService();
    private User currentUser;

    public StorageController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    private void bindBridge() {
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaStorageBridge", this);
            }
        });
    }

    // Được gọi sau khi người dùng bấm "Xác nhận xóa" trên hộp thoại modal (Bước 6)
    public String deleteSelectedItem(int itemId, String itemType) {
        try {
            fileService.deleteItem(itemId, itemType, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}