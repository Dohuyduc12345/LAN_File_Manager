package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.AccountService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import java.util.List;

public class AccountController {
    private final WebView webView;
    private final AccountService accountService = new AccountService();
    private final User currentUser;

    public AccountController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    private void bindBridge() {
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaAccountBridge", this);
            }
        });
    }

    public String loadMemberList() {
        try {
            List<Member> members = accountService.getMemberAccounts(currentUser);
            StringBuilder rows = new StringBuilder();
            for (Member m : members) {
                String statusBadge = m.isLocked()
                        ? "<span class='badge badge-danger'>Đã khóa</span>"
                        : "<span class='badge badge-success'>Đang hoạt động</span>";
                rows.append("<tr><td>").append(m.getId()).append("</td>")
                    .append("<td><strong>").append(m.getUsername()).append("</strong></td>")
                    .append("<td>5 GB (Mặc định)</td>")
                    .append("<td>").append(statusBadge).append("</td></tr>");
            }
            return rows.toString();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    public String createMember(String username, String password) {
        try {
            accountService.createMemberAccount(username, password, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String updateMember(int userId, String newPassword) {
        try {
            accountService.updateMemberAccount(userId, newPassword, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    public String toggleLock(int userId, boolean lock) {
        try {
            accountService.setMemberLockStatus(userId, lock, currentUser);
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}