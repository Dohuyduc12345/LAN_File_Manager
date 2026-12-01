package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.QuotaService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import java.util.Map;

public class QuotaController {
    private final WebView webView;
    private final QuotaService quotaService = new QuotaService();
    private final User currentUser;

    public QuotaController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    private void bindBridge() {
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaQuotaBridge", this);
            }
        });
    }

    public String getSharedQuotaSummary() {
        try {
            Map<String, Object> data = quotaService.getQuotaOverview(currentUser);
            SharedStorage shared = (SharedStorage) data.get("sharedStorage");
            if (shared == null) return "0 / 120 GB";
            long usedGB = shared.getUsedSize() / (1024 * 1024 * 1024);
            long totalGB = shared.getQuota() / (1024 * 1024 * 1024);
            return usedGB + " GB / " + totalGB + " GB";
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String updatePersonalQuota(int storageId, long currentQuotaBytes, int newQuotaGB) {
        try {
            return quotaService.adjustPersonalQuota(storageId, currentQuotaBytes, newQuotaGB, currentUser);
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String updateSharedQuota(int storageId, int newQuotaGB) {
        try {
            return quotaService.adjustSharedQuota(storageId, newQuotaGB, currentUser);
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}