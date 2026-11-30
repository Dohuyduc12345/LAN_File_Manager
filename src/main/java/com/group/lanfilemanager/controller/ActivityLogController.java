package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.ActivityLogService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;
import java.util.List;

public class ActivityLogController {
    private final WebView webView;
    private final ActivityLogService activityLogService = new ActivityLogService();
    private final User currentUser;

    public ActivityLogController(WebView webView, User currentUser) {
        this.webView = webView;
        this.currentUser = currentUser;
        bindBridge();
    }

    private void bindBridge() {
        WebEngine engine = webView.getEngine();
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaLogBridge", this);
            }
        });
    }

    // Tải danh sách nhật ký hoặc lọc theo tài khoản (Bước 3 & Nhánh A1, A3)
    public String loadLogs(String usernameKeyword) {
        try {
            List<ActivityLog> logs = activityLogService.getActivityLogs(usernameKeyword, currentUser);
            // Nhánh A3: Không có dữ liệu phù hợp
            if (logs.isEmpty()) {
                return "<tr><td colspan='6' style='text-align:center;'>Không tìm thấy hoạt động tương ứng với tài khoản được tìm kiếm.</td></tr>";
            }

            StringBuilder rows = new StringBuilder();
            for (ActivityLog log : logs) {
                String badge = "SUCCESS".equalsIgnoreCase(log.getResult())
                        ? "<span class='badge badge-success'>Thành công</span>"
                        : "<span class='badge badge-danger'>Thất bại</span>";

                rows.append("<tr>")
                    .append("<td>").append(log.getTime()).append("</td>")
                    .append("<td><strong>").append(log.getActorUsername()).append("</strong></td>")
                    .append("<td>").append(log.getActionType()).append("</td>")
                    .append("<td>").append(log.getTarget()).append("</td>")
                    .append("<td>").append(badge).append("</td>")
                    .append("<td><button class='tool-btn' onclick='viewLogDetail(").append(log.getId()).append(")'>Chi tiết</button></td>")
                    .append("</tr>");
            }
            return rows.toString();
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }

    // Xem thông tin chi tiết một bản ghi hoạt động (Nhánh A2)
    public String viewDetail(int logId) {
        try {
            ActivityLog log = activityLogService.getLogDetail(logId, currentUser);
            return "Tài khoản: " + log.getActorUsername()
                 + "\nHoạt động: " + log.getActionType()
                 + "\nĐối tượng: " + log.getTarget()
                 + "\nThời gian: " + log.getTime()
                 + "\nKết quả: " + log.getResult()
                 + "\nChi tiết: " + (log.getDetails() != null ? log.getDetails() : "Không có mô tả bổ sung");
        } catch (Exception e) {
            return "ERROR:" + e.getMessage();
        }
    }
}