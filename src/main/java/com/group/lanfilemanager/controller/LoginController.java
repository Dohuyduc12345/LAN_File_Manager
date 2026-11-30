package com.group.lanfilemanager.controller;

import com.group.lanfilemanager.model.*;
import com.group.lanfilemanager.service.AuthService;
import javafx.concurrent.Worker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import netscape.javascript.JSObject;

public class LoginController {
    private final WebView webView = new WebView();
    private final AuthService authService = new AuthService();
    private AccountController accountController; // Giữ tham chiếu cầu nối UC-14

    public LoginController() {
        WebEngine engine = webView.getEngine();
        engine.load(getClass().getResource("/web/login.html").toExternalForm());
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaAuthBridge", this);
            }
        });
    }

    public WebView getView() { return webView; }

    public String submitLogin(String username, String password) {
        try {
            User user = authService.login(username, password);
            if (user instanceof Admin) {
                // Kích hoạt cầu nối quản lý tài khoản cho Admin
                this.accountController = new AccountController(webView, user);
                webView.getEngine().load(getClass().getResource("/web/admin-storage.html").toExternalForm());
            } else {
                webView.getEngine().load(getClass().getResource("/web/member-storage.html").toExternalForm());
            }
            return "SUCCESS";
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    // Xử lý đăng xuất sau khi người dùng chọn "Đồng ý" trên hộp thoại xác nhận (UC-02)
    public void logout() {
        authService.logout();
        webView.getEngine().load(getClass().getResource("/web/login.html").toExternalForm());
    }
}