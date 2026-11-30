package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.RecycleBinService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

import java.util.ArrayList;
import java.util.List;

public class RecycleBinController {
    private final WebView webView;
    private final RecycleBinService recycleBinService = new RecycleBinService();
    private User currentUser;

    public RecycleBinController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    private void bindBridge() {
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaRecycleBinBridge", this);
            }
        });
    }

    public String loadDeletedItems() {
        try {
            List<File> files = recycleBinService.getRecycleBinFiles(currentUser);
            StringBuilder rows = new StringBuilder();
            for (File f : files) {
                rows.append("<tr><td><input type='checkbox' value='").append(f.getId()).append("'></td>")
                    .append("<td>📄 ").append(f.getName()).append("</td>")
                    .append("<td>").append(f.getDeletedAt()).append("</td>")
                    .append("<td><span class='badge badge-warning'>Lưu tối đa 30 ngày</span></td></tr>");
            }
            return rows.toString();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String restoreSelectedItem(int itemId, String itemType) {
        try {
            recycleBinService.restoreItem(itemId, itemType, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }
    // [UC-13] Cầu nối nhận danh sách ID và loại đối tượng từ giao diện admin-recycle-bin.html
    public String permanentDeleteSelected(String csvIds, String csvTypes) {
        try {
            String[] idArr = csvIds.split(",");
            String[] typeArr = csvTypes.split(",");
            List<Integer> ids = new ArrayList<>();
            List<String> types = new ArrayList<>();

            for (int i = 0; i < idArr.length; i++) {
                ids.add(Integer.parseInt(idArr[i].trim()));
                types.add(typeArr[i].trim());
            }

            recycleBinService.permanentDeleteItems(ids, types, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}