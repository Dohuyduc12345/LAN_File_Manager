package com.group.lanfilemanager.service;

import com.group.lanfilemanager.model.User;
import com.group.lanfilemanager.repository.UserRepository;
import java.sql.SQLException;

public class AuthService {
    private final UserRepository userRepository = new UserRepository();
    private User currentUser;

    public User login(String username, String password) throws Exception {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu!");
        }
        try {
            User user = userRepository.findByUsername(username.trim());
            if (user == null || !password.equals(user.getPassword())) {
                throw new SecurityException("Tên đăng nhập hoặc mật khẩu không chính xác!");
            }
            if (user.isLocked()) {
                throw new IllegalStateException("Tài khoản đã bị khóa. Vui lòng liên hệ Admin!");
            }
            return user;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kết nối đến máy chủ dữ liệu!", e);
        }
    }
    // Hủy phiên đăng nhập hiện tại
    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}